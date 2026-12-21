I wrote `LoanEvaluatorTest` with three TableTest tables. It compiles and all 18 generated cases fail, as expected for a stub that throws `UnsupportedOperationException`. I left `LoanEvaluator` as it was.

I also added `testImplementation 'org.tabletest:tabletest-junit:1.2.3'` to `build.gradle`, since the project didn't have it.

The tests are in `src/test/java/com/example/loan/LoanEvaluatorTest.java`:

1. **Threshold by age group** has six rows. Adults are rejected at 650 and approved at 651. Seniors (65+) are rejected at 600 and approved at 601. A score of 620 is rejected at age 64 and approved at age 65. The threshold is a column even though the evaluator doesn't take it.
2. **Income, once the score is above the threshold** uses a score of 700 and both age groups in each row. Stable income gives `APPROVED`, no stable income gives `REJECTED`, and unknown income (`null`) gives `PENDING_REVIEW`.
3. **Below-threshold rejection** puts scores at each group's threshold with stable income, no stable income and unknown income. All six rows expect `REJECTED`.

Assumptions, also recorded in each table's `@Description`:
- **Strict thresholds:** "above 650" and "600" are both read as strictly above, so a score equal to the threshold is rejected.
- **Seniors need stable income:** the lower threshold applies only to the score, so a senior with no stable income is rejected.
- **Rejection beats review:** a below-threshold score with unknown income is `REJECTED`, not `PENDING_REVIEW`.

If you meant "at least" for the thresholds, the boundary rows (650, 651, 600, 601) are the ones to change.