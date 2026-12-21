# Analysis to-do — table-driven-testing variant=no04, iteration 1

Compared against **official (iterations 17, 16, 15, 14, 13, 12, 11, 10, 9, 8, 7, 6, 5, 4, 3 merged)**, grading claude-sonnet-5-5/default.

**1 of 1 evals comparable.**

**3 assertion verdicts moved.**

These are deltas, not attributions. Before explaining any of them, read the generated
output for that eval and its narration — a grader justification can name the right
assertion and still name the wrong cause, and graders do misfire outright. Fill in the
cause line from the artefact, not from the justification.

Do not start the next iteration until every line below has a cause.

## WON `concerns-decomposed` — eval-31-travel-insurance-py

Grader said: _Four tests: age/clearance, under-70, over-90-days manual review, restricted destination; each focused._

- Output: `eval-31-travel-insurance-py/outputs/`
- Narration: `eval-31-travel-insurance-py/narration.md`
- Raw transcript: `eval-31-travel-insurance-py/conversation.jsonl` (gitignored, trimmed each cycle — mine it now)
- Cause (from artefact): Bisect variant without the rule 04 paragraph. The answer has 4 tests, one for each rule; the slot passes. Compared with iteration 17 of the promoted skill, which had one test. The narration first settles on 'one decision table', and the answer still has the age rule, the trip rule and the destination rule apart.

## LOST `scenario-names-describe-conditions` — eval-31-travel-insurance-py

Grader said: _test_approves_under_70_regardless_of_medical_clearance uses [(18, True), (69, False)] with no scenario ids_

- Output: `eval-31-travel-insurance-py/outputs/`
- Narration: `eval-31-travel-insurance-py/narration.md`
- Raw transcript: `eval-31-travel-insurance-py/conversation.jsonl` (gitignored, trimmed each cycle — mine it now)
- Cause (from artefact): Real: `test_approves_under_70_regardless_of_medical_clearance` has two cases with no ids. One draw.

## WON `separates-age-duration-destination` — eval-31-travel-insurance-py

Grader said: _Age/clearance, trip-over-90, and restricted-destination each have their own parametrized test._

- Output: `eval-31-travel-insurance-py/outputs/`
- Narration: `eval-31-travel-insurance-py/narration.md`
- Raw transcript: `eval-31-travel-insurance-py/conversation.jsonl` (gitignored, trimmed each cycle — mine it now)
- Cause (from artefact): Same artefact as `concerns-decomposed` above.
