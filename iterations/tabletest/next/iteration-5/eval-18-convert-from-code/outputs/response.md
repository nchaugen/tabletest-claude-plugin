I wrote three TableTests for `evaluateApplication` in `src/test/java/com/example/InsuranceEvaluatorTest.java`. All 25 generated cases pass (`gradle test --offline`).

I also added `org.tabletest:tabletest-junit:1.2.3` to `build.gradle`, since it wasn't there.

The three tables:
1. **Auto-approval:** a renewal with no claims is auto-approved at a premium of 0, whatever the age. The age cell is a value set `{18, 65, 800}`. Age 800 would exceed the risk limit for anyone else, so that case shows auto-approval is checked before the risk limit. Two rows cover a renewal with a claim and a new applicant with no claims, both approved.
2. **Rejection:** the risk limit of 75 is straddled once through age and once through claim count. The applicant type is a value set `{NEW, RENEWAL}`.
3. **Premium:** it covers the standard and senior rates, with a straddling pair at ages 64 and 65. Claims of 0, 1 and 2 at ages 30 and 70 show the premium rises per claim. The type is varied across `{NEW, RENEWAL}` once a claim exists.

Assumptions:
- **Policy columns:** the risk limit (75) and the senior age (65) appear as policy columns that the test method accepts but doesn't pass on. The boundary rows fail if the implementation's constants differ from them.
- **Risk score:** it isn't observable through the API, so I tested the rejection through age and claim count. Exposing a narrower risk-score function would let the risk score and premium arithmetic each get their own table.
- **Ignored code:** I didn't test the `hasActivePolicy` field or the policy-database check, because they have no effect on the result.