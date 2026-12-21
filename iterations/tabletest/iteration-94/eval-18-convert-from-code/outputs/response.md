I wrote three TableTests for `evaluateApplication` in `src/test/java/com/example/InsuranceEvaluatorTest.java`. All 23 generated cases pass (`gradle test`). I also added `org.tabletest:tabletest-junit:1.2.3` to `build.gradle`.

- **Auto-approval:** a renewal with no claims is auto-approved at premium 0, at any age. A renewal with a claim, and a new applicant with no claims, are priced normally.
- **Rejection:** a risk score over 75 is rejected. Ages 9 and 10 with 5 claims straddle the limit. Rows at ages 10, 30 and 70 for both applicant types show that age and type don't change the rejection.
- **Premium:** the senior age of 65 is a column, with rows at 64 and 65. The rows also pin the decade-based age scoring (59 vs 60), 0/1/2 claims, and the senior rate.

I assumed:
- **Applicant type:** `"NEW"` stands for any type other than `"RENEWAL"`, since the code treats them all the same.
- **Risk score:** it isn't observable, so each table checks the decision and premium together. The `@Description` annotations say so.
- **Limit of 75:** it is a constant inside the evaluator. The only way to land exactly on it is a 9-year-old with 5 claims, which isn't a realistic applicant. The `@Description` flags this.
- **Unused fields:** the `hasActivePolicy` field and the database check have no effect on the result, so I didn't test them.