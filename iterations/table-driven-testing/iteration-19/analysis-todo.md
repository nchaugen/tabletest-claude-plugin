# Analysis to-do — table-driven-testing, iteration 19

Compared against **iteration 18**, grading claude-sonnet-5-5/default.

**1 of 1 evals comparable.**

**1 assertion verdict moved.**

These are deltas, not attributions. Before explaining any of them, read the generated
output for that eval and its narration — a grader justification can name the right
assertion and still name the wrong cause, and graders do misfire outright. Fill in the
cause line from the artefact, not from the justification.

Do not start the next iteration until every line below has a cause.

## LOST `threshold-as-column` — eval-31-travel-insurance-py

Grader said: _Params are only (age, has_medical_clearance, decision); no 70 or 90 threshold column anywhere_

- Output: `eval-31-travel-insurance-py/outputs/`
- Narration: `eval-31-travel-insurance-py/narration.md`
- Raw transcript: `eval-31-travel-insurance-py/conversation.jsonl` (gitignored, trimmed each cycle — mine it now)
- Cause (from artefact): Moves on its own (F, F, F, P, F over the last draws). The function takes no threshold, so the slot is not a target.
