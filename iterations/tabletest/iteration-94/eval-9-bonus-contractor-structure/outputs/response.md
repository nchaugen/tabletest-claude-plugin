I wrote the TableTest in `src/test/java/com/example/BonusCalculatorTest.java`. It compiles and runs, and all 6 generated cases fail, as expected before implementation. Each one fails with `UnsupportedOperationException: Bonus calculation logic not implemented yet`, so the failures come from the stub and not from table or conversion errors.

The table has one rule and five rows:

| Scenario | Level | Department | Bonus Percentage? |
|---|---|---|---|
| Senior in sales | SENIOR | SALES | 15 |
| Senior in engineering | SENIOR | ENGINEERING | 12 |
| Junior in sales | JUNIOR | SALES | 8 |
| Junior in engineering | JUNIOR | ENGINEERING | 5 |
| Contractor in any department | CONTRACTOR | {SALES, ENGINEERING} | 0 |

The contractor row uses a value set for department, so it expands into two cases and the table states that department makes no difference for contractors.

- **Build file:** I added `testImplementation 'org.tabletest:tabletest-junit:1.2.3'` to `build.gradle`. I didn't check that version against Maven Central, but Gradle resolved it and the tests ran.
- **Stub:** I left `BonusCalculator` untouched, so it still throws.

I made two assumptions:
- **Percent values:** The expected values are whole-number percentages (15 means 15%), not fractions like 0.15. This is noted in the `@Description`. If you want fractions, change the expectation column.
- **Building the employee:** The method builds `new Employee(level, department)` from two separate columns instead of using a single converter cell. A value set can't vary one field inside a composite cell, and the contractor row needs one on department. This is also noted in the `@Description`.