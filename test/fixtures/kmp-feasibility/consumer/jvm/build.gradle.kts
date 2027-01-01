import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins { kotlin("jvm") }

// Keep the reports of both resolution modes.
val pomOnly = providers.gradleProperty("pomOnly").map { it.toBoolean() }.getOrElse(false)
layout.buildDirectory = file(if (pomOnly) "build/pom" else "build/metadata")

dependencies {
    implementation(staged.core)
    testImplementation(kotlin("test-junit5"))
    testRuntimeOnly("org.junit.jupiter:junit-jupiter-engine:5.11.0")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher:1.11.0")
}

kotlin {
    jvmToolchain(21)
    compilerOptions { jvmTarget.set(JvmTarget.JVM_11) }
}

tasks.withType<JavaCompile>().configureEach { options.release.set(11) }

tasks.test {
    useJUnitPlatform()
    javaLauncher.set(javaToolchains.launcherFor {
        languageVersion.set(JavaLanguageVersion.of(
            providers.gradleProperty("consumerTestJdk").getOrElse("21")
        ))
    })
    // Both modes end at the same JAR, so check which metadata selected it.
    val resolution = configurations.testRuntimeClasspath.map { it.incoming.resolutionResult }
    val expected = if (pomOnly) "runtime" else "jvmRuntimeElements-published"
    doFirst {
        val variants = resolution.get().allComponents
            .filter { it.moduleVersion?.group == "io.github.serpro69" }
            .associate { it.moduleVersion!!.name to it.variants.map { v -> v.displayName } }
        check(variants == listOf("kotlin-faker", "kotlin-faker-jvm").associateWith { listOf(expected) }) {
            "Unexpected core variants: $variants"
        }
    }
}
