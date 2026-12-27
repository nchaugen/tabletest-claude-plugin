I added the TableTests in `src/test/java/com/example/MoneyParserTest.java`. They compile and run, and all 6 rows fail, which is what you want before implementing.

I left the `MoneyParser` stub as it was, so it still throws `UnsupportedOperationException`. The only other change is `testImplementation 'org.tabletest:tabletest-junit:1.3.0'` in `build.gradle`.

**Tables**
- **`parsesAmountIntoMoney`** covers `10.00` → `Money(10.00)`, `0.01` → `Money(0.01)`, and a blank input, which is null, → `null`.
- **`rejectsInvalidAmount`** covers `''`, `abc` and `-5.00`. Each row has a `Throws?` column holding `java.lang.IllegalArgumentException`. The test records which exception, if any, the parser throws and compares it with that column. It doesn't branch per row.

I used two tables because the rejections would leave the parsing table meaningful without them. The null case sits in the value table because it returns a value rather than throwing.

**Assumptions**
- **`Money` equality:** `Money` is a record around `BigDecimal`, so its equality is scale-sensitive. `10.00` must parse as scale 2. The table's `@Description` says so.
- **Zero:** the spec doesn't say whether `0.00` is valid, so I left it out and noted it as an open question in the `@Description`.
- **Rejection rows:** I wrote one row per rejection reason you named, with no extra rows such as whitespace or `1.234`. The spec doesn't cover those.

Test run: `./gradlew test --offline`.