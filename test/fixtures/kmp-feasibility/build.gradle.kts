import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.gradle.testing.jacoco.tasks.JacocoCoverageVerification
import org.gradle.testing.jacoco.tasks.JacocoReport
import org.gradle.testing.jacoco.tasks.JacocoReportBase

plugins {
    kotlin("multiplatform")
    `maven-publish`
    jacoco
}

group = "io.github.serpro69.kfaker.probe"
version = "0.0.0-local"

// One isolated mechanism module; no production publication conventions or remote repository.
publishing {
    repositories {
        maven {
            name = "Probe"
            url = uri(layout.buildDirectory.dir("probe-repository"))
        }
    }
}

val coreDirectory = file("../../../core")
extra["coreDirectory"] = coreDirectory
apply(from = coreDirectory.resolve("gradle/payload.gradle.kts"))

kotlin {
    jvmToolchain(21)
    jvm {
        compilerOptions { jvmTarget.set(JvmTarget.JVM_11) }
        testRuns["test"].executionTask.configure {
            useJUnitPlatform()
            systemProperty("payload.sourceRoot", file("../../../core/src/jvmMain/resources/locales").absolutePath)
            systemProperty("regex.inventory", layout.buildDirectory.file("inventory/regex-inputs.tsv").get().asFile.absolutePath)
            dependsOn("inventoryInputs")
            inputs.file(layout.buildDirectory.file("inventory/regex-inputs.tsv"))
            inputs.dir(file("../../../core/src/jvmMain/resources/locales"))
            javaLauncher.set(javaToolchains.launcherFor {
                languageVersion.set(JavaLanguageVersion.of(
                    providers.gradleProperty("probeTestJdk").getOrElse("21")
                ))
            })
        }
    }
    js {
        browser { testTask { useKarma { useChromeHeadless() } } }
        nodejs()
    }
    iosArm64()
    iosSimulatorArm64()

    sourceSets {
        commonMain {
            kotlin.srcDir(coreDirectory.resolve("src/commonMain/kotlin/io/github/serpro69/kfaker/dictionary/payload"))
            kotlin.srcDir(coreDirectory.resolve("src/commonMain/kotlin/io/github/serpro69/kfaker/random"))
            kotlin.srcDir(coreDirectory.resolve("src/commonMain/kotlin/io/github/serpro69/kfaker/regex"))
            kotlin.srcDir(files(layout.buildDirectory.dir("generated/payload/commonMain"))
                .builtBy(tasks.named("generatePayload")))
            dependencies { implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.11.0") }
        }
        commonTest {
            kotlin.srcDir(coreDirectory.resolve("src/commonTest/kotlin/io/github/serpro69/kfaker/random"))
            kotlin.srcDir(coreDirectory.resolve("src/commonTest/kotlin/io/github/serpro69/kfaker/regex"))
            kotlin.srcDir(files(layout.buildDirectory.dir("generated/payload/commonTest"))
                .builtBy(tasks.named("generatePayload")))
            dependencies {
                implementation(kotlin("test"))
                implementation("org.jetbrains.kotlinx:kotlinx-datetime:0.8.0")
            }
        }
        jvmTest.dependencies {
            implementation(kotlin("test-junit5"))
            implementation("org.yaml:snakeyaml:2.2")
            implementation("com.fasterxml.jackson.core:jackson-databind:2.21.1")
            runtimeOnly("org.junit.jupiter:junit-jupiter-engine:5.11.0")
            runtimeOnly("org.junit.platform:junit-platform-launcher:1.11.0")
        }
    }
}

// Measure the promoted mechanism independently in the fixture as well as in production.
jacoco { toolVersion = "0.8.16" }
val randomClasses = fileTree(layout.buildDirectory.dir("classes/kotlin/jvm/main")) {
    include("io/github/serpro69/kfaker/random/**")
}
val jvmExecutionData = layout.buildDirectory.file("jacoco/jvmTest.exec")
val requireRandomCoverageData = tasks.register("requireRandomCoverageData") {
    dependsOn(tasks.named("jvmTest"))
    doLast {
        check(jvmExecutionData.get().asFile.isFile) { "Missing JVM coverage execution data" }
        check(!randomClasses.isEmpty) { "Missing compiled random mechanism classes" }
    }
}
val randomCoverageReport = tasks.register<JacocoReport>("randomCoverageReport") {
    reports {
        xml.required.set(true)
        html.required.set(true)
    }
}
tasks.register<JacocoCoverageVerification>("randomCoverageVerification") {
    dependsOn(randomCoverageReport)
    violationRules {
        rule {
            limit {
                counter = "CLASS"
                value = "COVEREDCOUNT"
                minimum = "2".toBigDecimal()
            }
            for (metric in listOf("LINE", "BRANCH")) {
                limit {
                    counter = metric
                    minimum = "1.0".toBigDecimal()
                }
            }
        }
    }
}
tasks.withType<JacocoReportBase>().matching { it.name.startsWith("randomCoverage") }.configureEach {
    dependsOn(requireRandomCoverageData)
    executionData(jvmExecutionData)
    classDirectories.setFrom(randomClasses)
    sourceDirectories.setFrom(files(coreDirectory.resolve("src/commonMain/kotlin")))
}

val regexClasses = fileTree(layout.buildDirectory.dir("classes/kotlin/jvm/main")) {
    include("io/github/serpro69/kfaker/regex/**")
}
val requireRegexCoverageData = tasks.register("requireRegexCoverageData") {
    dependsOn(tasks.named("jvmTest"))
    doLast {
        check(jvmExecutionData.get().asFile.isFile) { "Missing JVM coverage execution data" }
        check(!regexClasses.isEmpty) { "Missing compiled regex mechanism classes" }
    }
}
val regexCoverageReport = tasks.register<JacocoReport>("regexCoverageReport") {
    reports {
        xml.required.set(true)
        html.required.set(true)
    }
}
tasks.register<JacocoCoverageVerification>("regexCoverageVerification") {
    dependsOn(regexCoverageReport)
    violationRules {
        rule {
            limit {
                counter = "CLASS"
                value = "COVEREDCOUNT"
                minimum = "9".toBigDecimal()
            }
            for (metric in listOf("LINE", "BRANCH")) {
                limit {
                    counter = metric
                    minimum = "1.0".toBigDecimal()
                }
            }
        }
    }
}
tasks.withType<JacocoReportBase>().matching { it.name.startsWith("regexCoverage") }.configureEach {
    dependsOn(requireRegexCoverageData)
    executionData(jvmExecutionData)
    classDirectories.setFrom(regexClasses)
    sourceDirectories.setFrom(files(coreDirectory.resolve("src/commonMain/kotlin")))
}

// This fixture probes mechanisms only. No Faker code is copied here.
apply(from = "inventory.gradle.kts")

tasks.register("measurePayloadArtifacts") {
    doLast {
        val directory = layout.buildDirectory.get().asFile
        val sizes = sortedMapOf<String, Long>()
        // Measure actual outputs, excluding incremental compiler caches and stale cache versions.
        listOf("libs", "bin", "compileSync/js/test/testDevelopmentExecutable/kotlin").forEach { path ->
            directory.resolve(path).walkTopDown()
                .filter { it.isFile && it.extension in setOf("jar", "klib", "kexe", "js", "mjs") }
                .forEach { sizes[it.relativeTo(directory).invariantSeparatorsPath] = it.length() }
        }
        // KGP emits unpacked klibs for main compilations; these are directories, not .klib files.
        directory.resolve("classes/kotlin").listFiles()?.filter { it.isDirectory && it.name != "jvm" }
            ?.forEach { target ->
                val main = target.resolve("main")
                if (main.isDirectory) {
                    sizes[main.relativeTo(directory).invariantSeparatorsPath + "/"] =
                        main.walkTopDown().filter { it.isFile }.sumOf { it.length() }
                }
            }
        check(sizes.isNotEmpty()) { "Build target artifacts before measuring them" }
        val report = directory.resolve("payload-artifacts.tsv")
        report.writeText("path\tbytes\n" + sizes.entries.joinToString("\n", postfix = "\n") {
            "${it.key}\t${it.value}"
        })
        println(report.readText())
    }
}
