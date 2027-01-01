"""Alter copies of the staged core repository and require verify_core_publication.py to reject each."""

import hashlib
import json
from pathlib import Path
import shutil
import tempfile
import unittest
import zipfile

import verify_core_publication as verifier

STAGING = Path(__file__).resolve().parents[1] / "build/maven-repo"
GROUP_PATH = Path("io/github/serpro69")


def staged(repository: Path, artifact: str, suffix: str) -> Path:
    metadata = verifier.staged_module(repository, artifact, verifier.staged_version(repository))
    return metadata.with_name(metadata.stem + suffix)


def add_entry(repository: Path, artifact: str, suffix: str, name: str, text: str = "package probe\n") -> None:
    path = staged(repository, artifact, suffix)
    with zipfile.ZipFile(path, "a") as archive:
        archive.writestr(name, text)
    # Keep the advertised checksum valid, so only the content check can fail.
    metadata = staged(repository, artifact, ".module")
    module = json.loads(metadata.read_text())
    advertised = path.name.replace(metadata.stem, f"{artifact}-{verifier.staged_version(repository)}", 1)
    for variant in module["variants"]:
        for item in variant.get("files", []):
            if item["url"] == advertised:
                item["sha256"] = hashlib.sha256(path.read_bytes()).hexdigest()
    metadata.write_text(json.dumps(module))


def edit_root_pom(repository: Path, old: str, new: str) -> None:
    pom = staged(repository, "kotlin-faker", ".pom")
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
                verifier.check_artifacts(repository, list(verifier.TARGETS))

    def test_accepts_staging_and_rejects_altered_copies(self):
        verifier.check_artifacts(STAGING, list(verifier.TARGETS))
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
        self.rejects("Root POM dependencies", lambda r: edit_root_pom(r, jvm, js))
        self.rejects("packaging", lambda r: edit_root_pom(r, "<packaging>pom", "<packaging>jar"))
        self.rejects("Expected one staged", lambda r: (r / GROUP_PATH / "kotlin-faker/9.9.9").mkdir())

    def test_maven_origin_compares_bytes_with_staging(self):
        version = verifier.staged_version(STAGING)
        with tempfile.TemporaryDirectory() as temporary:
            local = Path(temporary)
            for artifact in ("kotlin-faker", "kotlin-faker-jvm"):
                directory = local / GROUP_PATH / artifact / version
                directory.mkdir(parents=True)
                for suffix in (".pom", ".jar"):
                    shutil.copy(staged(STAGING, artifact, suffix), directory / f"{artifact}-{version}{suffix}")
            verifier.check_maven_origin(STAGING, local)
            append_byte(directory / f"kotlin-faker-jvm-{version}.jar")
            with self.assertRaisesRegex(ValueError, "from outside staging"):
                verifier.check_maven_origin(STAGING, local)
            shutil.move(directory, local / "moved")
            with self.assertRaisesRegex(ValueError, "did not resolve"):
                verifier.check_maven_origin(STAGING, local)


if __name__ == "__main__":
    unittest.main()
