package io.github.serpro69.kfaker.databases

import io.github.serpro69.kfaker.Faker as CoreFaker
import io.github.serpro69.kfaker.exception.RetryLimitException
import io.github.serpro69.kfaker.fakerConfig
import kotlin.test.*
import kotlin.time.Clock
import kotlin.time.Instant

class CommonDatabasesFakerTest {
    private fun config(tag: String = "en", retries: Int = 100) = fakerConfig {
        locale = tag
        randomSeed = 0L
        uniqueGeneratorRetryLimit = retries
    }

    private fun seeded(tag: String = "en") = DatabasesFaker(config(tag))

    /** One call to every generator except mongodbObjectId(), which reads the clock. */
    private fun DatabasesFaker.sample() = listOf(
        database.columnName(),
        mariaDB.dataType(), mariaDB.engine(),
        msSQLServer.dataType(),
        mySQL.dataType(), mySQL.engine(),
        oracleDB.dataType(),
        postgreSQL.dataType(), postgreSQL.collation(),
    )

    @Test
    fun everyGeneratorDrawsFromTheOwnerStream() {
        // Checked by the independent model in test/fixtures/kmp-feasibility/provider_reference.py.
        assertEquals(
            listOf(
                "id", "TEXT", "MyISAM", "SMALLDATETIME", "POLYGON", "MEMORY", "NVARCHAR2", "REAL",
                "en.UTF-8",
            ),
            seeded().sample(),
        )
    }

    /** Checks the first ID of a seeded faker against core's timestamp for the same clock reading. */
    private fun assertSeededObjectId(generate: () -> String) {
        val before = Clock.System.now().epochSeconds
        val id = generate()
        val after = Clock.System.now().epochSeconds
        // The reference time is exclusive, so a fraction of a second allows one more whole second.
        val allowed = (before..after + 1).map { bound ->
            val date = CoreFaker(config()).random.randomPastDate(at = Instant.fromEpochSeconds(bound))
            date.instant.epochSeconds.toString(16) + "0".repeat(16)
        }
        assertContains(allowed, id)
    }

    @Test
    fun objectIdsStartWithASeededPastTimestamp() {
        assertSeededObjectId { seeded().database.mongodbObjectId() }
        assertSeededObjectId { seeded().database.unique.mongodbObjectId() }

        val database = seeded().database
        repeat(50) {
            val id = database.mongodbObjectId()
            // Early timestamps are not padded, so the ID can be shorter than 24 digits.
            assertTrue(Regex("^[0-9a-f]{1,8}0{16}$").matches(id), id)
            assertTrue(id.dropLast(16).toLong(16) <= Clock.System.now().epochSeconds, id)
        }
    }

    @Test
    fun providersAreCreatedOnceWithoutDrawing() {
        val warmed = seeded()
        // Initialize in a different order from the first use in sample().
        fun providers() = with(warmed) {
            listOf(postgreSQL, oracleDB, mySQL, msSQLServer, mariaDB, database)
        }
        val created = providers()
        created.zip(providers()).forEach { (first, second) -> assertSame(first, second) }
        assertEquals(seeded().sample(), warmed.sample())
    }

    @Test
    fun everyUniqueViewUsesItsProviderDictionaryAndStream() {
        val ordinary = with(seeded()) {
            listOf(
                database.columnName(), mariaDB.dataType(), msSQLServer.dataType(), mySQL.dataType(),
                oracleDB.dataType(), postgreSQL.dataType(),
            )
        }
        val unique = with(seeded()) {
            listOf(
                database.unique.columnName(), mariaDB.unique.dataType(),
                msSQLServer.unique.dataType(), mySQL.unique.dataType(),
                oracleDB.unique.dataType(), postgreSQL.unique.dataType(),
            )
        }
        assertEquals(ordinary, unique)
    }

    @Test
    fun productsKeepTheirOwnDictionariesAndUniqueHistory() {
        // All five products share the primary category, and both engine lists use the same key.
        val faker = DatabasesFaker(config(retries = 1_000))
        val mysql = List(8) { faker.mySQL.unique.engine() }.toSet()
        assertEquals(
            setOf("InnoDB", "MyISAM", "MEMORY", "CSV", "ARCHIVE", "BLACKHOLE", "MERGE", "FEDERATED"),
            mysql,
        )
        assertFailsWith<RetryLimitException> { faker.mySQL.unique.engine() }
        val maria = List(11) { faker.mariaDB.unique.engine() }.toSet()
        assertEquals(11, maria.size)
        assertTrue((mysql intersect maria).isNotEmpty())
        assertContains(List(22) { faker.oracleDB.unique.dataType() }, "TIMESTAMP WITH LOCAL TIME ZONE")
    }

    @Test
    fun collationUsesTheConfiguredLocaleText() {
        assertEquals("uk.UTF-8", seeded("uk").postgreSQL.collation())
        // The tag is not normalized, and the unique view keeps the same configuration.
        assertEquals("de_AT.UTF-8", seeded("de_AT").postgreSQL.collation())
        assertEquals("de-AT.UTF-8", seeded("de-AT").postgreSQL.unique.collation())
    }

    @Test
    fun localesWithoutDatabaseDataFallBackToEnglish() {
        // Only the collation, which comes last, depends on the locale.
        assertEquals(seeded().sample().dropLast(1), seeded("ja").sample().dropLast(1))
        assertFailsWith<IllegalArgumentException> { seeded("zz").mySQL.engine() }
    }

    @Test
    fun constructorsUseDefaultConfiguration() {
        for (faker in listOf(DatabasesFaker(), faker {})) {
            assertTrue(faker.database.columnName().isNotBlank())
        }
    }
}
