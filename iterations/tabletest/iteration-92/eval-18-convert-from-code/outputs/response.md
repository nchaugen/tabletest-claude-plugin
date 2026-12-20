I added three `@TableTest` tables for `evaluateApplication` in `src/test/java/com/example/InsuranceEvaluatorTest.java`. `gradle test` passes: 25 cases generated, none failing or skipped. I also added `org.tabletest:tabletest-junit:1.2.3` to `build.gradle`.

**The three tables**
- **Auto-approval:** a renewal with no claims gets `AUTO_APPROVED` at premium 0. Age varies across `{18, 40, 80}` to show it plays no part. Two comparison rows show a new applicant with no claims and a renewal with one claim both getting `APPROVED`.
- **Rejection:** the risk-score limit of 75 is a column. The rows straddle it: age 9 with 5 claims is approved, age 10 with 5 claims is rejected, and a senior over the limit is rejected. Applicant type is `{NEW, RENEWAL}` in every row, since it doesn't affect rejection.
- **Pricing:** the senior age of 65 is a column. The boundary rows are age 64 and age 65 with the same risk score. There are three consecutive claim counts (0, 1, 2) for the standard and senior bands, so it's visible the premium rises per claim.

**Assumptions**
- The risk score is private, so it can't be a column. Each table states in its `@Description` that the score is reached through age and claim count. Rejection and pricing are separate tables, but the rejection table also carries the premium (0 when rejected).
- I left out `hasActivePolicy`. Nothing in the result depends on it, and the policy lookup is only a stub.
- I didn't test a renewal with no claims at a risk score above 75. That would need an age of 760 or more, so I treated it as unreachable.