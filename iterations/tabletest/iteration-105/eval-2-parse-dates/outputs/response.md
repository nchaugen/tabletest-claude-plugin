I wrote the tests in `src/test/java/com/example/DateParserTest.java`. They compile and run, and all 5 cases fail, as expected. The stub still throws `UnsupportedOperationException`, and I left it unchanged. I also added `testImplementation 'org.tabletest:tabletest-junit:1.3.0'` to `build.gradle`.

There are two tables:

- **`parsesDate`** has four rows, each checking the returned date:
  - ISO `2024-01-15` gives 2024-01-15.
  - Slash `15/01/2024` gives 2024-01-15.
  - Short year `24-01-15` gives 2024-01-15.
  - A blank input (null) gives null.
- **`rejectsEmptyInput`** has one row: `''` must throw `IllegalArgumentException`. This is a separate table because rejection is its own rule. The exception type is an expected column rather than an `assertThrows` in the method body.

Assumptions, recorded in the `@Description` of the first table:
- Slash dates are day first (`dd/MM/yyyy`).
- A short year means `yy-MM-dd`, read as 20yy.

I didn't add rows for cases you didn't specify, such as whitespace-only input, malformed dates or invalid days. Those are worth adding once you decide what they should do.