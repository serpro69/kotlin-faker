/**
 * Plugin for portable :faker:* modules. A module replaces `faker-provider-conventions` with this
 * plugin when its sources move to commonMain. JVM-only modules keep the old convention.
 */
plugins { id("faker-multiplatform-conventions") }

kotlin {
    sourceSets {
        // Public classes inherit core types, so every variant must expose core transitively.
        commonMain { dependencies { api(project(":kotlin-faker")) } }
        jvmTest {
            dependencies {
                // JVM-only reflection helpers. Common tests call providers directly.
                implementation(project(":test", "testHelper"))
            }
        }
    }
}
