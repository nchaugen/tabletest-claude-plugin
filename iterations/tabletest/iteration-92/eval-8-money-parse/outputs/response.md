I wrote the tests in `src/test/java/com/example/MoneyParserTest.java`. They compile, and all 6 cases fail, which is what you want before the parser exists. The valid-input cases fail with `UnsupportedOperationException` from the stub. The rejection cases fail because the stub throws `UnsupportedOperationException` where the test expects `IllegalArgumentException`. I left `MoneyParser` as the stub.

There are two `@TableTest` methods:
- **Parsing:** `10.00` and `0.01` return the matching `Money`, and a null input returns null.
- **Rejection:** an empty string, `abc` and `-5.00` each expect `IllegalArgumentException`. The exception type is a `Throws?` column, and a `thrownBy` helper catches whatever the parser throws, so the test body has no per-row branching.

I split these into two tables because the parsing rows would still make sense without the rejection rows, so they are separate rules.

I added `testImplementation 'org.tabletest:tabletest-junit:1.2.3'` to `build.gradle`.

I made two assumptions, noted in the `@Description` annotations:
- **Scale:** `Money` wraps a `BigDecimal`, so `10.00` is expected as scale 2, not `10`. The parser must keep the scale it was given.
- **Zero:** `0` and `0.00` are not in your requirements, so I left them out rather than guess whether they are valid.