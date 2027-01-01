"""Check staged core and domain artifacts and the external consumers that resolved them (Python 3.9+)."""

import argparse
import hashlib
import json
from pathlib import Path
import re
import xml.etree.ElementTree as ET
import zipfile


GROUP = "io.github.serpro69"
ROOT = "kotlin-faker"
# Published portable modules and their entry points. Domain modules expose core transitively.
MODULES = {
    ROOT: "Faker",
    "kotlin-faker-books": "books/BooksFaker",
    "kotlin-faker-edu": "edu/EduFaker",
}
TARGETS = ("jvm", "js", "iosarm64", "iossimulatorarm64")
CONSUMER = Path("test/fixtures/kmp-feasibility/consumer")
COMMON_CASES = {
    "publishedProvidersShareTheReviewedSeededStream",
    "everyBundledLocaleIsPublished",
    "uniqueViewsAndClearingWorkThroughThePublishedApi",
    "patternsAndTimestampsUseThePublishedRuntime",
    "domainFakersUseCoreWithoutDeclaringIt",
    "domainLocalesAndUniqueViewsUsePublishedDictionaries",
}
JAVA_CASES = {
    "rootCoordinateSuppliesTheJvmJar",
    "javaCallsUseDefaultsAndTheSeededStream",
    "publicDateTypesArriveTransitively",
    "classGenerationFindsReflectionAtRuntime",
}
JVM_CASES = JAVA_CASES | {"kotlinUsesTheSharedFacadeAndJvmExtensions"}
REPORTS = {
    "jvmTest": ("build/test-results/jvmTest", COMMON_CASES),
    "jsNodeTest": ("build/test-results/jsNodeTest", COMMON_CASES),
    "jsBrowserTest": ("build/test-results/jsBrowserTest", COMMON_CASES),
    "iosSimulatorArm64Test": ("build/test-results/iosSimulatorArm64Test", COMMON_CASES),
    "jvm-metadata": ("jvm/build/metadata/test-results/test", JVM_CASES),
    "jvm-pom": ("jvm/build/pom/test-results/test", JVM_CASES),
    "maven": ("maven/build/surefire-reports", JAVA_CASES),
}
# Probe and test code, and the dictionary resources that embedded data replaced.
FORBIDDEN = re.compile(r"(^|[/_.])(probe|consumer|control|locales)[/.]|Expectation|\.(ya?ml|properties)$")


def is_published_package(name: str) -> bool:
    return name == f"{GROUP}.kfaker" or name.startswith(f"{GROUP}.kfaker.")


def require(condition: bool, message: str) -> None:
    if not condition:
        raise ValueError(message)


def staged_version(repository: Path) -> str:
    """Return the version shared by every portable module."""
    found = set()
    for name in MODULES:
        root = repository / GROUP.replace(".", "/") / name
        versions = [path.name for path in root.iterdir() if path.is_dir()] if root.is_dir() else []
        require(len(versions) == 1, f"Expected one staged {name} version, found {versions}")
        found.update(versions)
    require(len(found) == 1, f"Modules are staged with different versions: {found}")
    return found.pop()


def check_archive(path: Path, entry_point: str) -> None:
    with zipfile.ZipFile(path) as archive:
        names = [name for name in archive.namelist() if not name.endswith("/")]
        bad = [name for name in names if FORBIDDEN.search(name)]
        require(not bad, f"{path.name}: unexpected entries {bad[:5]}")
        if path.name.endswith("-sources.jar"):
            sources = [name for name in names if name.endswith((".kt", ".java"))]
            require(bool(sources), f"{path.name}: no sources")
            for name in sources:
                package = re.search(r"(?m)^package\s+([\w.]+)", archive.read(name).decode())
                require(package is not None and is_published_package(package[1]),
                        f"{path.name}: {name} is outside the published package")
        elif path.suffix == ".klib":
            prefix = "default/linkdata/package_"
            packages = {name[len(prefix):].split("/")[0] for name in names if name.startswith(prefix)}
            package = ".".join([f"{GROUP}.kfaker", *entry_point.split("/")[:-1]])
            require(package in packages, f"{path.name}: no {package} package")
            foreign = {name for name in packages if not is_published_package(name)}
            require(not foreign, f"{path.name}: foreign packages {foreign}")
        elif "-jvm-" in path.name and not path.name.endswith("-javadoc.jar"):
            prefix = GROUP.replace(".", "/") + "/kfaker/"
            foreign = [name for name in names if not name.startswith((prefix, "META-INF/"))]
            require(not foreign, f"{path.name}: unexpected entries {foreign[:5]}")
            # Legacy dictionaries shipped as JSON. Code is the only payload representation now.
            other = [name for name in names if name.startswith(prefix) and not name.endswith(".class")]
            require(not other, f"{path.name}: resources beside classes {other[:5]}")
            require(f"{prefix}{entry_point}.class" in names, f"{path.name}: no {entry_point} class")


def staged_module(repository: Path, artifact: str, version: str) -> Path:
    """Return the newest metadata file. Snapshot files carry a timestamp in place of -SNAPSHOT."""
    directory = repository / GROUP.replace(".", "/") / artifact / version
    metadata = sorted(directory.glob("*.module"))
    require(bool(metadata), f"{artifact}: no staged module metadata in {directory}")
    return metadata[-1]


def sha256(path: Path) -> str:
    return hashlib.sha256(path.read_bytes()).hexdigest()


POM = {"m": "http://maven.apache.org/POM/4.0.0"}


def pom_dependencies(pom: ET.Element) -> list:
    return [tuple(item.findtext(f"m:{field}", namespaces=POM) for field in ("groupId", "artifactId", "version", "scope"))
            for item in pom.findall("m:dependencies/m:dependency", POM)]


