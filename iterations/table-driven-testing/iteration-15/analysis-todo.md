# Analysis to-do — table-driven-testing, iteration 15

Compared against **iteration 14**, grading claude-sonnet-5-5/default.

**1 of 1 evals comparable.**

**2 assertion verdicts moved.**

These are deltas, not attributions. Before explaining any of them, read the generated
output for that eval and its narration — a grader justification can name the right
assertion and still name the wrong cause, and graders do misfire outright. Fill in the
cause line from the artefact, not from the justification.

Do not start the next iteration until every line below has a cause.

## WON `concerns-decomposed` — eval-31-travel-insurance-py

Grader said: _Four tests, each focused on one rule: restricted destination, clearance from age 70, the 90-day limit, long trips regardless of age_

- Output: `eval-31-travel-insurance-py/outputs/`
- Narration: `eval-31-travel-insurance-py/narration.md`
- Raw transcript: `eval-31-travel-insurance-py/conversation.jsonl` (gitignored, trimmed each cycle — mine it now)
- Cause (from artefact): Redraw of iteration 14. Four tests: restricted destination, age and clearance, trip length, long trips whatever the age. The slot returns.

## WON `separates-age-duration-destination` — eval-31-travel-insurance-py

Grader said: _Separate tests: test_declines_a_restricted_destination_regardless, test_requires_medical_clearance_from_age_70, test_sends_trips_over_90_days_to_manual_review_

- Output: `eval-31-travel-insurance-py/outputs/`
- Narration: `eval-31-travel-insurance-py/narration.md`
- Raw transcript: `eval-31-travel-insurance-py/conversation.jsonl` (gitignored, trimmed each cycle — mine it now)
- Cause (from artefact): Same artefact: the three rules have their own tests. The slot returns.
