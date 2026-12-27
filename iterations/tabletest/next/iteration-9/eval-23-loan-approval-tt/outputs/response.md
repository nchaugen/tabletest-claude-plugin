I wrote the TableTest for `LoanEvaluator.evaluateLoan(...)`, and it compiles and parses. Every row currently fails with `UnsupportedOperationException`, which is what we want before the logic exists.

`LoanEvaluator` is still the original stub.

**Changes**
- `build.gradle` now has `testImplementation 'org.tabletest:tabletest-junit:1.3.0'`.
- New test: `src/test/java/com/example/loan/LoanEvaluatorTest.java`. It has one table with 12 rows. The "just above threshold" and "at threshold" rows use value sets, so they expand to 21 cases.

**What the rows cover**
- **Standard threshold (650):** 651 is approved with stable income and 650 is rejected. Ages 18, 40 and 64 all give the same result.
- **Senior threshold (600):** 601 is approved with stable income and 600 is rejected. Ages 65 and 80 give the same result.
- **Unstable income:** it is rejected even when the score is above the threshold.
- **Unknown income (`null`):** it gives `PENDING_REVIEW` above the threshold and `REJECTED` at or below it.
- **Age boundary:** a 64-year-old with a score of 620 is rejected, and a 65-year-old with the same score is approved.

The threshold is a table column so the boundaries are visible. The evaluator never receives it, so the test method just ignores it.

**Assumptions** (also recorded in the test's `@Description`)
- **Exclusive thresholds:** "above 650" and "threshold of 600" both mean strictly greater, so a senior with exactly 600 is rejected. I left this as an open question in the description.
- **Unstable income:** a score above the threshold with unstable income is `REJECTED`, since the spec doesn't say.
- **Precedence:** a below-threshold score is rejected before the null-income check, so null income only gives `PENDING_REVIEW` when the score is above the threshold.

I ran the build with `gradle test --offline`. There is no `./gradlew` in the project.