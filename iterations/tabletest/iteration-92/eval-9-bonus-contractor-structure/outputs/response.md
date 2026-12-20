I wrote the tests in `src/test/java/com/example/BonusCalculatorTest.java`. They compile, and all 6 cases fail with `UnsupportedOperationException` because `BonusCalculator` is still the stub.

There is one `@TableTest`, `awardsBonusPercentageByLevelAndDepartment`, with an `Employee` column and a `Bonus Percentage?` column:

| Scenario | Employee | Bonus Percentage? |
|---|---|---|
| Senior in sales | SENIOR, SALES | 15.0 |
| Senior in engineering | SENIOR, ENGINEERING | 12.0 |
| Junior in sales | JUNIOR, SALES | 8.0 |
| Junior in engineering | JUNIOR, ENGINEERING | 5.0 |
| Contractor in any department | CONTRACTOR in SALES and in ENGINEERING | 0.0 |

- **Contractor row:** it expands into one case per department, which is why 5 rows give 6 test cases. That shows contractors get 0% whatever the department.
- **Converter:** a `@TypeConverter` method in the test class builds the `Employee` from the cell, so the test method just calls the calculator and compares.
- **`build.gradle`:** I added `testImplementation 'org.tabletest:tabletest-junit:1.2.3'`.
- **Calculator:** I left `BonusCalculator` untouched.

**Assumption:** percentages are whole numbers, so 15% is `15.0` rather than `0.15`. The spec doesn't say which. I noted this in the table's `@Description`. If you want fractions, change the expected column values.

I didn't run the formatter on the table because my first command failed before it. I aligned the columns by hand, and the table parses and runs.