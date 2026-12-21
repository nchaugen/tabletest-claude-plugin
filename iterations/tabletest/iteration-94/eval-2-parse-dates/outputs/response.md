I wrote the tests in `src/test/java/com/example/DateParserTest.java`. They compile and run, and all 6 cases fail, which is what you'd expect before the parser exists. The stub throws `UnsupportedOperationException`, and I left it as it was. I only checked that the failures came from the stub's exception, not any individual case's error message.

The tests are two TableTests:

- **`parsesDate`** has five rows:
  - ISO `2024-01-15` parses to 2024-01-15.
  - Slash `15/01/2024` parses to 2024-01-15.
  - Slash `05/01/2024` parses to 2024-01-05. This row is there because 15 can only be a day, so it wouldn't show whether the format is day/month or month/day.
  - Short year `24-01-15` parses to 2024-01-15.
  - A blank (null) input gives a null result.
- **`rejectsEmptyInput`** has one row. Empty string `''` must throw `IllegalArgumentException`, and the exception type is a column in the table. It's a separate table because the rejection is its own concern.

I also added `testImplementation 'org.tabletest:tabletest-junit:1.2.3'` to `build.gradle`, since the project didn't have it.

I assumed three things and recorded them in the `@Description` on `parsesDate`:
- Slash format is day/month/year.
- Short year is `yy-MM-dd`.
- A two-digit year belongs to the 2000s. I didn't add a row for years like `99`, because that choice is still open.