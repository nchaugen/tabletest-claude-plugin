I wrote `tests/test_travel_policy.py`, but I haven't run it. pytest isn't installed in this environment and there is no `.venv`, `uv` or `pip`. I confirmed that the file parses and that `travel_policy` imports. I did not check pytest collection or the failures. I expect every case to fail with `NotImplementedError` against the stub, which I left unimplemented as asked.

The file has four parametrized tables, each with named cases:

| Test | What it checks |
|---|---|
| `test_declines_restricted_destination_regardless_of_other_inputs` | A restricted destination is declined. Age, trip length and clearance vary together across 6 cases, all expecting `DECLINED`. |
| `test_routes_trips_over_ninety_days_to_manual_review` | The trip boundary at 1, 90 and 91 days. |
| `test_routes_long_trips_to_manual_review_regardless_of_age` | A 91-day trip goes to manual review at ages 30, 69, 70 and 95, with and without clearance. |
| `test_requires_medical_clearance_from_age_seventy` | The age boundary at 69 and 70, plus 85, each with and without clearance. |

**Assumptions** (also noted in the test file's docstring):
- **Precedence:** a restricted destination is checked first, then a trip over 90 days, then age and clearance. So an applicant aged 70 or over without clearance on a 91-day trip goes to manual review, not decline.
- **Older applicant without clearance:** I assumed `DECLINED`, because "approved only if" implies they aren't approved and the rules name no other outcome.
- **Limits:** 69 counts as under 70, and 90 days counts as "at most 90".

To run the tests, install pytest (`python3 -m pip install pytest`, or create a venv first) and run `pytest`.