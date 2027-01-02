package consumer;

import static io.github.serpro69.kfaker.FunctionalUtil.fromConsumer;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.serpro69.kfaker.Faker;
import io.github.serpro69.kfaker.FakerConfig;
import io.github.serpro69.kfaker.FakerExtKt;
import io.github.serpro69.kfaker.provider.misc.RandomClassProvider;
import java.util.List;
import kotlinx.datetime.ConvertersKt;
import org.junit.jupiter.api.Test;

/** Gradle and Maven both run this class against the staged artifacts. */
class JavaCoreTest {
    public static class Batch {
        public final List<Long> ids;

        public Batch(List<Long> ids) {
            this.ids = ids;
        }
    }

    private static Faker seeded() {
        return new Faker(FakerConfig.builder().withRandomSeed(0L).build());
    }

    @Test
    void rootCoordinateSuppliesTheJvmJar() {
        String location = Faker.class.getProtectionDomain().getCodeSource().getLocation().getPath();
        assertTrue(location.contains("/kotlin-faker-jvm"), location);
    }

    @Test
    void javaCallsUseDefaultsAndTheSeededStream() {
        assertEquals("United States of America", new Faker().getAddress().defaultCountry());
        Faker faker = seeded();
        assertEquals("Reicherttown", faker.getAddress().city());
        assertEquals("purple", faker.getColor().name());
        assertThrows(IllegalArgumentException.class, () -> faker.getString().regexify("(?=a)a"));
    }

    @Test
    void publicDateTypesArriveTransitively() {
        var reference = ConvertersKt.toKotlinLocalDate(java.time.LocalDate.of(2024, 2, 29));
        var birthday = ConvertersKt.toJavaLocalDate(seeded().getPerson().birthDate(30L, reference));
        assertTrue(birthday.isAfter(java.time.LocalDate.of(1993, 2, 28)));
        assertTrue(birthday.isBefore(java.time.LocalDate.of(1994, 3, 1)));
    }

    @Test
    void classGenerationFindsReflectionAtRuntime() {
        RandomClassProvider classes = FakerExtKt.randomClassProvider(
            seeded(), fromConsumer(settings -> settings.setCollectionsSize(2)));
        assertEquals(List.of(-2152535657050944081L, 7960286522194355700L),
            classes.randomClassInstance(Batch.class).ids);
    }
}
