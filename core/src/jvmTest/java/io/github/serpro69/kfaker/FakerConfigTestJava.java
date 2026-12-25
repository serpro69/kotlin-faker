package io.github.serpro69.kfaker;

import io.github.serpro69.kfaker.provider.misc.RandomClassProvider;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import org.junit.jupiter.api.Test;

import kotlin.random.Random;
import kotlin.time.Instant;
import kotlinx.datetime.ConvertersKt;
import kotlinx.datetime.UtcOffset;

import static io.github.serpro69.kfaker.FunctionalUtil.fromConsumer;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class FakerConfigTestJava {

    private enum Choice { FIRST, SECOND }

    @Test
    void drawEnumsFromJavaClasses() {
        IRandom random = new Faker(FakerConfig.builder().withRandomSeed(0L).build()).getRandom();
        assertEquals(Choice.SECOND, RandomJvmKt.nextEnum(random, Choice.class));
        assertEquals(Choice.FIRST, RandomJvmKt.nextEnum(random, Choice.class, e -> e == Choice.FIRST));
        assertEquals(487617019471545679L, random.nextLong());
    }

    public static class Batch {
        public final List<Long> ids;

        public Batch(List<Long> ids) {
            this.ids = ids;
        }
    }

    @Test
    void generateClassWithConfiguredCollectionSize() {
        // --8<-- [start:java_class_provider]
        Faker faker = new Faker(FakerConfig.builder().withRandomSeed(0L).build());
        RandomClassProvider classes = FakerExtKt.randomClassProvider(
            faker, fromConsumer(settings -> settings.setCollectionsSize(2))
        );
        Batch batch = classes.randomClassInstance(Batch.class);
        // --8<-- [end:java_class_provider]
        assertEquals(List.of(-2152535657050944081L, 7960286522194355700L), batch.ids);
        assertEquals(487617019471545679L, faker.getRandom().nextLong());
        assertEquals(1, FakerExtKt.randomClassProvider(faker).randomClassInstance(Batch.class).ids.size());
    }

    @Test
    void useLanguageTagsForLocaleStrings() {
        var random = new Faker(FakerConfig.builder().withRandomSeed(0L).build()).getRandom();
        String tag = java.util.Locale.forLanguageTag("eo").toLanguageTag();
        assertEquals("DDueAT(‘:N6y", random.randomString(12, tag, true, true, true, true));
        assertEquals("YlzvFVH", random.randomString(4, 8, "fil-PH", true, false, false, false));
    }

    @Test
    void rejectJvmDatesOutsideThePortableRangeBeforeDrawing() {
        Faker faker = new Faker(FakerConfig.builder().withRandomSeed(0L).build());
        var beyond = ConvertersKt.toKotlinLocalDate(java.time.LocalDate.of(1_000_000, 1, 1));
        assertThrows(IllegalArgumentException.class, () -> faker.getPerson().birthDate(0L, beyond));
        assertEquals(-2152535657050944081L, faker.getRandom().nextLong());
    }

    @Test
    void convertFixedOffsetTimestamp() {
        // --8<-- [start:java_timestamp]
        Faker faker = new Faker(FakerConfig.builder().withRandomSeed(42L).build());
        Instant at = Instant.Companion.parse("2024-02-29T23:30:00Z");
        UtcOffset offset = ConvertersKt.toKotlinUtcOffset(ZoneOffset.ofHours(2));
        FakerTimestamp timestamp = faker.getRandom().randomDate(at, at, offset);
        OffsetDateTime result = FakerTimestampJvmKt.toJavaOffsetDateTime(timestamp);
        // --8<-- [end:java_timestamp]
        assertEquals(OffsetDateTime.parse("2024-03-01T01:30:00+02:00"), result);
    }

    @Test
    void testConfiguringFakerInJava() {
        FakerConfig fakerConfig = FakerConfigBuilder.fakerConfig(fromConsumer(builder -> {
            builder.setLocale("en-AU");
            builder.setRandom(Random.Default);
        }));

        String name = new Faker(fakerConfig).getName().name();

        assertNotEquals("", name);
    }
}
