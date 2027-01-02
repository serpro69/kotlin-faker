package io.github.serpro69.kfaker.music.integration

import io.github.serpro69.kfaker.music.MusicFaker
import io.github.serpro69.kfaker.music.faker
import io.github.serpro69.kfaker.test.helper.`every public function in each provider is invoked without exceptions`
import io.github.serpro69.kfaker.test.helper.`faker instance is initialized with custom locale`
import io.github.serpro69.kfaker.test.helper.hasUnexpectedDuplicateWords
import io.kotest.core.spec.style.DescribeSpec
import io.kotest.matchers.shouldBe

class MusicFakerIT :
    DescribeSpec({
        `every public function in each provider is invoked without exceptions`(MusicFaker())

        it("recognizes Sweet Sweet only as a Smashing Pumpkins song title") {
            hasUnexpectedDuplicateWords("smashingPumpkins", "songs", "Sweet Sweet") shouldBe false
            hasUnexpectedDuplicateWords("smashingPumpkins", "songs", "Suffer Suffer") shouldBe true
            hasUnexpectedDuplicateWords("smashingPumpkins", "albums", "Sweet Sweet") shouldBe true
            hasUnexpectedDuplicateWords("pearlJam", "songs", "Sweet Sweet") shouldBe true
        }

        `faker instance is initialized with custom locale` { faker {} }
    })
