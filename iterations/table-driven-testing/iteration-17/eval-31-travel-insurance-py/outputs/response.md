I wrote the tests in `tests/test_travel_policy.py`. All 13 cases collect cleanly and fail with `NotImplementedError`, as expected. The stub is untouched. I also removed the empty `tests/.gitkeep`.

It's one parametrized test with 13 named cases. Each case gives age, trip days, restricted destination, medical clearance and the expected `Decision`.

- **Under 70, up to 90 days:** approved. Clearance is varied across these cases, since the rule doesn't read it for this group.
- **Age 70 or over, up to 90 days:** approved with clearance, declined without. The cases straddle the boundary at 69/70 and sit on 90 days.
- **Trips over 90 days:** manual review at ages 30, 69, 70 and 85, with and without clearance. The edge is 90/91.
- **Restricted destination:** declined in every case, whether the applicant is young or old, cleared or not, on a short trip or a long one.

I made these assumptions where the rules were silent:
1. **Precedence:** restricted destination beats a long trip, which beats the age and clearance check.
2. **No clearance, age 70 or over, up to 90 days:** `DECLINED`. The rules say "approved only if" cleared and name no review route for this case, so this is the weakest assumption. If you want `MANUAL_REVIEW` here instead, change those two cases.
3. **Boundaries:** age 70 counts as "70 or over", and 90 days counts as "at most 90".
4. **Clearance for under-70s:** it has no effect, and the cases cover both values.

I kept it as one table because all four rules decide a single outcome, and the precedence cases show how they combine.