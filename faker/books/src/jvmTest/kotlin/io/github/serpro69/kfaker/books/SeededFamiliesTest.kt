package io.github.serpro69.kfaker.books

import io.github.serpro69.kfaker.Faker as CoreFaker
import io.github.serpro69.kfaker.fakerConfig
import io.kotest.core.spec.style.DescribeSpec
import io.kotest.matchers.shouldBe
import kotlin.random.Random

class SeededFamiliesTest :
    DescribeSpec({
        it("uses the same random service for unique Dune defaults and subsequent calls") {
            val config = fakerConfig { randomSeed = 42 }
            val books = BooksFaker(config)
            val replay = BooksFaker(config)
            books.dune.unique.quotes() shouldBe replay.dune.quotes()
            books.dune.sayings() shouldBe replay.dune.sayings()
        }

        // Book.author expands exactly the Name.name expression in the core dictionary.
        it("starts both families at the same seed and advances them independently") {
            val config = fakerConfig { randomSeed = -1 }
            val core = CoreFaker(config)
            val books = BooksFaker(config)
            val names = List(5) { core.name.name() }
            List(5) { books.book.author() } shouldBe names
            books.book.author() shouldBe core.name.name()
        }

        it("consumes a shared injected source in interleaved family order") {
            val config = fakerConfig { random = Random(42) }
            val core = CoreFaker(config)
            val books = BooksFaker(config)
            val replay = CoreFaker(fakerConfig { random = Random(42) })
            core.name.name() shouldBe replay.name.name()
            books.book.author() shouldBe replay.name.name()
            core.random.nextLong() shouldBe replay.random.nextLong()
        }
    })
