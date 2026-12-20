I wrote 14 table-driven tests in `tests/test_travel_policy.py`. They collect cleanly. All 14 fail with `NotImplementedError`, as expected, because I left the stub alone.

There are four parametrized tests, one per rule. Each row has a name that describes its condition:
- **Restricted destination:** four rows vary age, trip length and clearance together, and all expect `DECLINED`. The rows are chosen so that any other rule would give a different answer, such as approval, a manual review, or a decline for age.
- **Trips over 90 days:** three rows (under 70, 70 or over without clearance, 70 or over with clearance) all expect `MANUAL_REVIEW`.
- **Trip-length limit:** 1, 90 and 91 days for a 40-year-old. A 90-day trip is `APPROVED` and a 91-day trip is `MANUAL_REVIEW`.
- **Age and clearance:** ages 69 and 70, each with and without clearance. Clearance makes no difference at 69. At 70 it decides between `DECLINED` and `APPROVED`.

I made these assumptions, which are also written in the test file's docstring:
1. **Unclear age 70+ case:** an applicant aged 70 or over without clearance, on a trip of 90 days or less, is `DECLINED`. "Approved only if" doesn't say whether the outcome is a decline or a manual review. If you want a manual review there, change the one row with id `first age of 70, no clearance`.
2. **Precedence:** a restricted destination comes first, then the 90-day check, then the age and clearance rule. This follows your "regardless" wording.
3. **Under 70:** clearance has no effect.
4. **Threshold columns:** `evaluate_application` doesn't take the 70-year and 90-day thresholds as parameters. They appear in the docstring and the row ids, not as columns.

I ran pytest with the system `pytest` at `/opt/homebrew/bin/pytest`, since the project has no `.venv`.