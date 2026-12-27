I wrote the TableTest for `BonusCalculator.calculateBonusPercentage(...)`. It compiles and runs, and all 6 generated cases fail with `UnsupportedOperationException`. That is the expected red state, because the bonus logic isn't implemented.

**What changed**
- **`build.gradle`:** I added `org.tabletest:tabletest-junit:1.3.0` as a test dependency.
- **`src/test/java/com/example/BonusCalculatorTest.java`:** This is a new file with one table. It has a `@TypeConverter` that turns a cell like `[level: SENIOR, department: SALES]` into an `Employee`.
- **`BonusCalculator`:** I left the stub untouched, so it still throws.

**The table**

| Scenario | Employee | Bonus Percentage? |
|---|---|---|
| Senior in sales | SENIOR, SALES | 15.0 |
| Senior in engineering | SENIOR, ENGINEERING | 12.0 |
| Junior in sales | JUNIOR, SALES | 8.0 |
| Junior in engineering | JUNIOR, ENGINEERING | 5.0 |
| Contractor in any department | CONTRACTOR, `{SALES, ENGINEERING}` | 0.0 |

The contractor row is a value set, so it expands into one case for each department. That is why 5 rows give 6 cases. It states that department makes no difference for contractors.

**Assumptions** (also written in the test's `@Description`)
- The method returns percentage points, so 15% is `15.0`, not `0.15`. If you want fractions, change the expected column.
- The assertion allows a tolerance of 0.0001 on the `double` result.