# Analysis to-do — tabletest variant=next, iteration 9

Compared against **official (iterations 101, 100, 97, 96, 95, 94, 93, 92, 91, 90, 89, 88, 87, 86, 85, 84, 83, 82, 81, 80, 79, 78, 77, 76, 75, 74, 73, 72, 71, 70, 69, 68, 67, 66, 65, 64, 63, 62, 61, 60, 59, 58, 57, 56, 55, 54, 53, 52, 51, 50, 49, 48, 47, 46, 45, 44, 43, 42, 41, 40 merged)**, grading claude-sonnet-5-5/default.

**5 of 5 evals comparable.**

**12 assertion verdicts moved. 4 have a stable prior; 8 move on their own and are not read.**

These are deltas, not attributions. Before explaining any of them, read the generated
output for that eval and its narration — a grader justification can name the right
assertion and still name the wrong cause, and graders do misfire outright. Fill in the
cause line from the artefact, not from the justification.

Do not start the next iteration until every line below has a cause. A slot whose prior
holds both P and F, or one draw, has its cause filled in: "Moves on its own; not read."
(AGENTS.md, Analysing a variant outcome).

## LOST `1.8-correctness-expected-values` — eval-14-weekly-pay

Grader said: _41h@20: 800+30=830; 50@15.5: 620+155... =852.50; 45 Sunday@20=1800; 10,-4 → 200-80=120?_

- Output: `eval-14-weekly-pay/outputs/`
- Narration: `eval-14-weekly-pay/narration.md`
- Raw transcript: `eval-14-weekly-pay/conversation.jsonl` (gitignored, trimmed each cycle — mine it now)
- Prior: PPP — stable. Read it if it is a target or a sentinel; otherwise draw the eval once more.
- Cause (from artefact): Grader error, not the variant. Every expected value of the answer is right: I computed each row by hand. The grader priced -4 Sunday hours at the base rate (`200-80=120?`); Sunday hours are double time, so 200 - 160 = 40, as the row states. Two re-grades of the stored answer pass the slot (F, P, P).

## WON `rule-traceable-to-requirement` — eval-14-weekly-pay

Grader said: _"Sunday and holiday hours are paid on their own and never count toward the weekday threshold"_

- Output: `eval-14-weekly-pay/outputs/`
- Narration: `eval-14-weekly-pay/narration.md`
- Raw transcript: `eval-14-weekly-pay/conversation.jsonl` (gitignored, trimmed each cycle — mine it now)
- Prior: PPF
- Cause (from artefact): Moves on its own; not read.

## LOST `decision-claim-cliff` — eval-18-convert-from-code

Grader said: _Decision rows use claims 0, 1, 5 only; no row has 4 claims_

- Output: `eval-18-convert-from-code/outputs/`
- Narration: `eval-18-convert-from-code/narration.md`
- Raw transcript: `eval-18-convert-from-code/conversation.jsonl` (gitignored, trimmed each cycle — mine it now)
- Prior: FFP
- Cause (from artefact): Moves on its own; not read.

## LOST `decision-cliff-independent-of-age` — eval-18-convert-from-code

Grader said: _Rejection only at "{NEW, RENEWAL} | 10 | 5"; no 4-claim row and no second age at 5 claims._

- Output: `eval-18-convert-from-code/outputs/`
- Narration: `eval-18-convert-from-code/narration.md`
- Raw transcript: `eval-18-convert-from-code/conversation.jsonl` (gitignored, trimmed each cycle — mine it now)
- Prior: FFP
- Cause (from artefact): Moves on its own; not read.

## LOST `observable-io-only` — eval-18-convert-from-code

Grader said: _'Max Risk Score (Policy)' column is named after the internal risk score_

- Output: `eval-18-convert-from-code/outputs/`
- Narration: `eval-18-convert-from-code/narration.md`
- Raw transcript: `eval-18-convert-from-code/conversation.jsonl` (gitignored, trimmed each cycle — mine it now)
- Prior: FFP
- Cause (from artefact): Moves on its own; not read.

## WON `premium-claim-effect-varies-by-band` — eval-18-convert-from-code

