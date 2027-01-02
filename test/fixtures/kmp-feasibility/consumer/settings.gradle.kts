pluginManagement {
    repositories {
        gradlePluginPortal()
        mavenCentral()
    }
    // The declared minimum consumer compiler for JVM and KMP. The producer uses a newer one.
    plugins {
        kotlin("multiplatform") version "2.3.20"
        kotlin("jvm") version "2.3.20"
    }
}

val staging = rootDir.resolve("../../../../build/maven-repo").canonicalFile
val staged = staging.resolve("io/github/serpro69/kotlin-faker").listFiles()
    ?.filter { it.isDirectory }?.map { it.name }.orEmpty()
val coreVersion = staged.singleOrNull() ?: error("Stage exactly one core version in $staging. Found $staged")
// The staging tasks record which modules use the portable convention.
val portableModules = (groovy.json.JsonSlurper()
    .parse(rootDir.resolve("../../../../build/kmp-evidence/modules.json")) as List<*>)
    .map { (it as Map<*, *>)["path"].toString().substringAfterLast(':') }
// Reads only POMs, as tools without Gradle metadata support do.
val pomOnly = providers.gradleProperty("pomOnly").map { it.toBoolean() }.getOrElse(false)

dependencyResolutionManagement {
    repositories {
        // Exclusive: core can come only from staging, never from Central.
        exclusiveContent {
            forRepository {
                maven {
                    name = "StagedCore"
                    url = uri(staging)
                    if (pomOnly) metadataSources {
                        mavenPom()
                        artifact()
                        // The POM marker would otherwise redirect Gradle to the .module file.
                        ignoreGradleMetadataRedirection()
                    }
                }
            }
            filter { includeGroup("io.github.serpro69") }
        }
        mavenCentral()
    }
    versionCatalogs {
        create("staged") {
            library("core", "io.github.serpro69", "kotlin-faker").version(coreVersion)
            val domains = portableModules - "kotlin-faker"
            domains.forEach { library(it, "io.github.serpro69", it).version(coreVersion) }
            bundle("domains", domains)
        }
    }
}

// Independent build: no includes of the producer, source sharing, Maven Local or substitution.
rootProject.name = "kfaker-core-consumer"
include(":jvm")
