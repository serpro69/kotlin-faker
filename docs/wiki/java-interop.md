---
icon: fontawesome/brands/java
---

# :fontawesome-brands-java: Java Interop

## Using Faker DSL

Even though **kotlin-faker** was created with Kotlin in mind, it is still possible to use this library from a Java-based project thanks to great
Kotlin-to-Java interop. 

!!! info
    There are similar "faker" libraries written in Java for Java, so you might consider those as well. Check out the [JVM-targeted Faker Libs Comparison](../pages/faker-comparisons.md) for some comparison details with other faker libs if you're interested.

Kotlin faker comes with a DSL-like functions (see also [Faker DSL](./faker-dsl.md)), and while this works great with Kotlin with its type inferences and implicit returns from lambdas, "functional Kotlin-to-Java" interoperability is far from nice.

`FunctionalUtil.fromConsumer` adapts a Java `Consumer` to a Kotlin function that returns `Unit`.

These examples use static imports for `FakerKt.faker` and `FunctionalUtil.fromConsumer`.

=== "java :material-language-java:"
    ```java
    Faker faker = faker(fromConsumer(f -> {
        f.fakerConfig(fromConsumer(config -> {
            config.setRandomSeed(42L);
        }));
    }));
    ```

When passing a Java lambda directly to a Kotlin builder, return `Unit.INSTANCE`.

=== "java :material-language-java:"
    ```java
    Faker faker = faker(f -> {
        f.fakerConfig(config -> {
            config.setRandomSeed(42L);
            return Unit.INSTANCE;
        });
        return Unit.INSTANCE;
    });
    ```

## Calling `Faker` methods

Calling a faker method is pretty straightforward. The only difference between kotlin and java here is that in java you need to call the getter of the fake data provider properties such as `name`, `address`, and so on.

=== "java :material-language-java:"
    ```java
    faker.getName().firstName()
    faker.getAddress().city()
    ```

=== "kotlin :material-language-kotlin:"
    ```kotlin
    faker.name.firstName()
    faker.address.city()
    ```

## Generating class instances

Replace `faker.getRandomClass()` with `FakerExtKt.randomClassProvider(faker)`.
For reusable settings pass a second argument via the static
`io.github.serpro69.kfaker.FunctionalUtil.fromConsumer` helper. This example uses
a `Batch` class whose public constructor accepts a `List<Long>`.

```java
--8<-- "core/src/jvmTest/java/io/github/serpro69/kfaker/FakerConfigTestJava.java:java_class_provider"
```
