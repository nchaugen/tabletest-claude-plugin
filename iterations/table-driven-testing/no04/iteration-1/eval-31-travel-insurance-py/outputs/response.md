I wrote the tests in `tests/test_travel_policy.py`. All 14 collect and import cleanly. They all fail, as they should, because the stub is untouched and raises `NotImplementedError`. I ran them once with pytest in a throwaway venv.

**What the tests cover**

Each test is a parametrized table with a named id per row. Every test calls `evaluate_application` once and asserts the result, with no branching in the test body.

| Test | Rows | Rule checked |
|---|---|---|
| `test_decides_by_age_and_clearance_for_trips_within_the_limit` | 4 | Age 69 against age 70, and clearance against none, on trips of 90 days or less. It includes a 90-day trip, the longest one that isn't sent to review. |
| `test_approves_under_70_regardless_of_medical_clearance` | 2 | Clearance makes no difference under 70. |
| `test_sends_trips_over_90_days_to_manual_review_regardless_of_age` | 4 | A trip of 91 days or more goes to manual review whatever the age or clearance. |
| `test_declines_restricted_destinations_regardless_of_everything_else` | 4 | A restricted destination is declined whatever the age, trip length or clearance. |

**Assumptions** (also written in the module docstring)
- **Applicants 70 or over without clearance** on a trip of 90 days or less are declined, not sent to manual review. The rules only say they are approved if they have clearance.
- **Precedence** is restricted destination first (declined), then a trip over 90 days (manual review), then the age and clearance rule. A restricted destination on a long trip is therefore declined.
- **Boundaries**: age 70 counts as "70 or over", 90 days is within the limit, and 91 days is over it.

The "regardless" tests vary their ignored inputs together in one list of rows, so the combinations aren't multiplied.