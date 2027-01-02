plugins {
    `faker-multiplatform-conventions`
    `faker-dictionaries`
}

kotlin {
    sourceSets {
        commonMain { dependencies { api(libs.kotlinx.datetime) } }
        jvmTest { dependencies { implementation(libs.guava) } }
    }
}
