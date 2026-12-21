I wrote the tests and a stub implementation. All 22 test cases currently fail, which is the expected red state. Every failure comes from the stub: `UnsupportedOperationException`, or a rejection test that sees it where it expected `IllegalArgumentException` or no exception.

**What I changed**
- `build.gradle`: added `org.tabletest:tabletest-junit:1.2.3`.
- `src/main/java/payroll/WeeklyPayCalculator.java`: the stub. Its signature is `calculate(weekdayHours, sundayHours, holidayHours, hourlyRate)`, all `BigDecimal`, and it returns `BigDecimal`. It only throws.
- `src/test/java/payroll/WeeklyPayCalculatorTest.java`: five table tests, each covering one rule:
  1. **Weekday overtime:** the 40-hour threshold is a column. Rows cover below, at, and just past it, then three consecutive overtime values to show the pay is per hour. One row uses a fractional rate.
  2. **Double time:** Sunday and holiday each have a column. Rows cover each alone, both together, and each beyond 40 hours (still 2×, not stacked).
  3. **Interaction:** Sunday and holiday hours don't count toward the 40-hour weekday threshold, and they don't change the weekday overtime rate.
  4. **Zero floor:** the net total is below zero, exactly zero, and just above zero.
  5. **Negative rate:** a zero rate is accepted and a negative rate is rejected with `IllegalArgumentException`. The rejection is a `Throws?` column.

**Assumptions** (also written in the `@Description` of the tables they affect)
- **Negative hours:** the zero floor can only trigger if hours can be negative, since negative rates are rejected. I treated negative hours as valid corrections.
- **Zero rate:** it's allowed. Only rates below zero are rejected.
- **Rounding:** pay isn't rounded. Rounding to cents is an open question, and the test values come out as exact cents.
- **Types:** `BigDecimal` is used for hours and money, and compared numerically so `800` equals `800.00`.

I didn't commit anything. When you're ready to implement, `gradle test` is the loop to run.