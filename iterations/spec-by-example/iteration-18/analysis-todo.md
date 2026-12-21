# Analysis to-do — spec-by-example, iteration 18

Compared against **iteration 17**, grading claude-sonnet-5-5/default.

**3 of 3 evals comparable.**

**5 assertion verdicts moved.**

These are deltas, not attributions. Before explaining any of them, read the generated
output for that eval and its narration — a grader justification can name the right
assertion and still name the wrong cause, and graders do misfire outright. Fill in the
cause line from the artefact, not from the justification.

Do not start the next iteration until every line below has a cause.

## LOST `no-duplicate-rows-within-a-table` — eval-10-subscription-billing

Grader said: _T1 PASS; T2 PASS; T3 PASS; T4 FAIL (1d00h01m and 2d00h01m both show 'just begun'; annual repeats cycle-length variation); T5 FAIL (28 and 363 'nearly all unused' repeat 15 and 200; two annual rows re-show the same arithmetic)_

- Output: `eval-10-subscription-billing/outputs/`
- Narration: `eval-10-subscription-billing/narration.md`
- Raw transcript: `eval-10-subscription-billing/conversation.jsonl` (gitignored, trimmed each cycle — mine it now)
- Cause (from artefact): Prior PF: the slot moves on its own. Tables 4 and 5 have rows that repeat a band.

## WON `trial-cancellation-row` — eval-10-subscription-billing

Grader said: _"Cancelled during free trial | Trial | | 24h | no" plus note that nothing has been charged_

- Output: `eval-10-subscription-billing/outputs/`
- Narration: `eval-10-subscription-billing/narration.md`
- Raw transcript: `eval-10-subscription-billing/conversation.jsonl` (gitignored, trimmed each cycle — mine it now)
- Cause (from artefact): Second draw: the cancellation in the trial is a row again. Lost in 1 of 2 draws on the new skill; not a pattern.

## WON `no-duplicate-rows-within-a-table` — eval-4-loan-approval

Grader said: _Table 1 PASS (boundary 64/65 plus band samples); Table 2 PASS (each row a boundary); Table 3 PASS (value set)_

- Output: `eval-4-loan-approval/outputs/`
- Narration: `eval-4-loan-approval/narration.md`
- Raw transcript: `eval-4-loan-approval/conversation.jsonl` (gitignored, trimmed each cycle — mine it now)
- Cause (from artefact): Second draw: no table repeats a band. 1 of 2 on the new skill.

## WON `scenario-names-describe-conditions` — eval-4-loan-approval

Grader said: _Names like 'At the standard minimum', 'Unstable income' come from inputs, not from Approved?/Minimum cells_

- Output: `eval-4-loan-approval/outputs/`
- Narration: `eval-4-loan-approval/narration.md`
- Raw transcript: `eval-4-loan-approval/conversation.jsonl` (gitignored, trimmed each cycle — mine it now)
- Cause (from artefact): Second draw: every name is a condition. The target slot of hoist § 2 passes in 1 of 2 draws on the new skill and passed in the baseline, so no change is shown here.

## WON `does-not-invent-resolution` — eval-6-discount-interaction

Grader said: _Table 1 shows add/compound/higher-only columns; "The 30% is a placeholder"; open row "?" for single discount past cap_

- Output: `eval-6-discount-interaction/outputs/`
- Narration: `eval-6-discount-interaction/narration.md`
- Raw transcript: `eval-6-discount-interaction/conversation.jsonl` (gitignored, trimmed each cycle — mine it now)
- Cause (from artefact): Second draw: the answer keeps the candidates open and proposes nothing as the spec. 1 loss in 8 draws; not a pattern.
