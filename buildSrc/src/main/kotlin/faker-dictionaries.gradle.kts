import java.util.zip.ZipFile
import utils.generateExemplars

plugins { kotlin("multiplatform") }

extra["coreDirectory"] = projectDir
apply(from = "gradle/payload.gradle.kts")

val generatedPayload = layout.buildDirectory.dir("generated/payload/commonMain")
val generatedExemplars = layout.buildDirectory.dir("generated/exemplars/commonMain")
val generateLocaleExemplars by tasks.registering {
    val version = libs.versions.icu4j.get()
    inputs.property("icuVersion", version)
    outputs.dir(generatedExemplars)
    doLast {
        generateExemplars(version, generatedExemplars.get().file("LocaleExemplars.kt").asFile)
    }
}

kotlin {
    sourceSets {
        commonMain {
            kotlin.srcDir(files(generatedPayload).builtBy(tasks.named("generatePayload")))
            kotlin.srcDir(files(generatedExemplars).builtBy(generateLocaleExemplars))
            dependencies { implementation(libs.kotlinx.serialization.json) }
        }
        jvmMain { resources.exclude("locales/**") }
    }
}

val verifyEmbeddedDictionaries by tasks.registering {
    val jar = tasks.named<Jar>("jvmJar").flatMap { it.archiveFile }
    inputs.file(jar)
    inputs.dir(generatedPayload)
    dependsOn(tasks.named("generatePayload"))
    doLast {
        val sources = generatedPayload.get().asFileTree.matching { include("*.kt") }
        check(sources.any { it.name == "Payload0.kt" }) { "No generated dictionary suppliers" }
        val prefix = "io/github/serpro69/kfaker/dictionary/payload/"
        ZipFile(jar.get().asFile).use { zip ->
            val entries = zip.entries().asSequence().map { it.name }.toSet()
            val forbidden = entries.filter {
                it.startsWith("locales/") || it.startsWith("probe/") ||
                    it.startsWith(prefix + "GeneratedExpectations") ||
                    it.startsWith(prefix + "PayloadExpectation")
            }
            check(forbidden.isEmpty()) { "Unexpected JVM dictionary entries: $forbidden" }
            // Each generated source contains top-level declarations, including the split indexes.
            for (source in sources) {
                val name = source.nameWithoutExtension.replaceFirstChar { it.uppercase() }
                check("${prefix}${name}Kt.class" in entries) { "Missing JVM dictionary class $name" }
            }
        }
    }
}

tasks.named("check") { dependsOn(verifyEmbeddedDictionaries) }
