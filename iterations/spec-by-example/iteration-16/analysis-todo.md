# Analysis to-do — spec-by-example, iteration 16

Compared against **iteration 15**, grading claude-sonnet-5-5/default.

> ⚠️ **The baseline was graded under a different regime** (claude-sonnet-5/default vs claude-sonnet-5-5/default).
> A comparison is void across a change of grading regime — re-baseline rather than interpret this.

## ⚠️ Partial comparison

**1 of 10 evals comparable.** The rest were excluded from them:

- `eval-4-loan-approval` — the baseline never ran this eval; there is nothing to compare against
- `eval-5-order-transitions` — the baseline never ran this eval; there is nothing to compare against
- `eval-6-discount-interaction` — the baseline never ran this eval; there is nothing to compare against
- `eval-10-subscription-billing` — the baseline never ran this eval; there is nothing to compare against
- `eval-12-subscription-loyalty-trial` — the baseline never ran this eval; there is nothing to compare against
- `eval-16-order-splitting` — the baseline never ran this eval; there is nothing to compare against
- `eval-17-shopping-cart` — the baseline never ran this eval; there is nothing to compare against
- `eval-21-event-registration-sbe` — the baseline never ran this eval; there is nothing to compare against
- `eval-24-weekly-pay-sbe` — the baseline never ran this eval; there is nothing to compare against

**2 assertion verdicts moved.**

These are deltas, not attributions. Before explaining any of them, read the generated
output for that eval and its narration — a grader justification can name the right
assertion and still name the wrong cause, and graders do misfire outright. Fill in the
cause line from the artefact, not from the justification.

Do not start the next iteration until every line below has a cause.

## LOST `express-uses-value-sets` — eval-13-shipping-partial-applicability

Grader said: _Non-UK is consolidated, but UK 50.00 and 200.00 are separate rows with the same 0.00 result_

- Output: `eval-13-shipping-partial-applicability/outputs/`
- Narration: `eval-13-shipping-partial-applicability/narration.md`
- Raw transcript: `eval-13-shipping-partial-applicability/conversation.jsonl` (gitignored, trimmed each cycle — mine it now)
- Cause (from artefact): 

## LOST `no-duplicate-rows-within-a-table` — eval-13-shipping-partial-applicability

Grader said: _Standard: PASS. Express: FAIL, 200.00 UK row repeats the free tier shown at 50.00. Overnight: FAIL, UK and Ireland rows both 14.99._

- Output: `eval-13-shipping-partial-applicability/outputs/`
- Narration: `eval-13-shipping-partial-applicability/narration.md`
- Raw transcript: `eval-13-shipping-partial-applicability/conversation.jsonl` (gitignored, trimmed each cycle — mine it now)
- Cause (from artefact): 