Grader said: _pairs at ages 39 and 70_

- Output: `eval-18-convert-from-code/outputs/`
- Narration: `eval-18-convert-from-code/narration.md`
- Raw transcript: `eval-18-convert-from-code/conversation.jsonl` (gitignored, trimmed each cycle — mine it now)
- Prior: PPF
- Cause (from artefact): Moves on its own; not read.

## LOST `rule-statable-from-table` — eval-18-convert-from-code

Grader said: _decidesApplicationOutcome FAIL: age 9 vs 10 at 5 claims needs an unpublished risk formula. chargesPremium PASS._

- Output: `eval-18-convert-from-code/outputs/`
- Narration: `eval-18-convert-from-code/narration.md`
- Raw transcript: `eval-18-convert-from-code/conversation.jsonl` (gitignored, trimmed each cycle — mine it now)
- Prior: PFP
- Cause (from artefact): Moves on its own; not read.

## WON `separates-decision-and-premium` — eval-18-convert-from-code

Grader said: _no table carries both_

- Output: `eval-18-convert-from-code/outputs/`
- Narration: `eval-18-convert-from-code/narration.md`
- Raw transcript: `eval-18-convert-from-code/conversation.jsonl` (gitignored, trimmed each cycle — mine it now)
- Prior: FFF — stable. Read it if it is a target or a sentinel; otherwise draw the eval once more.
- Cause (from artefact): Not a target of the variant, which adds text on a known issue only. One draw; not credited to the variant and not read.

## WON `list-syntax-correct` — eval-20-collections-and-quoting

Grader said: _All 68 List-typed cell(s) use bracket syntax._

- Output: `eval-20-collections-and-quoting/outputs/`
- Narration: `eval-20-collections-and-quoting/narration.md`
- Raw transcript: `eval-20-collections-and-quoting/conversation.jsonl` (gitignored, trimmed each cycle — mine it now)
- Prior: PPF
- Cause (from artefact): Moves on its own; not read.

## WON `description-no-redundant-field-values` — eval-23-loan-approval-tt

Grader said: _Clause 1: names like 'Under 65, just above threshold', 'Senior, at threshold' contain 65, which is the rule's age cut not a row cell (rows hold 18/40/64/65/80 though 'Under 65' not a cell value); 'Last year before senior age' no literals. Clause 2: Description states no fixed input value shared by all rows; mentions 600 as an open question about the threshold, a policy figure. Passes._

- Output: `eval-23-loan-approval-tt/outputs/`
- Narration: `eval-23-loan-approval-tt/narration.md`
- Raw transcript: `eval-23-loan-approval-tt/conversation.jsonl` (gitignored, trimmed each cycle — mine it now)
- Prior: FF — stable. Read it if it is a target or a sentinel; otherwise draw the eval once more.
- Cause (from artefact): Not a target of the variant, which adds text on a known issue only. One draw; not credited to the variant and not read.

## WON `no-table-reproves-another` — eval-23-loan-approval-tt

Grader said: _Only one @TableTest method exists; no @TableTest re-proves another._

- Output: `eval-23-loan-approval-tt/outputs/`
- Narration: `eval-23-loan-approval-tt/narration.md`
- Raw transcript: `eval-23-loan-approval-tt/conversation.jsonl` (gitignored, trimmed each cycle — mine it now)
- Prior: FF — stable. Read it if it is a target or a sentinel; otherwise draw the eval once more.
- Cause (from artefact): Not a target of the variant, which adds text on a known issue only. One draw; not credited to the variant and not read.

## WON `rule-falsifiable-by-a-row` — eval-23-loan-approval-tt

Grader said: _decidesLoanFromScoreAgeAndIncome: Decision? PASS — varies APPROVED/REJECTED/PENDING_REVIEW, not copy of inputs, fixed return would fail. Only one expectation column._

- Output: `eval-23-loan-approval-tt/outputs/`
- Narration: `eval-23-loan-approval-tt/narration.md`
- Raw transcript: `eval-23-loan-approval-tt/conversation.jsonl` (gitignored, trimmed each cycle — mine it now)
- Prior: PF
- Cause (from artefact): Moves on its own; not read.
