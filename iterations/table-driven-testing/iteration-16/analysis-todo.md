# Analysis to-do — table-driven-testing, iteration 16

Compared against **iteration 15**, grading claude-sonnet-5-5/default.

**1 of 1 evals comparable.**

**2 assertion verdicts moved.**

These are deltas, not attributions. Before explaining any of them, read the generated
output for that eval and its narration — a grader justification can name the right
assertion and still name the wrong cause, and graders do misfire outright. Fill in the
cause line from the artefact, not from the justification.

Do not start the next iteration until every line below has a cause.

## LOST `concerns-decomposed` — eval-31-travel-insurance-py

Grader said: _test_decides_by_age_trip_length_and_clearance mixes age/clearance and trip-duration rules in one table_

- Output: `eval-31-travel-insurance-py/outputs/`
- Narration: `eval-31-travel-insurance-py/narration.md`
- Raw transcript: `eval-31-travel-insurance-py/conversation.jsonl` (gitignored, trimmed each cycle — mine it now)
- Cause (from artefact): Real, and now a pattern. One test holds the age rule and the trip rule (7 cases); the narration says 'keep one decision table ... since the rules depend on each other'. Iteration 17 has one test for all rules: 'I kept it as one table because all four rules decide a single outcome'. Iteration 14 said 'all of this sits in one decision function'. So 3 of 5 official draws on the new skill merge the rules (14, 16, 17), and no stored draw before the batch did (prior PP). All three narrations reason from 'what decides the outcome', which is the wording of the new rule 01b and of the new paragraph of rule 04. Which of the two is the cause is not shown.

## LOST `separates-age-duration-destination` — eval-31-travel-insurance-py

Grader said: _Age/clearance and 90-day duration cases share test_decides_by_age_trip_length_and_clearance; only destination is separate_

- Output: `eval-31-travel-insurance-py/outputs/`
- Narration: `eval-31-travel-insurance-py/narration.md`
- Raw transcript: `eval-31-travel-insurance-py/conversation.jsonl` (gitignored, trimmed each cycle — mine it now)
- Cause (from artefact): Same artefact and cause as `concerns-decomposed` above.

