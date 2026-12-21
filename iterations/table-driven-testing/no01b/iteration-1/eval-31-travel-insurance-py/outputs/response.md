I wrote the tests in `tests/test_travel_policy.py`, but I haven't run them. pytest isn't installed here (no `.venv`, no `uv`), so all I could check is that the file compiles with `py_compile`. The `travel_policy` stub is untouched. Once pytest is available, `pytest` should collect 19 cases and fail them with `NotImplementedError`.

There are three parametrized tests, one per concern. Inputs that belong to another concern are held at a fixed, valid value.

1. **Medical clearance from age 70** has 7 cases. They straddle 69 and 70, with and without clearance, plus an elderly pair.
2. **Trips over 90 days go to manual review** has 7 cases. They straddle 90 and 91 days, and the long-trip cases vary age and clearance to show neither changes the outcome.
3. **Restricted destinations are declined regardless** has 5 cases that all expect `DECLINED`. Age, trip length and clearance vary together in one list, including long trips, so a wrong precedence would fail.

I made these assumptions where the rules were silent, and they're written at the top of the test file:
- An applicant aged 70 or over without clearance on an in-limit trip is `DECLINED`. The rules only say they aren't approved, and don't say what happens instead.
- A trip over 90 days goes to `MANUAL_REVIEW` whatever the clearance. Clearance only matters on in-limit trips.
- A restricted destination is declined before anything else is checked, so it beats the manual review for long trips.
- A 90-day trip counts as "at most 90", so it is approved. An age of 70 is the first age that needs clearance.

If any of these is wrong, the cases that depend on it are the ones to change.