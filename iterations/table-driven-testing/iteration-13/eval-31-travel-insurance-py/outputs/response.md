I wrote the tests in `tests/test_travel_policy.py`. They collect cleanly, and all 12 cases fail on the stub's `NotImplementedError`, as intended. I left the stub unimplemented.

There are three parametrized tests, one per concern. Each case has a name describing its condition.

- **Restricted destinations:** four cases that vary age, trip length and clearance together. All must be declined, including long trips and older applicants with clearance, so this also pins the precedence over the other rules.
- **Trip length:** 90 days is approved, and 91 days goes to manual review. The 91-day case runs for a young applicant and for older applicants with and without clearance.
- **Age and clearance:** ages 69 and 70, each with and without clearance, on a 30-day trip to an unrestricted destination.

I had to assume the following where the rules were silent. These are also written in the test file's docstring.
- **Age boundary:** "under 70" means age below 70, so 70 is the first age that needs clearance.
- **Trip boundary:** "at most 90 days" means 90 is approved and 91 is the first trip reviewed.
- **Precedence:** a restricted destination beats a long trip, and a long trip beats the age rule. A 70-year-old without clearance on a trip over 90 days therefore goes to manual review, not a decline.
- **Missing clearance:** a 70+ applicant without clearance on an otherwise acceptable application is declined. The rules only say "approved only if", so this is my reading.

I ran pytest with the system `pytest` at `/opt/homebrew/bin/pytest`, because the project has no `.venv`.