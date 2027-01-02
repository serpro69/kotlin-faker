---
title: person
faker: core
---

## `Faker().person`

**Next major release** — `birthDate` takes and returns `kotlinx.datetime.LocalDate`.
Pass a reference date for repeatable results. The default is today in UTC.
Each eligible day has the same probability. A person born on February 29 reaches
their next age on March 1 in a non-leap year. Generation now uses one day draw,
so sequences after this call can change.

The age must be nonnegative. The reference date and the dates reached by subtracting
`age` and `age + 1` years must all be within years −999999 through 999999.

=== "kotlin :material-language-kotlin:"
    ```kotlin
    import io.github.serpro69.kfaker.Faker
    import kotlinx.datetime.LocalDate

    Faker().person.birthDate(age = 30, at = LocalDate(2020, 1, 1)) // 1989-01-02 through 1990-01-01
    ```

On the JVM, convert a Java input with `kotlinx.datetime.toKotlinLocalDate` and
convert the result back with `kotlinx.datetime.toJavaLocalDate`. Recompile existing callers.
