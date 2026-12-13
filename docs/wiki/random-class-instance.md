---
icon: material/ice-cream
---

# :material-ice-cream: Random class instance

Random class generation uses JVM reflection. In JVM code, import
`io.github.serpro69.kfaker.randomClassProvider` and create a provider with
`val classes = faker.randomClassProvider { … }`. Keep that provider to reuse its settings.
Each factory call creates independent settings and shares the Faker's advancing random stream.

**Migrating to the next major version** — Move the contents of
`fakerConfig { randomClassInstance { … } }` into the factory block. Replace
`faker.randomClass` with the returned provider and recompile. The shared
`FakerConfig` builder continues to configure the locale, randomness and uniqueness.

There are some rules to keep in mind:

- A class must have a public or internal constructor
- By default, a constructor with the least number of arguments is used (This can be configured - read on.)
- `kotlin.Array` type in the constructor is not supported at the moment
- Inner classes (either direct generation or as class parameter type) are not supported at the moment

Use a provider to construct a class and its nested arguments.

=== "kotlin :material-language-kotlin:"
    ```kotlin
    --8<-- "Extras.kt:extras_random_instance_one"
    ```

### Random Class Instance Configuration

Random Class Instance configuration can be applied on several levels. Consider the following classes:


=== "kotlin :material-language-kotlin:"
    ```kotlin
    --8<-- "Extras.kt:extras_random_instance_ten"
    ```

#### Factory defaults

