I wrote the tests in `src/test/java/com/example/DateParserTest.java`. They compile and all 6 cases fail, as expected before implementation. Five fail with `UnsupportedOperationException` from the stub. The empty-string case fails on the exception-type assertion, because the stub throws the wrong exception. I left `DateParser` as the stub, and the parsing logic is not implemented.

I added `testImplementation 'org.tabletest:tabletest-junit:1.2.3'` to `build.gradle`. I took that version from the TableTest skill file and did not check that it resolves from Maven Central. The build ran with `--offline`, so it presumably resolved from the local cache.

**The two tables**
- **`parsesDateInSupportedFormat`** has five rows:
  - ISO: `2024-01-15` → 2024-01-15.
  - Slash: `15/01/2024` → 2024-01-15.
  - Slash, day first: `05/01/2024` → 2024-01-05.
  - Short year: `24-01-15` → 2024-01-15.
  - Null input: a blank cell gives `null`, so the table expects `null`.
- **`rejectsEmptyInput`** has one row: `''` throws `java.lang.IllegalArgumentException`. I put it in its own table because rejection is a separate concern from successful parsing.

**Assumptions** (also written in the `@Description` of the first table)
- Slash dates are day first (`dd/MM/yyyy`). The extra `05/01/2024` row pins that, because `15/01/2024` alone can't distinguish day-first from month-first.
- Short-year dates are year first (`yy-MM-dd`) and read as 20yy. `24-01-15` could also mean 24 January 2015, so the test fixes the year-first reading.
- The spec doesn't say how two-digit years map to a century (for example `99-12-31`), so I didn't add a row for it. It's noted as an open question in the description.

I didn't run the table formatter script.