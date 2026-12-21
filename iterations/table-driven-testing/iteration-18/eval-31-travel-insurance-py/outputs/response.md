I wrote the tests in `tests/test_travel_policy.py`. All 17 cases collect cleanly. They all fail on the stub's `NotImplementedError`, which is what you wanted. I left the stub unimplemented.

pytest wasn't installed in the project, so I ran it from a throwaway venv in `/tmp`. The project itself is unchanged.

**The four tables, one per rule:**
- **Restricted destination:** 4 cases, all `DECLINED`. Age, trip length and clearance vary together, including a long trip and a 75-year-old with clearance.
- **Trip length:** 1, 90 and 91 days. 1 and 90 are `APPROVED`; 91 is `MANUAL_REVIEW`.
- **Long trip:** 4 cases at 91 days, with ages 18, 69, 70 and 95 and mixed clearance. All are `MANUAL_REVIEW`.
- **Age and clearance:** ages 69, 70 and 85, each with and without clearance. 70 and over without clearance is `DECLINED`. Everyone else is `APPROVED`.

In the trip-length and age tables the limits (90 and 70) are columns, with an assert pinning each to its value. The function doesn't take them as arguments. Each table's test body only calls the function and asserts, with no branching.

**Assumptions** (also in the module docstring), since the rules leave these open:
- **Precedence:** restricted destination beats long trip, which beats age and clearance. So a restricted long trip is `DECLINED`. A 70+ applicant without clearance on a long trip goes to `MANUAL_REVIEW`.
- **No clearance at 70 or over:** this is `DECLINED`, not `MANUAL_REVIEW`.
- **Clearance under 70:** it has no effect on applicants under 70.
- **Boundaries:** age 70 counts as "70 or over", and exactly 90 days counts as "at most 90".