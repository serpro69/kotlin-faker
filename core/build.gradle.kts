plugins {
    `faker-multiplatform-conventions`
    `faker-dictionaries`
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