The factory captures the initial settings once. They apply to the returned provider and to providers created with [new()](#new-instance).

=== "kotlin :material-language-kotlin:"
    ```kotlin
    --8<-- "Extras.kt:extras_random_instance_eleven"
    ```

#### Changes to a provider

`classes.configure { … }` changes the retained provider. Rules you leave untouched keep their previous values.

=== "kotlin :material-language-kotlin:"
    ```kotlin
    --8<-- "Extras.kt:extras_random_instance_twelve"
    ```

#### Configuration via `randomClassInstance` function

A block passed directly to `randomClassInstance` starts with library defaults and applies to that call only.

=== "kotlin :material-language-kotlin:"
    ```kotlin
    --8<-- "Extras.kt:extras_random_instance_thirteen"
    ```

### Pre-Configuring type generation

#### Predefined types for constructor parameters

Some, or all, of the constructor params can be instantiated with values following some pre-configured logic using `typeGenerator` or `namedParameterGenerator` functions. Consider the following example:

=== "kotlin :material-language-kotlin:"
    ```kotlin
    --8<-- "Extras.kt:extras_random_instance_two"
    ```

So for each instance of `Baz` the following will be true:

=== "kotlin :material-language-kotlin:"
    ```kotlin
    baz.id == 0
    baz.user == "user_X3a8s813dcb"
    baz.uuid == UUID.fromString("00000000-0000-0000-0000-000000000000")
    baz.relatedUuid == UUID.fromString("11111111-1111-1111-1111-111111111111")
    ```

This example itself does not make that much sense, since we're using "static" values, but we could also do something like:

=== "kotlin :material-language-kotlin:"
    ```kotlin
    val baz: Baz = faker.randomClassProvider().randomClassInstance {
        typeGenerator<UUID> { UUID.randomUUID() }
    }
    ```

...or even so:

=== "kotlin :material-language-kotlin:"
    ```kotlin
    class Person(val id: Int, val name: String)

    val person: Person = faker.randomClassProvider().randomClassInstance {
        typeGenerator<String> { faker.name.name() }
    }
    ```

#### Java date parameters

Use `typeGenerator` to provide Java dates to a constructor from the same Faker
stream. Explicit references make the example reproducible.

```kotlin
import io.github.serpro69.kfaker.*
import java.time.OffsetDateTime
import kotlin.time.Instant
import kotlinx.datetime.LocalDate
import kotlinx.datetime.toJavaLocalDate
import kotlinx.datetime.toKotlinUtcOffset

--8<-- "core/src/jvmTest/kotlin/io/github/serpro69/kfaker/FakerConfigTest.kt:java_date_parameters"
```

#### Pre-defined instance for classes with no public or internal constructors

By default, `randomClassInstance` can't generate classes with no public constructors, but this can be worked around by using `typeGenerator`:

=== "kotlin :material-language-kotlin:"
    ```kotlin
    faker.randomClassProvider().randomClassInstance<Instant> {
        typeGenerator<Instant> { Instant.now() }
    }
    ```

You could also use the same approach to create interfaces, for example:

=== "kotlin :material-language-kotlin:"
    ```kotlin
    interface TestInterface {
      val id: Int
      val name: String
    }

    val testInterface = faker.randomClassProvider().randomClassInstance<TestInterface> {
      typeGenerator<TestInterface> {
        object : TestInterface {
          override val id: Int = 42
          override val name: String = "Deep Thought"
        }
      }
    }

    testInterface.id shouldBe 42
    testInterface.name shouldBe "Deep Thought"
    ```

A random class instance will be generated using the following precedence rules:

- object instance
- "default instance" of a class
  - uses a public/internal constructor with the least number of arguments, unless otherwise configured (see [Random Class Instance Configuration](#random-class-instance-configuration))
- "predefined instance" of a class if no public or internal constructors are found
- failing all of the above, `NoSuchElementException` will be thrown

#### Predefined collection element types

It may be desirable to define how elements of a `Collection` (currently supports `List`s and `Set`s) constructor parameter type are generated, for this `collectionElementTypeGenerator` function can be used:

=== "kotlin :material-language-kotlin:"
    ```kotlin
    --8<-- "Extras.kt:extras_random_instance_sixteen"
    ```

So for each instance of `Baz` the following will be true:

=== "kotlin :material-language-kotlin:"
    ```kotlin
    baz.list.all { it == "list" }
    baz.set.all {it == "string" }
    ```

This example kind of makes little sense, since we're using "static" values, so it's just for example purposes.

!!! info
    Note how we can use `it.type.classifier` to figure out the parameter classifier and further customize generation for different collection types.
    <br>
    Explore other properties of `it`, which exposes more details about the [parameter](https://serpro69.github.io/kotlin-faker/kotlindoc/core-api/io/github/serpro69/kfaker/provider/misc/parameterinfo/) that is being customized.

There are also two similar methods for map entries: `mapEntryKeyTypeGenerator` and `mapEntryValueTypeGenerator`, which can be used to configure how keys and values are generated in `Map` constructor parameter types:

=== "kotlin :material-language-kotlin:"
    ```kotlin
    --8<-- "Extras.kt:extras_random_instance_seventeen"
    ```

Nullable collection element types are also supported (but note that `null`s as values are never returned):

=== "kotlin :material-language-kotlin:"
    ```kotlin
    --8<-- "Extras.kt:extras_random_instance_eighteen"
    ```

### Deterministic constructor selection

By default, the constructor with the least number of args is used when creating a random instance of the class. This might not always be desirable and can be configured. Consider the following example:

=== "kotlin :material-language-kotlin:"
    ```kotlin
    --8<-- "Extras.kt:extras_random_instance_three"
    ```

If there is a need to use the constructor with 3 arguments when creating an instance of `FooBarBaz`, we can do it like so:

=== "kotlin :material-language-kotlin:"
    ```kotlin
    --8<-- "Extras.kt:extras_random_instance_four"
    ```

In the above example, `FooBarBaz` will be instantiated with the first discovered constructor that has `parameters.size == 3`; if there are multiple constructors that satisfy this condition - a random one will be used. Failing that (for example, if there is no such constructor), a constructor with the maximum number of arguments will be used to create an instance of the class.

Alternatively to `constructorParamSize`, a `constructorFilterStrategy` config property can be used as well:

=== "kotlin :material-language-kotlin:"
    ```kotlin
    --8<-- "Extras.kt:extras_random_instance_five"
    ```

The above has the following rules:

- `constructorParamSize` config property takes precedence over `constructorFilterStrategy`
- both can be specified at the same time, though in most cases it probably makes more sense to use `fallbackStrategy` with `constructorParamSize` as it just makes things a bit more readable
- configuration properties that are set in `randomClassInstance` block will be applied to all "children" classes. For example classes `Foo`, `Bar`, and `Baz` will use the same random instance configuration settings when instances of those classes are created in `FooBarBaz` class.

### Default values selection

By default, all parameters of a [selected constructor](#deterministic-constructor-selection) would be generated with randomized values:

=== "kotlin :material-language-kotlin:"

    ```kotlin
    --8<-- "Extras.kt:extras_random_instance_nineteen"
    --8<-- "Extras.kt:extras_random_instance_twenty"
    ```

This behavior can be changed with `defaultValuesStrategy` configuration option.

One can choose between generating values only for non-optional constructor parameters:

=== "kotlin :material-language-kotlin:"
    ```kotlin
    --8<-- "Extras.kt:extras_random_instance_twenty_one"
    ```

...or randomly selecting between a default value and a randomly-generated one:

=== "kotlin :material-language-kotlin:"
    ```kotlin
    val faker = Faker()
    --8<-- "Extras.kt:extras_random_instance_twenty_two"
    ```

### Configuring the size of generated Collections

Support for `kotlin.collections.Collection` parameter types - `List`, `Set` and `Map` has been added in version `1.9.0` and with that - a new configuration parameter to configure the size of the generated collection.

By default, all collections will be generated with only 1 element:

=== "kotlin :material-language-kotlin:"
    ```kotlin
    --8<-- "Extras.kt:extras_random_instance_six"
    ```

This can be configured using `collectionsSize` parameter:

=== "kotlin :material-language-kotlin:"
    ```kotlin
    --8<-- "Extras.kt:extras_random_instance_seven"
    ```

!!! info
    Note that the `collectionsSize` configuration parameter affects all 3 types of Collections.

!!! warning
    It is also worth noting that `typeGenerator<Foo> { ... }` configuration, which was covered above, will not affect `Foo` typed elements in a generated collection.

Consider the following example. If `typeGenerator<String> { "a string" }` would affect `String` typed elements of `Set`, the resulting generated set would be of size `1`:

=== "kotlin :material-language-kotlin:"
    ```kotlin
    --8<-- "Extras.kt:extras_random_instance_eight"
    ```

At the same time, `typeGenerator` configurator itself can be used with collections as well:

=== "kotlin :material-language-kotlin:"
    ```kotlin
    --8<-- "Extras.kt:extras_random_instance_nine"
    ```

### Making a new instance of Random Class Provider

`RandomClassProvider` has two functions: `new` and `copy`, that allow you to create another instance of the class, for example, a one that has a different type generation configuration.

#### New Instance

Use `new()` to return to the initial factory settings on the same stream.

=== "kotlin :material-language-kotlin:"
    ```kotlin
    --8<-- "Extras.kt:extras_random_instance_fourteen"
    ```

!!! info
    `new()` (❸) restores the factory block (❶) and leaves later changes (❷) on the original provider.
    Use `reset()` to restore library defaults on the current provider, including collection and map generators.

#### Instance Copy

Use `copy()` to keep the current configuration.

=== "kotlin :material-language-kotlin:"
    ```kotlin
    --8<-- "Extras.kt:extras_random_instance_fifteen"
    ```

!!! info
    The copy (❸) includes both the initial settings (❶) and later changes (❷).
    Reconfiguring the copy (❹) leaves the original provider's settings untouched.
    Both providers advance the same random stream.

### Dealing with Generic Types

Generic parameter types are not fully supported at this moment due to type-erasure on the JVM (See also https://github.com/serpro69/kotlin-faker/issues/191)

### Top-level functions

Sometimes you just want to generate random POJO instances and don't need the whole range of kotlin-faker functionality?
For these cases you can import `randomClassInstance` top-level function and use it directly w/o the need to instantiate an instance of `Faker`

=== "kotlin :material-language-kotlin:"
    ```kotlin
    import io.github.serpro69.kfaker.randomClassInstance

    val randomClass = randomClassInstance<MyClass>()
    ```

Pass a block to customize a single call. Use `randomClassProvider(cfg) { … }` to combine a standalone configuration and reusable generators.

Reusing a configuration across top-level calls continues the sequence from `cfg.random`.
With `randomSeed`, each `Faker(cfg)` has a separate stream. With only an injected `Random`,
all of these calls advance the supplied object.

=== "kotlin :material-language-kotlin:"
    ```kotlin
    import io.github.serpro69.kfaker.fakerConfig
    import io.github.serpro69.kfaker.randomClassInstance
    import io.github.serpro69.kfaker.randomClassProvider
    import java.time.Instant

    val randomClass = randomClassInstance<MyClass>() {
      typeGenerator<Instant> { Instant.now() }
    }

    val cfg = fakerConfig { randomSeed = 42 }
    val classes = randomClassProvider(cfg) {
        typeGenerator<Instant> { Instant.MIN }
    }
    val another = classes.randomClassInstance<MyClass>()
    ```

