I've written the tests and a stub, and all 20 test cases fail because the stub throws `UnsupportedOperationException`. I haven't implemented the calculation.

**Files**
- `build.gradle`: I added `org.tabletest:tabletest-junit:1.3.0` as a test dependency.
- `src/main/java/payroll/WeeklyPayCalculator.java` is the stub. Its signature is `calculate(weekdayHours, sundayHours, holidayHours, hourlyRate)`, with every argument and the return value a `BigDecimal`.
- `src/test/java/payroll/WeeklyPayCalculatorTest.java` has five tables, each covering one rule.

**The five tables**
1. **Weekday overtime:** 40 hours pays at the base rate, 40.5 hours and 41 hours at time-and-a-half beyond 40, and one row uses a fractional rate. The 40-hour threshold is a column, so the boundary is visible.
2. **Sunday and holiday double time:** Sunday only, holiday only, both together, and 45 hours of each. The 45-hour rows show double time never becomes triple.
3. **Premium hours and the overtime threshold:** two rows showing Sunday and holiday hours don't count toward the weekday 40.
4. **Zero floor:** rows where a correction outweighs earnings, exactly cancels them, or falls just short of cancelling them.
5. **Negative rate:** a rate of -0.01 must throw `IllegalArgumentException`, and a rate of 0 is accepted.

**Assumptions** (also written into the table descriptions)
- **Premium hours and overtime:** Sunday and holiday hours never count toward the 40-hour weekday threshold. The spec doesn't say either way.
- **Negative hours:** the only way pay can go below zero is negative hours, so I assumed corrections for hours overpaid in an earlier week. The floor applies to the weekly total, not to each kind of hours.
- **Zero rate:** a rate of 0 is allowed. Only negative rates are rejected.
- **Money comparison:** pay amounts are compared with `compareTo`, so `800` and `800.00` count as equal. Rounding is not specified yet.

The tables are formatted with the skill's script. When you implement, `gradle test` is the check.