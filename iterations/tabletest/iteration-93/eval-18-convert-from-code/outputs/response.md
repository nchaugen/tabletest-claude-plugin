I wrote the tests in `src/test/java/com/example/InsuranceEvaluatorTest.java`, and `gradle test --offline` passes. The first run executed the tests and the second was up to date, so I haven't seen the per-row counts.

I also added `org.tabletest:tabletest-junit:1.2.3` to `build.gradle`, because it wasn't there.

There are three tables:

1. **Auto-approval of renewals.** A renewal with no claims is `AUTO_APPROVED` at a premium of 0, for ages 25 and 70. A new applicant with no claims, and a renewal with a claim, are both `APPROVED`.
2. **Rejection threshold.** The maximum risk score of 75 is a column. Age 9 with 5 claims lands exactly on 75 and is `APPROVED` at 250. Age 10 with 5 claims lands on 76 and is `REJECTED` at 0. Both rows run for `NEW` and `RENEWAL`.
3. **Premium.** The senior age of 65 is a column. Standard rows cover 0, 1 and 2 claims, plus age 64. Senior rows cover 0, 1 and 2 claims at age 65.

Assumptions:
- Any applicant type other than `RENEWAL` is treated as a new applicant, and I used `NEW`.
- The risk score is internal and can't be observed. The tables check decision and premium through age and claim count together, and the descriptions say so.
- The 75 and 65 thresholds are hard-coded in the evaluator. Their columns are bound to unused parameters, so the rows show where the boundaries sit.
- A renewal with no claims can't reach a risk score above 75 unless the age is about 760 or more. So the order of the auto-approval and rejection checks isn't tested.

The `hasActivePolicy` field is never read, so it has no tests.