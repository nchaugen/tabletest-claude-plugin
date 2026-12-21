I wrote the tests in `src/test/java/com/example/MoneyParserTest.java`. They compile, and all 6 cases fail as expected, because `MoneyParser` is still the unimplemented stub (it throws `UnsupportedOperationException`). I left the stub as it was.

I also added `testImplementation 'org.tabletest:tabletest-junit:1.2.3'` to `build.gradle`.

**The two tables**
- **`parsesAmountIntoMoney`** covers the return-a-value cases.
  - `10.00` gives `Money(10.00)`.
  - `0.01` gives `Money(0.01)`.
  - A blank (null) input gives `null`.
- **`rejectsInvalidAmount`** covers the failures. Empty string, `abc` and `-5.00` each expect `java.lang.IllegalArgumentException`.

I split them into two tables because rejection is a separate outcome from returning a value. Each row's expected result sits in its own column, so the test body has no branching. The expected `Money` is built from the cell text by a small converter, `parseMoney`, in the test class.

**Assumptions**
- The parser's `parse` is an instance method, so the test creates a `MoneyParser`.
- The parsed amount keeps the scale of the input text, so `10.00` equals `Money(new BigDecimal("10.00"))`. I noted this in the table's `@Description`.
- I kept to the cases you listed. I did not add rows for zero (`0.00`), whitespace-only input, or more than two decimal places. Those are open decisions for you.

To run the tests, use `gradle test`. The project has no wrapper (`./gradlew` is missing), and I ran it with the system `gradle`.