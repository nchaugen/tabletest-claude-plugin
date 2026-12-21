# Analysis to-do — table-driven-testing, iteration 19

Compared against **iteration 18**, grading claude-sonnet-5-5/default.

**1 of 1 evals comparable.**

**1 assertion verdict moved.**

These are deltas, not attributions. Before explaining any of them, read the generated
output for that eval and its narration — a grader justification can name the right
assertion and still name the wrong cause, and graders do misfire outright. Fill in the
cause line from the artefact, not from the justification.

Do not start the next iteration until every line below has a cause. A slot whose prior
holds both P and F gets "Moves on its own; not read." (AGENTS.md, Analysing a variant outcome).

## LOST `threshold-as-column` — eval-31-travel-insurance-py

Grader said: _Params are only (age, has_medical_clearance, decision); no 70 or 90 threshold column, e.g. pytest.param(70, False, ...)_

- Output: `eval-31-travel-insurance-py/outputs/`
- Narration: `eval-31-travel-insurance-py/narration.md`
- Raw transcript: `eval-31-travel-insurance-py/conversation.jsonl` (gitignored, trimmed each cycle — mine it now)
- Cause (from artefact): Variance probe of `no-duplicate-rows-within-a-table` on eval-31 (two passes each on iterations 12 and 19, suffixes `nd1`, `nd2`). The slot fails in 4 of 4 passes; a regrade, so no artefact is read for the other slots.
