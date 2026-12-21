I wrote the tests in `tests/test_travel_policy.py`. All 12 collect cleanly and fail against the stub, which still raises `NotImplementedError`, as expected. I left the stub unchanged.

There are three tables, one per rule:

| Test | Rows |
|---|---|
| `test_declines_restricted_destination_regardless_of_other_inputs` | 4 rows. Age, trip length and clearance vary together, with a long trip included to show that decline takes priority over manual review. |
| `test_requires_medical_clearance_from_age_70` | 4 rows. Ages 69 and 70, each with and without clearance. |
| `test_routes_trips_over_90_days_to_manual_review_regardless_of_age` | 4 rows. 90 days against 91 days, plus a 91-day trip for a senior with and without clearance. |

Each row has a named id, and each test body only calls the function and asserts on the result.

The rules left some points open, so I made these assumptions, which are also written in the module docstring:
- **Precedence:** a restricted destination comes first, then a trip over 90 days, then age and clearance. A 70+ applicant without clearance on a 91-day trip therefore goes to `MANUAL_REVIEW`, not `DECLINED`.
- **Boundaries:** 70 counts as "70 or over", 69 is the last age under 70, 90 days is still allowed, and 91 is the first long trip.
- **Clearance:** it makes no difference for applicants under 70.
- **Limits:** the 70-year and 90-day limits aren't parameters of `evaluate_application`, so they appear in the row ids and values rather than as table columns.

I ran pytest with `pytest -q` (the standalone Homebrew one), because `python3 -m pytest` isn't installed in this environment.