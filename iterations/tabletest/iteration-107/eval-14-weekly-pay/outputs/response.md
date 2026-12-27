I wrote the tests and stubs. The project compiles, and all 17 test rows fail, because the stubs throw `UnsupportedOperationException`. Nothing is implemented yet.

I added the `org.tabletest:tabletest-junit:1.3.0` test dependency to `build.gradle`. The tests are in `src/test/java/payroll/WeeklyPayTest.java` and use TableTest tables, one per rule. The stubs are `WeeklyPay` (three static methods) and the records `WeekdayHours` and `PaidHours`, under `src/main/java/payroll/`.

| Table | What it checks |
|---|---|
| Splits weekday hours into base-rate and overtime hours | The 40-hour threshold is a column, with rows at 0, 32, 40 and 40.5 hours. |
| Pays each kind of hour at its own multiple of the hourly rate | Base hours pay 1×, overtime 1.5×, Sunday and holiday 2×, shown at a rate of 20. It also has a fractional-rate row and a row with every kind of hour in one week. |
| Counts only weekday hours toward the overtime threshold | Sunday and holiday hours don't push weekday hours into overtime. |
| Floors weekly pay at zero | One row nets positive and one nets negative. |
| Rejects a negative hourly rate | Zero is accepted and -0.01 is rejected, with the exception type in a `Throws?` column. |

I split the work across three functions so each table calls a narrow one. `splitWeekdayHours` and `grossPay` hold the rules, and `calculate` is the entry point that rejects a negative rate and applies the zero floor.

Assumptions, also recorded in the tests' `@Description` text:
- **Sunday and holiday hours:** they never count toward the 40 weekday hours.
- **Zero rate:** a rate of 0 is valid. Only a rate below zero is rejected.
- **Negative hours:** they are accepted as corrections, which is the only way total pay can go below zero.
- **Comparison:** pay and hours are `BigDecimal` and compared by value, so 40 and 40.00 are equal.