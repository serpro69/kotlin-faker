---
title: randomClass
faker: core
---

## `Faker().randomClassProvider()`

This JVM-only factory uses reflection to generate class instances. Keep the provider to reuse its configuration.

=== "kotlin :material-language-kotlin:"
    ```kotlin
    import io.github.serpro69.kfaker.Faker
    import io.github.serpro69.kfaker.randomClassProvider

    data class User(val id: Long, val name: String)
    val faker = Faker()
    val classes = faker.randomClassProvider {
        namedParameterGenerator("name") { faker.name.name() }
    }
    val user = classes.randomClassInstance<User>()
    ```

See the [JVM class generation guide](../../../wiki/random-class-instance.md)
for migration, configuration precedence and standalone usage.
