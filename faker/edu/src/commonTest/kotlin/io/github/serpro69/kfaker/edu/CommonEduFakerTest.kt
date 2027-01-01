package io.github.serpro69.kfaker.edu

import io.github.serpro69.kfaker.exception.RetryLimitException
import kotlin.test.*

class CommonEduFakerTest {
    private fun seeded(tag: String = "en") = faker {
        fakerConfig {
            locale = tag
            randomSeed = 0L
        }
    }

    /** One call to every generator function, in declaration order. */
    private fun EduFaker.sample() = listOf(
        job.field(), job.seniority(), job.position(), job.keySkills(), job.employmentType(),
        job.educationLevel(), job.title(),
        educator.schoolName(), educator.secondary(), educator.primary(), educator.university(),
        educator.secondarySchool(), educator.primarySchool(), educator.campus(), educator.subject(),
        educator.degree(), educator.courseName(),
        educator.tertiary.universityType(),
        educator.tertiary.degree.type(), educator.tertiary.degree.courseNumber(),
        science.element(), science.elementSymbol(), science.elementState(),
        science.elementSubcategory(), science.modifier(), science.scientist(), science.tool(),
        science.branch.empiricalNaturalBasic(), science.branch.empiricalNaturalApplied(),
        science.branch.empiricalSocialBasic(), science.branch.empiricalSocialApplied(),
        science.branch.formalBasic(), science.branch.formalApplied(),
        university.prefix(), university.suffix(), university.name(),
    )

    @Test
    fun everyGeneratorDrawsFromTheOwnerStream() {
        // Recorded from the JVM module before it moved to common sources.
        // An independent Python model of the YAML files and SplitMix64 returns the same values.
        assertEquals(
            listOf(
                "Manufacturing", "Chief", "Officer", "Organisation", "Part-time", "Master",
                "Education Strategist", "Iceborough", "High School", "Grade School",
                "Vertapple TAFE", "Flowerlake Secondary College", "Mallowtown Elementary School",
                "Lakeacre Campus", "Computer Science", "Master of Commerce", "Commerce 415",
                "College", "Associate Degree in", "353", "Gallium", "Os", "Liquid",
                "Reactive nonmetal", "Electon", "Noam Chomsky", "Microcentrifuge", "Space Science",
                "Materials Science", "Economics", "Law", "Logic", "Computer Science", "North",
                "College", "The Ohio Institute",
            ),
            seeded().sample(),
        )
    }

    @Test
    fun providersAreCreatedOnceWithoutDrawing() {
        val warmed = seeded()
        // Initialize in a different order from the first use in sample().
        fun providers() = with(warmed) {
            listOf(
                university, science.branch, science, educator.tertiary.degree, educator.tertiary,
                educator, job,
            )
        }
        val created = providers()
        created.zip(providers()).forEach { (first, second) -> assertSame(first, second) }
        assertEquals(seeded().sample(), warmed.sample())
    }

    @Test
    fun nestedExpressionsExpandBeforeDigits() {
        val educator = seeded().educator
        val type = "(Associate Degree in|Bachelor of|Master of)"
        repeat(20) {
            assertTrue(Regex("$type [A-Z].+").matches(educator.degree()))
            assertTrue(Regex("[A-Z].+ [1-5][0-9]{2}").matches(educator.courseName()))
            assertTrue(Regex("[1-5][0-9]{2}").matches(educator.tertiary.degree.courseNumber()))
            assertTrue(Regex("\\w+ (College|TAFE|Technical College|University)").matches(educator.university()))
            assertTrue(Regex("\\w+ (Elementary|Grade|Primary) School").matches(educator.primarySchool()))
        }
    }

    @Test
    fun everyUniqueViewUsesItsProviderDictionaryAndStream() {
        val ordinary = with(seeded()) {
            listOf(
                job.title(), educator.courseName(), educator.tertiary.universityType(),
                educator.tertiary.degree.courseNumber(), science.element(),
                science.branch.formalBasic(), university.name(),
            )
        }
        val unique = with(seeded()) {
            listOf(
                job.unique.title(), educator.unique.courseName(),
                educator.tertiary.unique.universityType(),
                educator.tertiary.degree.unique.courseNumber(), science.unique.element(),
                science.branch.unique.formalBasic(), university.unique.name(),
            )
        }
        assertEquals(ordinary, unique)
    }

    @Test
    fun nestedUniqueViewsKeepSeparateHistories() {
        val tertiary = seeded().educator.tertiary
        val types = setOf("College", "TAFE", "Technical College", "University")
        assertEquals(types, List(4) { tertiary.unique.universityType() }.toSet())
        assertFailsWith<RetryLimitException> { tertiary.unique.universityType() }
        assertContains(types, tertiary.universityType())

        val degree = tertiary.degree
        assertEquals(3, List(3) { degree.unique.type() }.toSet().size)
        assertFailsWith<RetryLimitException> { degree.unique.type() }
        assertTrue(degree.unique.courseNumber().isNotBlank())
        // Nested functions are keyed by their whole dictionary path.
        degree.unique.clear("tertiary\$degree\$type")
        assertTrue(degree.unique.type().isNotBlank())
    }

    @Test
    fun universityNamesCombineCoreNamesAndStates() {
        val prefix = "(The|Northern|North|Western|West|Southern|South|Eastern|East)"
        val suffix = "(University|Institute|College|Academy)"
        val names = seeded().university.let { provider -> List(50) { provider.name() } }
        names.forEach { assertTrue(Regex("$prefix .+|.+ $suffix").matches(it), it) }

        // New Zealand lists complete names, so this template never reaches the core dictionary.
        assertEquals("Victoria University of Wellington", seeded("en-NZ").university.name())
        // de-AT uses the German templates with an Austrian city.
        val german = Regex("Technische (Universität|Hochschule) .+|(Universität|Hochschule) .+|.+ (Universität|Hochschule)")
        val austrian = seeded("de_AT").university
        repeat(20) { austrian.name().let { assertTrue(german.matches(it), it) } }
    }

    @Test
    fun partialLocalesFallBackToEnglish() {
        assertEquals("Technische", seeded("de-AT").university.prefix())
        assertEquals(seeded().university.prefix(), seeded("en-NZ").university.prefix())
        assertEquals(seeded().job.title(), seeded("de-AT").job.title())
        assertEquals(seeded().educator.courseName(), seeded("de-AT").educator.courseName())
        assertFailsWith<IllegalArgumentException> { seeded("zz").job.title() }
    }

    @Test
    fun constructorsUseDefaultConfiguration() {
        for (faker in listOf(EduFaker(), faker {})) {
            assertTrue(faker.job.title().isNotBlank())
        }
    }
}
