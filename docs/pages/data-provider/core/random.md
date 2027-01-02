---
title: random
faker: core
---

## `Faker().random`

Use `faker.random` for successive draws from a Faker's stream. A single positive bound is
exclusive. Ranges and two-argument intervals include both endpoints.

**Next major release** — Earlier JVM versions excluded the upper endpoint of both
`nextLong(min, max)` and `nextLong(longRange)`. Now `nextLong(7L..7L)` returns `7L` and
`nextLong(6L, 8L)` can return `8L`. To retain an exclusive upper bound, pass
`min until upperExclusive` with `min < upperExclusive`. Empty ranges fail before a draw.

=== "kotlin :material-language-kotlin:"
    ```kotlin
    Faker().random.nextInt()

    Faker().random.nextInt(bound = 42)

    Faker().random.nextInt(intRange = 0..42)

    Faker().random.nextInt(min = 0, max = 42)

    Faker().random.nextLong()

    Faker().random.nextLong(bound = 42)

    Faker().random.nextLong(longRange = 0L..42L)

    Faker().random.nextLong(min = 0, max = 42)

    Faker().random.nextDouble()

    Faker().random.nextChar()

    Faker().random.nextEnum<MyEnum>()

    Faker().random.nextBoolean()

    Faker().random.randomValue(listOf(1, 2, 3))

    Faker().random.randomString()

    Faker().random.nextUUID()

    Faker().random.randomSublist(listOf(1, 2, 3, 4, 5, 6))

    // and more
    ```

## Enum entries

Use `random.nextEnum<MyEnum>()` or pass an array of entries. With a predicate,
`random.nextEnum(MyEnum.values()) { it != MyEnum.UNKNOWN }` draws until the
predicate accepts an entry. Make sure the source can produce a matching entry.
Only accepted entries reach the provider's uniqueness check.

**Next major release** — Recompile JVM callers. The overloads taking a Java
`Class` are now JVM extensions. In Kotlin, import `io.github.serpro69.kfaker.nextEnum`
to keep using `random.nextEnum(MyEnum::class.java)`. In Java, call
`RandomJvmKt.nextEnum(random, MyEnum.class)` or pass a predicate as the third
argument. Custom `IRandom` implementations now implement the array overload
with a predicate in place of the two class overloads.

## Locale-aware strings

**Next major release** — Pass a language tag such as `"nb-NO"` in place of a Java
`Locale`. Recompile JVM callers and use `locale.toLanguageTag()` for an existing
locale. Both the fixed and ranged overloads accept tags. Calling `randomString()`
without locale options still selects the ASCII overload.

```kotlin
val random = Faker().random
val letters = random.randomString(length = 12, locale = "eo", indexChars = false)
val text = random.randomString(min = 4, max = 8, locale = "fil_PH", punctuationChars = true)
```

Character tables come from ICU4J 77.1 at build time and include languages beyond
the dictionary set. Lookup ignores case, accepts underscores and hyphens, and
tries parent tags. For example, `sr-Latn-ZZ` uses `sr-Latn`. An unknown language
such as `zz-ZZ` throws `IllegalArgumentException` for a positive length.

The bundled tags `en-BORK`, `en-IND`, `en-NEP` and `en-PAK` now use English.
Previously, `en-BORK` and `en-PAK` could use the host's default language.
For the languages Java selected from `en-IND` and `en-NEP`, pass `id` for
Indonesian and `ne` for Nepali. If your JVM application uses ICU4J directly,
declare its dependency explicitly. Core no longer supplies it at runtime.

Each draw selects one Unicode code point. Supplementary characters take two UTF-16
units in a Kotlin string. The pool includes standard characters, then optional
auxiliary, index, punctuation and ASCII digits. Only index characters are enabled
by default. The root tag `und` requires punctuation or digits for positive lengths.
An empty pool throws `NoSuchElementException`. A nonpositive length returns `""`.
The ranged overload draws its inclusive length before checking the pool.

## Timestamps

**Next major release** — All three date methods return a `FakerTimestamp` with a
`kotlin.time.Instant` and a fixed `kotlinx.datetime.UtcOffset`. The offset changes
how you display the value. The instant stays the same.

| Call | Eligible whole seconds | Result offset |
| --- | --- | --- |
| `randomDate(min, max, zoneOffset)` | From `min` through `max`, inclusive | Supplied offset or UTC |
| `randomPastDate(min, at)` | From `min` up to but excluding `at` | UTC |
| `randomFutureDate(max, at)` | After `at` through `max`, inclusive | UTC |

The default minimum is the Unix epoch. An omitted or null maximum is 18,250 days
after `at`, capped at the last representable instant. Omitting `at` reads the
system clock. Supply a seed and an explicit reference for replay.

```kotlin
import io.github.serpro69.kfaker.Faker
import io.github.serpro69.kfaker.fakerConfig
import kotlin.time.Instant
import kotlinx.datetime.UtcOffset

val random = Faker(fakerConfig { randomSeed = 42 }).random
val start = Instant.parse("2024-02-28T00:00:00Z")
val at = Instant.parse("2024-02-29T00:00:00Z")
val end = Instant.parse("2024-03-01T00:00:00Z")
val past = random.randomPastDate(min = start, at = at)
val future = random.randomFutureDate(max = end, at = at)
val timestamp = random.randomDate(start, end, UtcOffset(hours = 2))
val seconds = timestamp.instant.epochSeconds
```

Previously the JVM truncated bounds and excluded the upper second. Now a single
eligible second consumes a draw, and an interval with no eligible second throws
`IllegalArgumentException` before drawing. Clear history for all three methods
with `RandomProvider.Key.RANDOM_DATE`. Earlier `randomDate` shared the subset history.
Move timestamp exclusions registered with `excludeFromFunction<RandomProvider>`
from `"RANDOM_SUBSET"` to `"RANDOM_DATE"`. Leave actual subset exclusions in place.
Global exclusions still match the ISO offset text, such as `2024-03-01T01:30+02:00`.
If applying an offset exceeds the range of Kotlin's `Instant`, the text keeps
the UTC instant followed by the original offset in brackets.

Recompile JVM callers. Convert Java inputs using `kotlin.time.toKotlinInstant` and
`kotlinx.datetime.toKotlinUtcOffset`. Import `io.github.serpro69.kfaker.toJavaOffsetDateTime`
and call `timestamp.toJavaOffsetDateTime()` for the previous Java result type.
Keep the `FakerTimestamp` if the local year at that offset falls outside −999999999
through 999999999. Java conversion throws `java.time.DateTimeException` in that case.
See [Java interop](../../../wiki/java-interop.md#timestamps) for Java calls.