def check_module(repository: Path, artifact: str, version: str, entry_point: str) -> tuple:
    """Return the module metadata and POM after checking every staged archive."""
    metadata = staged_module(repository, artifact, version)
    directory, stem = metadata.parent, metadata.stem
    module = json.loads(metadata.read_text())
    advertised = {item["url"]: item for variant in module["variants"] for item in variant.get("files", [])}
    require(bool(advertised), f"{artifact}: metadata advertises no files")
    for url, item in advertised.items():
        path = directory / url.replace(f"{artifact}-{version}", stem, 1)
        require(path.is_file(), f"{artifact}: missing advertised file {path.name}")
        require(sha256(path) == item["sha256"], f"{artifact}: checksum mismatch for {path.name}")
    # Includes the Javadoc JAR, which is published without appearing in the metadata.
    for path in directory.glob(f"{stem}*"):
        if path.suffix in (".jar", ".klib"):
            check_archive(path, entry_point)
    return module, ET.parse(directory / f"{stem}.pom").getroot()


def check_artifacts(repository: Path, targets: list) -> None:
    version = staged_version(repository)
    for name, entry_point in MODULES.items():
        check_root(repository, name, version, entry_point)
        for target in targets:
            check_target(repository, name, target, version, entry_point)


def check_root(repository: Path, name: str, version: str, entry_point: str) -> None:
    module, pom = check_module(repository, name, version, entry_point)
    redirects = {variant["available-at"]["module"] for variant in module["variants"] if "available-at" in variant}
    require(redirects == {f"{name}-{target}" for target in TARGETS}, f"{name}: root metadata targets {redirects}")
    require(pom_dependencies(pom) == [(GROUP, f"{name}-jvm", version, "compile")],
            f"{name}: Root POM dependencies {pom_dependencies(pom)}")
    require(pom.findtext("m:packaging", namespaces=POM) == "pom", f"{name}: Root POM packaging is not pom")


def check_target(repository: Path, name: str, target: str, version: str, entry_point: str) -> None:
    module, pom = check_module(repository, f"{name}-{target}", version, entry_point)
    dependencies = pom_dependencies(pom)
    groups = {group for group, *_ in dependencies}
    require(groups <= {GROUP, "org.jetbrains.kotlin", "org.jetbrains.kotlinx"}, f"{name}-{target}: dependencies on {groups}")
    # Public domain classes inherit core types. Core itself depends on no other module.
    own = [item for item in dependencies if item[0] == GROUP]
    expected = [] if name == ROOT else [(GROUP, f"{ROOT}-{target}", version, "compile")]
    require(own == expected, f"{name}-{target}: POM dependencies on Faker modules {own}")
    for variant in module["variants"]:
        if variant["attributes"].get("org.gradle.category") != "library":
            continue
        modules = [(item["module"], item["version"]["requires"]) for item in variant.get("dependencies", [])
                   if item["group"] == GROUP]
        require(modules == ([] if name == ROOT else [(ROOT, version)]),
                f"{name}-{target}: {variant['name']} depends on Faker modules {modules}")
    print(f"{name}-{target}:{version}: metadata, checksums and archives verified")


def check_consumer(root: Path, reports: list) -> None:
    for report in reports:
        location, expected = REPORTS[report]
        cases = [case for path in (root / CONSUMER / location).glob("TEST-*.xml")
                 for case in ET.parse(path).iter("testcase")]
        # JVM adds () and each KMP runner appends its own [target] suffix.
        names = sorted(case.attrib["name"].split("[", 1)[0].removesuffix("()") for case in cases)
        require(names == sorted(expected), f"{report}: unexpected, missing or repeated cases {names}")
        bad = [case.attrib["name"] for case in cases
               if any(case.find(status) is not None for status in ("skipped", "failure", "error"))]
        require(not bad, f"{report}: unsuccessful cases {bad}")
        print(f"{report}: {len(cases)} published consumer cases")


def check_maven_origin(repository: Path, local: Path) -> None:
    """Maven cannot restrict a group to one repository, so compare what it used with staging."""
    version = staged_version(repository)
    for artifact in (ROOT, f"{ROOT}-jvm"):
        metadata = staged_module(repository, artifact, version)
        for suffix in (".pom", ".jar"):
            resolved = local / GROUP.replace(".", "/") / artifact / version / f"{artifact}-{version}{suffix}"
            require(resolved.is_file(), f"Maven did not resolve {resolved.name}")
            require(sha256(resolved) == sha256(metadata.parent / f"{metadata.stem}{suffix}"),
                    f"Maven resolved {resolved.name} from outside staging")
    print(f"maven: resolved {ROOT}:{version} from staging")


if __name__ == "__main__":
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--root", type=Path, default=Path.cwd())
    commands = parser.add_subparsers(dest="command", required=True)
    commands.add_parser("version", help="print the single staged core version")
    commands.add_parser("artifacts").add_argument("targets", nargs="*", default=list(TARGETS))
    commands.add_parser("maven-origin").add_argument("local_repository", type=Path)
    commands.add_parser("consumer").add_argument("reports", nargs="+", choices=REPORTS)
    arguments = parser.parse_args()
    staging = arguments.root / "build/maven-repo"
    if arguments.command == "version":
        print(staged_version(staging))
    elif arguments.command == "artifacts":
        require(set(arguments.targets) <= set(TARGETS), f"Targets are {TARGETS}")
        check_artifacts(staging, arguments.targets)
    elif arguments.command == "maven-origin":
        check_maven_origin(staging, arguments.local_repository)
    else:
        check_consumer(arguments.root, arguments.reports)
