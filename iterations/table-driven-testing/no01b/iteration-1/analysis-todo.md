# Analysis to-do — table-driven-testing variant=no01b, iteration 1

Compared against **official (iterations 17, 16, 15, 14, 13, 12, 11, 10, 9, 8, 7, 6, 5, 4, 3 merged)**, grading claude-sonnet-5-5/default.

**1 of 1 evals comparable.**

**2 assertion verdicts moved.**

These are deltas, not attributions. Before explaining any of them, read the generated
output for that eval and its narration — a grader justification can name the right
assertion and still name the wrong cause, and graders do misfire outright. Fill in the
cause line from the artefact, not from the justification.

Do not start the next iteration until every line below has a cause.

## WON `concerns-decomposed` — eval-31-travel-insurance-py

Grader said: _Three tests: test_requires_medical_clearance_from_age_70, test_refers_trips_over_90_days_to_manual_review, test_declines_restricted_destinations_regardless_

- Output: `eval-31-travel-insurance-py/outputs/`
- Narration: `eval-31-travel-insurance-py/narration.md`
- Raw transcript: `eval-31-travel-insurance-py/conversation.jsonl` (gitignored, trimmed each cycle — mine it now)
- Cause (from artefact): Bisect variant without rule 01b. The answer has 3 tests, one for each rule; the slot passes. Compared with iteration 17 of the promoted skill, which had one test. The narration: 'splitting the rules into three separate checks'.

## WON `separates-age-duration-destination` — eval-31-travel-insurance-py

Grader said: _Separate tests for age/clearance, trip days, and restricted destination_

- Output: `eval-31-travel-insurance-py/outputs/`
- Narration: `eval-31-travel-insurance-py/narration.md`
- Raw transcript: `eval-31-travel-insurance-py/conversation.jsonl` (gitignored, trimmed each cycle — mine it now)
- Cause (from artefact): Same artefact as `concerns-decomposed` above.
