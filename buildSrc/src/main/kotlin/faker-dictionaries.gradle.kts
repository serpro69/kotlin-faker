import java.util.zip.ZipFile

plugins { kotlin("multiplatform") }

extra["coreDirectory"] = projectDir
apply(from = "gradle/payload.gradle.kts")

val generatedPayload = layout.buildDirectory.dir("generated/payload/commonMain")
kotlin {
    sourceSets {
        commonMain {
            kotlin.srcDir(files(generatedPayload).builtBy(tasks.named("generatePayload")))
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
        val suppliers = generatedPayload.get().asFile.listFiles()!!.filter {
            it.name.matches(Regex("""Payload\d+\.kt"""))
        }
        check(suppliers.isNotEmpty()) { "No generated dictionary suppliers" }
        ZipFile(jar.get().asFile).use { zip ->
            val entries = zip.entries().asSequence().map { it.name }.toSet()
            check(entries.none { it.startsWith("locales/") || it.startsWith("probe/") }) {
                "Legacy dictionary resources or feasibility code in the JVM JAR"
            }
            for (source in suppliers) {
                val name = "io/github/serpro69/kfaker/dictionary/payload/${source.nameWithoutExtension}Kt.class"
                check(name in entries) { "Missing embedded dictionary supplier $name" }
            }
        }
    }
}

tasks.named("check") { dependsOn(verifyEmbeddedDictionaries) }
