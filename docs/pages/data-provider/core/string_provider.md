---
title: string
faker: core
---

## `Faker().string`

Provides functionality for generating strings from templates.

=== "kotlin :material-language-kotlin:"
    ```kotlin
    Faker().string.numerify("foo###bar") // foo123bar

    Faker().string.letterify("foo???bar", true) // fooXYZbar

    Faker().string.bothify("foo?##bar", false) // foox42bar

    Faker().string.regexify("""\d{2}\w""") // 42a
    ```

## Generating from a pattern

`regexify` accepts a pattern string or a Kotlin `Regex` with no options.
On the JVM, this also excludes flags on a converted Java `Pattern`. For example,
`faker.string.regexify("""(AB|CD)-[0-9]{3}""")` can generate `CD-718`.
Unsupported syntax and nonempty options raise `IllegalArgumentException` before
generation consumes any randomness. Pattern errors include a UTF-16 offset and a reason.

- Use literals, escaped metacharacters, character classes, ascending ranges,
  groups, `(?:...)`, alternatives, and optional outer `^` and `$` anchors.
- `\d`, `\w` and `\s` use ASCII digits, word characters and whitespace.
  Dot, negated classes and `\D`, `\W`, `\S` draw from printable ASCII.
- Use `?`, `{n}` or `{n,m}` for bounded repetition. Both `*` and `+` stop at 16.
  Open bounds such as `{3,}`, lazy or possessive suffixes, lookarounds,
  backreferences and inline flags are unsupported.
- Patterns allow 16,384 UTF-16 units and 64 nested groups. Character classes
  allow 256 distinct BMP characters. Repetition counts and output length are
  capped at 4,096, with a maximum of 65,536 generation steps.

When migrating, remove options only if the pattern still means what you intend.
For example, escape the dot in `Regex("a.b", RegexOption.LITERAL)` by passing
`"""a\.b"""` to `regexify`. Uniqueness exclusions still use Kotlin regex matching.
