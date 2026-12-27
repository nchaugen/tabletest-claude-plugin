I wrote the tests with a stub implementation behind them. All 17 test cases fail, because the stub throws `UnsupportedOperationException("Not implemented")`. No row fails on a table-parse or type-conversion error.

## What I added
- **`build.gradle`**: added `org.tabletest:tabletest-junit:1.3.0`.
- **`src/main/java/payroll/PayCalculator.java`**: the stub. It has `splitWeekdayHours(BigDecimal)` and `weeklyPay(weekday, sunday, holiday, rate)`, and both throw.
- **`src/main/java/payroll/WeekdayHoursSplit.java`**: a record holding regular and overtime hours.
- **`src/test/java/payroll/PayCalculatorTest.java`**: four `@TableTest` tables, one per rule.

## The four tables
1. **Overtime split** takes weekday hours and the 40-hour threshold and returns regular and overtime hours. It has rows at 40 and just past it (40.25).
2. **Pay per hour kind** covers 1× weekday, 1.5× overtime, 2× Sunday and 2× holiday. The last row combines all kinds at a rate of 15.50.
3. **Zero floor** has rows just below, exactly at, and just above zero net pay.
4. **Negative rate** has a `Throws?` column. A rate of 0 is accepted, and −0.01 must throw `IllegalArgumentException`.

## Assumptions
- Sunday and holiday hours do not count toward the 40-hour overtime threshold. Only weekday hours do.
- A negative hours value is a correction to an earlier week. Corrections net against the other hours, and only the total is floored at zero. This is the only way pay can go below zero when the rate can't be negative.
- Hours and money are `BigDecimal`. Tests compare with `compareTo`, so scale differences don't matter.
- `splitWeekdayHours` is public so the overtime rule has its own table. Say so if you'd rather keep it internal and test only `weeklyPay`.

I didn't commit anything, and this directory isn't a git repository.