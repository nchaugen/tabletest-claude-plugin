I wrote the tests in `tests/test_travel_policy.py`. All 11 cases collect cleanly and fail on `NotImplementedError`, as expected. The stub in `src/travel_policy.py` is unchanged.

**Tests**
- **`test_decides_by_age_trip_length_and_clearance`** covers non-restricted destinations in 7 rows:
  - Age 69 and 70 are pinned on both sides of the 70 boundary.
  - 90 and 91 days are pinned on both sides of the 90-day boundary.
  - Clearance is shown not to matter under 70, and not to matter on trips over 90 days.
- **`test_declines_restricted_destination_regardless_of_other_inputs`** has 4 rows. Age, trip length and clearance vary together, and every row expects `DECLINED`. I used one case list rather than stacked `parametrize` decorators, so the inputs aren't crossed.

Each row has a plain-language id that names the condition, not the outcome.

**Assumptions**
The rules leave a few things open. I chose these and recorded them in the test file's docstring:
1. **Precedence:** restricted destination is checked first, then trip length over 90 days, then age and clearance.
2. **Age 70+ without clearance on a trip of 90 days or less:** `DECLINED`. The rules only say "approved only if cleared", so `MANUAL_REVIEW` would also be defensible. If you want that instead, change the one row `70 without clearance on the longest standard trip`.
3. **Age 70+ on a trip over 90 days:** `MANUAL_REVIEW`, with or without clearance. This follows from "whatever the applicant's age".
4. **Boundaries:** age 70 counts as "70 or over", and 90 days counts as "at most 90 days".

The tests call `evaluate_application` with keyword arguments that match the stub's parameter names.

I deleted `tests/.gitkeep`, since the directory now has a real file in it.