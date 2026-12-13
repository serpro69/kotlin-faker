import org.jetbrains.kotlin.gradle.targets.js.testing.KotlinJsTest

plugins {
    `faker-multiplatform-conventions`
    `faker-dictionaries`
}

// Decoding all 666 projections took 3.4s on a Windows runner during parallel JVM tests.
tasks.withType<KotlinJsTest>().configureEach {
    if (name == "jsNodeTest") useMocha { timeout = "10s" }
}

kotlin {
    sourceSets {
        jvmMain {
            dependencies {
                implementation(libs.icu4j)
                implementation(libs.rgxgen)
            }
        }
        jvmTest { dependencies { implementation(libs.guava) } }
    }
}
