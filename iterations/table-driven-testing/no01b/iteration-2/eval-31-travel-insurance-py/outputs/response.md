I wrote the tests in `tests/test_travel_policy.py`, but I couldn't run them. No Python on this machine has pytest installed, and there's no venv or `uv`. The file compiles, and the imports (`Decision`, `evaluate_application`) match the stub. The stub is untouched, so every test should fail with `NotImplementedError` and none should fail at collection. Please run `pytest` once to confirm that.

There are three parametrized tests, each covering one rule, and every row has a descriptive id:

1. **Restricted destinations are declined whatever else is true.** The three rows are an application that would otherwise be approved, one that would otherwise go to manual review, and one that would otherwise be declined for age. All three expect `DECLINED`.
2. **Applicants aged 70 or over need medical clearance on short trips.** The rows are ages 69 and 70, with and without clearance. The age-69 pair shows clearance makes no difference under 70.
3. **Trips over 90 days go to manual review, whatever the age.** The rows are 90 days (`APPROVED`) against 91 days (`MANUAL_REVIEW`). Two more 91-day rows have an older applicant with and without clearance.

The 70 and 90 thresholds aren't columns because the function doesn't take them as parameters. They are stated in the module docstring instead.

The rules left a few cases open, so I made these assumptions, also recorded in the docstring:
- **Precedence:** a restricted destination beats a long trip, and a long trip beats the age and clearance check.
- **Older applicant, no clearance, trip of 90 days or less:** `DECLINED`, not manual review.
- **Older applicant, no clearance, trip over 90 days:** `MANUAL_REVIEW`. Clearance is only checked on trips of 90 days or less.
- **Other inputs:** each test holds the inputs it isn't varying at plain values, such as an unrestricted destination and a 30-day trip.

If you read any of these differently, those rows are the ones to change.