I've written the tests and a stub, and all 20 test cases compile and run. They all fail, as they should before any logic exists. The failures come from the stub (`UnsupportedOperationException` and the rejection table's assertions), not from table parsing or type conversion.

**Files**
- `build.gradle`: added `testImplementation 'org.tabletest:tabletest-junit:1.2.3'`.
- `src/main/java/payroll/WeeklyPay.java`: stub `calculate(weekdayHours, sundayHours, holidayHours, hourlyRate)` returning `BigDecimal`. It throws `UnsupportedOperationException`.
- `src/test/java/payroll/WeeklyPayTest.java`: four `@TableTest` tables, one per rule.

**The four tables**
1. **Weekday overtime**: rows for 0, 25, 40, 40.5, 41 and 42 hours. The overtime threshold of 40 is a visible column. Rows at 40 and 40.5 straddle the boundary. Rows at 41 and 42 show overtime is paid per hour, not as a flat charge.
2. **Double time**: Sunday-only, holiday-only, both together, and a half hour. Two rows mix weekday hours with premium hours. One shows 30 weekday plus 20 Sunday hours triggers no overtime. The other shows 45 weekday hours still earn overtime alongside premium hours.
3. **Zero floor**: a correction leaving a positive total, one cancelling it exactly (the boundary), and one going past it. It also covers negative-only hours and a zero rate.
4. **Negative rate rejection**: rate 0 is accepted and -0.01 throws `IllegalArgumentException`. The exception type is an expectation column, with no branching in the test body.

**Assumptions** (also written into the `@Description` of the affected tables)
- **Floor and negative hours:** with a non-negative rate and non-negative hours, pay can never go below zero. To make the floor testable I assumed negative hours are accepted as corrections and the total is raised to 0. If you'd rather reject negative hours, the floor table becomes a rejection table.
- **Sunday and holiday hours:** I assumed they don't count toward the 40-hour overtime threshold.
- **Number types:** hours and rate are `BigDecimal`, and pay is compared with `compareTo` so scale differences don't matter. Hours may be fractional.
- **Minimum Pay column:** it appears in the floor table only so the threshold is visible. The test method accepts it but doesn't pass it to `calculate`.

I ran the table formatter on the test file but haven't implemented any calculation logic.