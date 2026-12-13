---
icon: material/screwdriver
---

# :material-screwdriver: Configuring Faker

## Default Configuration

`Faker` can be configured through the `FakerConfig` class, either by passing an instance of `FakerConfig` directly, or through the `faker` builder DSL.

If no `FakerConfig` instance is passed to `Faker` constructor and configuration is not set through the `faker` builder DSL, then default configuration will be used with the following values:

- `locale == "en"`
- `random` uses `kotlin.random.Random.Default`.
- `uniqueGeneratorRetryLimit` is set to `100`

## Deterministic Random

To share an advancing stream, pass the same `kotlin.random.Random` object to multiple Fakers.
Every draw advances that object, so interleaving calls changes which values each Faker receives.
The example below creates two separate sources with the same initial state to replay a sequence.

=== "kotlin :material-language-kotlin:"
    ```kotlin
    --8<-- "FakerConfiguration.kt:faker_config_one"
    ```
    
=== "java :material-language-java:"
    ```java
    --8<-- "FakerConfigurationJ.java:faker_config_one_java"
    ```

For independent replay, set `randomSeed`. Starting with the next major release, reusing one
seeded configuration starts each Faker at the beginning of its own SplitMix64 stream.
This changes the sequences produced by earlier releases. Families such as `Faker` and
`BooksFaker` start with identical random bits, so their choices can correlate. For example,
`name.name()` and `book.author()` both use the name dictionary. Use distinct seeds when
you want different streams. Use `faker.random` for successive draws on an existing Faker.

Direct `config.random` reads and standalone JVM calls to `randomClassInstance(config)`
share one advancing stream. With a scalar seed, these calls leave each Faker's stream
untouched. With an injected source alone, they advance the same source as the Fakers.

Replay requires the same library versions, configuration, input values and sequential call order.
Use the same iteration order for collections and the same explicit reference times for dates.
Custom random sources, callbacks and exclusion patterns must behave equivalently on each target.
Concurrent calls and replay across releases are outside this guarantee.

=== "kotlin :material-language-kotlin:"
    ```kotlin
    --8<-- "FakerConfiguration.kt:faker_config_two"
    ```

=== "java :material-language-java:"
    ```java
    --8<-- "FakerConfigurationJ.java:faker_config_two_java"
    ```

---

!!! info
    `randomSeed` config property has precedence over `random` property, and the latter will be ignored if `randomSeed` is specified.

    === "kotlin :material-language-kotlin:"
        ```kotlin
        --8<-- "FakerConfiguration.kt:faker_config_three"
        ```

    === "java :material-language-java:"
        ```java
        --8<-- "FakerConfigurationJ.java:faker_config_three_java"
        ```

## Locale

By default `Faker` uses `en_US`-localized dict files to generate data:


=== "kotlin :material-language-kotlin:"
    ```kotlin
    --8<-- "FakerConfiguration.kt:faker_config_four"
    ```

When needed, `Faker` can be configured to use a custom localized dictionary file instead:


=== "kotlin :material-language-kotlin:"
    ```kotlin
    --8<-- "FakerConfiguration.kt:faker_config_five"
    ```

=== "java :material-language-java:"
    ```java
    --8<-- "FakerConfigurationJ.java:faker_config_five_java"
    ```

!!! info
    The `locale` configuration property should be set following the `.yml` dict file name, that is a `-` should be used as a delimiter between "language" and "country" values instead of `_`, i.e. `nb-NO` instead of `nb_NO`.

---

Using a non-default locale will replace the values in _some_ of the providers with the values from localized dictionary.

=== "kotlin :material-language-kotlin:"
    ```kotlin
    val config = fakerConfig { locale = "es" }
    val faker = Faker(config)
    faker.address.city() // => Barcelona
    ```

!!! info
    Note that if the localized dictionary file does not contain a category (or a parameter in a category) that is present in the default locale, then non-localized (`en`) value will be generated instead.

    === "kotlin :material-language-kotlin:"
        ```kotlin
        val faker = Faker() // uses default 'en' locale
        faker.gameOfThrones.cities() // => Braavos

        val config = fakerConfig {
            locale = "nb-NO"
        }
        val localizedFaker = Faker(config)
        // 'game_of_thrones' category is not localized for `nb-NO` locale
        // and non-localized value is returned instead
        localizedFaker.gameOfThrones.cities() // => Braavos
        ```

---

!!! info
    A list of all locales, and their corresponding dictionary files, can be found on the [Available Locales](./available-locales.md) page.

## JVM class generation

Move class-generation rules from the old `FakerConfig.Builder.randomClassInstance`
block into the JVM factory. Import `io.github.serpro69.kfaker.randomClassProvider`
and keep the returned provider to reuse its settings.

=== "kotlin :material-language-kotlin:"
    ```kotlin
    --8<-- "FakerConfiguration.kt:faker_config_six"
    ```

See [Random class instance configuration](./random-class-instance.md#random-class-instance-configuration)
for factory defaults, provider changes and per-call overrides.
