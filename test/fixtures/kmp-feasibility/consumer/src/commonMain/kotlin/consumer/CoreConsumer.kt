package consumer

import io.github.serpro69.kfaker.Faker
import io.github.serpro69.kfaker.faker

// This declaration must compile against published common metadata, not only platform classes.
fun createFaker(locale: String = "en"): Faker = faker {
    fakerConfig {
        this.locale = locale
        randomSeed = 0L
        uniqueGeneratorRetryLimit = 1
    }
}
