package consumer

import io.github.serpro69.kfaker.faker
import io.github.serpro69.kfaker.randomClassProvider
import io.github.serpro69.kfaker.toJavaOffsetDateTime
import java.time.OffsetDateTime
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Instant

class KotlinCoreTest {
    class Person(val id: Long, val tags: List<String>)

    private fun seeded() = faker { fakerConfig { randomSeed = 0L } }

    @Test
    fun kotlinUsesTheSharedFacadeAndJvmExtensions() {
        assertEquals("Reicherttown", seeded().address.city())
        val classes = seeded().randomClassProvider { collectionsSize = 2 }
        val person = classes.randomClassInstance<Person>()
        assertEquals(-2152535657050944081L, person.id)
        assertEquals(2, person.tags.size)
        val at = Instant.parse("2024-02-29T23:30:00Z")
        assertEquals(
            OffsetDateTime.parse("2024-02-29T23:30:00Z"),
            seeded().random.randomDate(at, at).toJavaOffsetDateTime(),
        )
    }
}
