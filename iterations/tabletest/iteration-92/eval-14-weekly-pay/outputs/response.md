I wrote the tests and a stub implementation. All 24 test cases compile and run, and they all fail with `UnsupportedOperationException` from the stub. I checked the results for conversion errors and found none. I haven't written any calculation logic.

I added `org.tabletest:tabletest-junit:1.2.3` to `build.gradle`. The tests use the TableTest skill's table-driven style.

**Files**
- `src/main/java/payroll/WeeklyPay.java` is the stub. It has `weekdayPay(hours, rate)` and `calculate(weekday, sunday, holiday, rate)`, both throwing `UnsupportedOperationException`. Money and hours are `BigDecimal`.
- `src/test/java/payroll/WeeklyPayTest.java` has five tables, one per rule:

| Table | Rows | What it covers |
|---|---|---|
| Weekday overtime | 7 | Hours at 0, 8 and exactly 40, then 40.5, 41 and 42. The 40-hour threshold is a column. A fractional-rate row checks the 1.5× rate. |
| Sunday and holiday double time | 7 | Each kind on its own, each with hours past 40 (they stay at 2×, with no overtime on top), and a row with both together. |
| Overtime count | 3 | Sunday or holiday hours don't count toward the 40-hour threshold, and weekday overtime still applies alongside premium hours. |
| Zero floor | 5 | A negative total pays 0, a deduction that exactly cancels pay gives 0, and a partial offset pays 120. The floor applies to the total, not to each kind of hours. |
| Negative rate | 2 | A rate of 0 is accepted, and -0.01 throws `IllegalArgumentException`. |

**Assumptions** (also recorded in the tests' `@Description` text)
- Negative hours are accepted as corrections or deductions. The spec only rejects negative rates, and negative hours are the only way pay can go below zero.
- A zero rate is valid. Only a rate below zero is rejected.
- Hours are not capped, so Sunday and holiday hours past 40 stay at 2× and never stack with overtime.
- Sunday and holiday hours don't count toward the 40-hour overtime threshold. The spec doesn't say either way, so this is my reading, and the "Overtime count" table pins it down.
- Amounts are compared by numeric value, so 815 equals 815.00.

The next step is the implementation, and the weekday overtime table is the natural place to start.