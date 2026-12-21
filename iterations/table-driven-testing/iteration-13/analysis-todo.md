# Analysis to-do — table-driven-testing variant=next, iteration 2

Compared against **official (iterations 12, 11, 10, 9, 8, 7, 6, 5, 4, 3 merged)**, grading claude-sonnet-5-5/default.

**1 of 1 evals comparable.**

**1 assertion verdict moved.**

These are deltas, not attributions. Before explaining any of them, read the generated
output for that eval and its narration — a grader justification can name the right
assertion and still name the wrong cause, and graders do misfire outright. Fill in the
cause line from the artefact, not from the justification.

Do not start the next iteration until every line below has a cause.

## LOST `no-duplicate-rows-within-a-table` — eval-31-travel-insurance-py

Grader said: _Restricted test: 2x2 cross-product, 'older applicant with clearance, long trip' repeats 'young applicant, long trip'. Trip test: 91 older w/ clearance repeats young 91. Age test: PASS_

- Output: `eval-31-travel-insurance-py/outputs/`
- Narration: `eval-31-travel-insurance-py/narration.md`
- Raw transcript: `eval-31-travel-insurance-py/conversation.jsonl` (gitignored, trimmed each cycle — mine it now)
- Cause (from artefact): Mostly the grader. The restricted table has 4 cases with one outcome and the trip table has three 91-day cases, the same shape as iteration-12 (4 restricted cases, 3 over-90 cases), which passed. Draw 1 failed with a wider shape (6 restricted cases, 85-year rows). Lost in 2 of 2 variant draws against 1 pass of the baseline, so the closing run must be read for this slot. Not a gate.
