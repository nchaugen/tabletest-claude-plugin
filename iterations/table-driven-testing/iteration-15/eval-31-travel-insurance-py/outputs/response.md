I wrote the tests in `tests/test_evaluate_application.py`. They collect and import cleanly, and all 15 cases fail with `NotImplementedError` because the stub is still unimplemented. I ran them with the system `pytest`. The stub is untouched.

The four tests cover the four rules:

| Test | Rule | Cases |
|---|---|---|
| `test_declines_a_restricted_destination_regardless` | Restricted destinations are declined. | 5 cases varying age, trip length and clearance together. |
| `test_requires_medical_clearance_from_age_70` | Applicants aged 70 or over need clearance. | Ages 69 and 70, each with and without clearance. |
| `test_sends_trips_over_90_days_to_manual_review` | Trips over 90 days go to manual review. | 90 days is approved and 91 days goes to manual review. |
| `test_sends_long_trips_to_manual_review_regardless` | Long trips go to manual review whatever the age. | A 120-day trip with young, under-70, and 70-or-over applicants, with and without clearance. |

Every case has a descriptive id, and the test bodies contain no branching.

The rules left some points open, so I made these assumptions. They're also written in the test file's docstring.
- **Restricted destinations come first:** they are declined whatever the age, trip length or clearance.
- **Long trips for uncleared 70+ applicants:** a trip over 90 days goes to manual review even if the applicant is 70 or over without clearance. The rules say "whatever the applicant's age", so I did not decline these.
- **Short trips for uncleared 70+ applicants:** an applicant aged 70 or over without clearance on a trip of 90 days or less is declined. The rules only say "approved only if cleared", so declined rather than manual review is my reading.
- **Clearance under 70:** it makes no difference.
- **Limits are inclusive:** 90 days counts as short, and 70 counts as "70 or over".

If you read any of these differently, change the matching rows.