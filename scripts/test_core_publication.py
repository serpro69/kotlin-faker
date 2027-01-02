"""Alter copies of the staged repository and require verify_core_publication.py to reject each."""

import hashlib
import json
from pathlib import Path
import shutil
import tempfile
import unittest
import zipfile

import verify_core_publication as verifier

CHECKOUT = Path(__file__).resolve().parents[1]
STAGING = CHECKOUT / "build/maven-repo"
MODULES = verifier.portable_modules(CHECKOUT)
GROUP_PATH = Path("io/github/serpro69")


def staged(repository: Path, artifact: str, suffix: str) -> Path:
    metadata = verifier.staged_module(repository, artifact, verifier.staged_version(repository, MODULES))
    return metadata.with_name(metadata.stem + suffix)


def add_entry(repository: Path, artifact: str, suffix: str, name: str, text: str = "package probe\n") -> None:
    path = staged(repository, artifact, suffix)
    with zipfile.ZipFile(path, "a") as archive:
        archive.writestr(name, text)
    refresh_checksum(repository, artifact, path)


def remove_entries(repository: Path, artifact: str, suffix: str, prefix: str) -> None:
    path = staged(repository, artifact, suffix)
    with zipfile.ZipFile(path) as archive:
        entries = {item: archive.read(item) for item in archive.namelist()}
    kept = {name: content for name, content in entries.items() if not name.startswith(prefix)}
    assert len(kept) < len(entries), prefix
    with zipfile.ZipFile(path, "w") as archive:
        for item, content in kept.items():
            archive.writestr(item, content)
    refresh_checksum(repository, artifact, path)


def refresh_checksum(repository: Path, artifact: str, path: Path) -> None:
    """Keep the advertised checksum valid, so only the content check can fail."""
    metadata = staged(repository, artifact, ".module")
    module = json.loads(metadata.read_text())
    advertised = path.name.replace(metadata.stem, f"{artifact}-{verifier.staged_version(repository, MODULES)}", 1)
    for variant in module["variants"]:
        for item in variant.get("files", []):
            if item["url"] == advertised:
                item["sha256"] = hashlib.sha256(path.read_bytes()).hexdigest()
    metadata.write_text(json.dumps(module))


def drop_core(repository: Path, artifact: str) -> None:
    metadata = staged(repository, artifact, ".module")
    module = json.loads(metadata.read_text())
    for variant in module["variants"]:
        variant["dependencies"] = [item for item in variant.get("dependencies", []) if item["module"] != "kotlin-faker"]
    metadata.write_text(json.dumps(module))


def edit_root_pom(repository: Path, old: str, new: str) -> None:
    edit_pom(repository, "kotlin-faker", old, new)


def edit_pom(repository: Path, artifact: str, old: str, new: str) -> None:
    pom = staged(repository, artifact, ".pom")
    text = pom.read_text()
    assert old in text, old
    pom.write_text(text.replace(old, new))


def append_byte(path: Path) -> None:
    with path.open("ab") as file:
        file.write(b"x")


