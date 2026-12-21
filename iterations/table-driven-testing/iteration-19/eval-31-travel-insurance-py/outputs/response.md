I wrote the tests in `tests/test_evaluate_application.py`. They import and collect cleanly, and all 12 cases fail with `NotImplementedError` from the stub, which is what we want at this stage. I left the stub as it was.

The 12 cases are split across three parametrized tests. Each case has a name that describes its condition.

| Test | Cases |
|---|---|
| `test_declines_restricted_destination_regardless` | Four cases that vary age, trip length and clearance together, including a long trip and an elderly uncleared applicant. All expect `DECLINED`. |
| `test_requires_medical_clearance_from_age_70` | Ages 18 and 69 are approved whatever their clearance. At age 70, `DECLINED` without clearance and `APPROVED` with it. |
| `test_sends_trips_over_90_days_to_manual_review` | 90 days is `APPROVED` and 91 is `MANUAL_REVIEW`. Two more 91-day cases cover an elderly applicant with and without clearance, both `MANUAL_REVIEW`. |

The other inputs in each test stay at fixed values: age 30, a 10-day trip, an unrestricted destination and no clearance.

The rules left a few things open, so I made these assumptions. They are also written in the test file's docstring.
- **Precedence:** a restricted destination beats a long trip, and a long trip beats the age and clearance checks.
- **Age 70 or over, no clearance, trip of 90 days or less:** `DECLINED`. The rules say "approved only if" but give no other outcome.
- **Age 70 or over, no clearance, trip over 90 days:** `MANUAL_REVIEW`, because the long-trip rule applies "whatever the applicant's age".
- **Clearance:** it only matters for applicants aged 70 or over.

I ran the tests with `python3 -m pytest`, since `python` isn't on the path here.