class CorePublicationTest(unittest.TestCase):
    def rejects(self, message, change):
        with self.subTest(message), tempfile.TemporaryDirectory() as temporary:
            repository = Path(temporary) / "repository"
            shutil.copytree(STAGING, repository)
            change(repository)
            with self.assertRaisesRegex(ValueError, message):
                verifier.check_artifacts(repository, MODULES, list(verifier.TARGETS))

    def test_accepts_staging_and_rejects_altered_copies(self):
        verifier.check_artifacts(STAGING, MODULES, list(verifier.TARGETS))
        jvm, js, ios = "kotlin-faker-jvm", "kotlin-faker-js", "kotlin-faker-iosarm64"
        linkdata = "default/linkdata/package_io.github.serpro69.kfakerprobe/0_kfakerprobe.knm"
        self.rejects("unexpected entries", lambda r: add_entry(r, jvm, ".jar", "locales/en/name.yml"))
        self.rejects("beside classes", lambda r: add_entry(r, jvm, ".jar", f"{GROUP_PATH}/kfaker/name.json"))
        self.rejects("unexpected entries", lambda r: add_entry(r, jvm, ".jar", "probe/Probe.class"))
        self.rejects("unexpected entries", lambda r: add_entry(r, jvm, "-javadoc.jar", "locales/uk.yml"))
        self.rejects("outside the published package", lambda r: add_entry(r, js, "-sources.jar", "commonMain/A.kt"))
        self.rejects("foreign packages", lambda r: add_entry(r, ios, ".klib", linkdata))
        self.rejects("unexpected entries",
                     lambda r: add_entry(r, "kotlin-faker", ".jar", "commonMain/default/linkdata/package_probe/0.knm"))
        self.rejects("checksum mismatch", lambda r: append_byte(staged(r, js, ".klib")))
        self.rejects("no staged module metadata",
                     lambda r: shutil.rmtree(r / GROUP_PATH / "kotlin-faker-iossimulatorarm64"))
        books = "kotlin-faker-books"
        self.rejects("no books/BooksFaker class",
                     lambda r: remove_entries(r, f"{books}-jvm", ".jar", f"{GROUP_PATH}/kfaker/books/BooksFaker.class"))
        self.rejects("no io.github.serpro69.kfaker.books package",
                     lambda r: remove_entries(r, f"{books}-js", ".klib", "default/linkdata/package_io.github.serpro69.kfaker.books/"))
        self.rejects("staged with different versions",
                     lambda r: next((r / GROUP_PATH / books).glob("[0-9]*")).rename(r / GROUP_PATH / books / "9.9.9"))
        self.rejects("Expected one staged kotlin-faker-edu version",
                     lambda r: shutil.rmtree(r / GROUP_PATH / "kotlin-faker-edu"))
        self.rejects("Root POM dependencies", lambda r: edit_root_pom(r, jvm, js))
        self.rejects("POM dependencies on Faker modules",
                     lambda r: edit_pom(r, f"{books}-js", "<artifactId>kotlin-faker-js<", "<artifactId>kotlin-faker<"))
        self.rejects("depends on Faker modules", lambda r: drop_core(r, f"{books}-iosarm64"))
        self.rejects("packaging", lambda r: edit_root_pom(r, "<packaging>pom", "<packaging>jar"))
        self.rejects("Expected one staged", lambda r: (r / GROUP_PATH / "kotlin-faker/9.9.9").mkdir())

    def test_a_newly_portable_module_must_be_staged_and_consumed(self):
        verifier.check_consumer_sources(CHECKOUT, MODULES)
        with tempfile.TemporaryDirectory() as temporary:
            root = Path(temporary)
            plan = root / "build/kmp-evidence/modules.json"
            plan.parent.mkdir(parents=True)
            # An invented module, so that migrating a real one cannot satisfy these checks.
            sources = {"core": ("", "Faker"), "faker/newmodule": ("added", "AddedFaker")}
            for directory, (package, name) in sources.items():
                file = root / directory / "src/commonMain/kotlin" / GROUP_PATH / "kfaker" / package / f"{name}.kt"
                file.parent.mkdir(parents=True)
                file.write_text(f"class {name} @JvmOverloads constructor()\n")
            (root / "core/src/commonMain/kotlin" / GROUP_PATH / "kfaker/AbstractFaker.kt").write_text(
                "abstract class AbstractFaker\n")
            core = {"path": ":kotlin-faker", "directory": "core"}
            added = {"path": ":faker:kotlin-faker-newmodule", "directory": "faker/newmodule"}
            plan.write_text(json.dumps([core, added]))
            modules = verifier.portable_modules(root)
            self.assertEqual({"kotlin-faker": "Faker", "kotlin-faker-newmodule": "added/AddedFaker"}, modules)
            with self.assertRaisesRegex(ValueError, "Expected one staged kotlin-faker-newmodule version"):
                verifier.check_artifacts(STAGING, modules, list(verifier.TARGETS))
            with self.assertRaisesRegex(ValueError, "never uses added/AddedFaker"):
                verifier.check_consumer_sources(CHECKOUT, modules)
            plan.write_text(json.dumps([added]))
            with self.assertRaisesRegex(ValueError, "core is missing"):
                verifier.portable_modules(root)
            file.write_text("internal object Nothing\n")
            with self.assertRaisesRegex(ValueError, "expected one Faker entry point"):
                verifier.portable_modules(root)

    def test_maven_origin_compares_bytes_with_staging(self):
        version = verifier.staged_version(STAGING, MODULES)
        with tempfile.TemporaryDirectory() as temporary:
            local = Path(temporary)
            for artifact in ("kotlin-faker", "kotlin-faker-jvm"):
                directory = local / GROUP_PATH / artifact / version
                directory.mkdir(parents=True)
                for suffix in (".pom", ".jar"):
                    shutil.copy(staged(STAGING, artifact, suffix), directory / f"{artifact}-{version}{suffix}")
            verifier.check_maven_origin(STAGING, MODULES, local)
            append_byte(directory / f"kotlin-faker-jvm-{version}.jar")
            with self.assertRaisesRegex(ValueError, "from outside staging"):
                verifier.check_maven_origin(STAGING, MODULES, local)
            shutil.move(directory, local / "moved")
            with self.assertRaisesRegex(ValueError, "did not resolve"):
                verifier.check_maven_origin(STAGING, MODULES, local)


if __name__ == "__main__":
    unittest.main()
