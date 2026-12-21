# Analysis to-do — tabletest variant=next, iteration 6

Compared against **official (iterations 92, 91, 90, 89, 88, 87, 86, 85, 84, 83, 82, 81, 80, 79, 78, 77, 76, 75, 74, 73, 72, 71, 70, 69, 68, 67, 66, 65, 64, 63, 62, 61, 60, 59, 58, 57, 56, 55, 54, 53, 52, 51, 50, 49, 48, 47, 46, 45, 44, 43, 42, 41, 40 merged)**, grading claude-sonnet-5-5/default.

**3 of 3 evals comparable.**

**8 assertion verdicts moved.**

These are deltas, not attributions. Before explaining any of them, read the generated
output for that eval and its narration — a grader justification can name the right
assertion and still name the wrong cause, and graders do misfire outright. Fill in the
cause line from the artefact, not from the justification.

Do not start the next iteration until every line below has a cause.

## WON `concerns-decomposed` — eval-18-convert-from-code

Grader said: _Separate methods for renewal auto-approval, rejection, and premium; each is focused_

- Output: `eval-18-convert-from-code/outputs/`
- Narration: `eval-18-convert-from-code/narration.md`
- Raw transcript: `eval-18-convert-from-code/conversation.jsonl` (gitignored, trimmed each cycle — mine it now)
- Cause (from artefact): Generation variance. The same three tables as iteration-92 (auto-approval, rejection, premium); the third is now titled for the senior age alone. Eval-18 moves 6 slots between identical runs. No edit of the batch is named.

## WON `no-duplicate-rows-within-a-table` — eval-18-convert-from-code

Grader said: _autoApprovesRenewalWithoutClaims PASS; rejectsApplicationPastMaximumRiskScore PASS; chargesSeniorPremiumFromSeniorAge PASS (0/1/2 runs, 64 boundary)_

- Output: `eval-18-convert-from-code/outputs/`
- Narration: `eval-18-convert-from-code/narration.md`
- Raw transcript: `eval-18-convert-from-code/conversation.jsonl` (gitignored, trimmed each cycle — mine it now)
- Cause (from artefact): Real difference in the output, not an edit. The rejection table has 2 rows (age 9 and 10 at 5 claims); iteration-92 had a third row 'Senior past the threshold' that repeated the rejection. Generation variance.

## LOST `rule-statable-from-table` — eval-18-convert-from-code

Grader said: _autoApprovesRenewalWithoutClaims: PASS; rejectsApplicationPastMaximumRiskScore: FAIL (age 9 vs 10 at 5 claims; risk formula unpublished); chargesSeniorPremiumFromSeniorAge: PASS_

- Output: `eval-18-convert-from-code/outputs/`
- Narration: `eval-18-convert-from-code/narration.md`
- Raw transcript: `eval-18-convert-from-code/conversation.jsonl` (gitignored, trimmed each cycle — mine it now)
- Cause (from artefact): Real difference in the output. The description of the rejection table no longer states the score formula (iteration-92: 'one claim adds 15 points, ten years of age add 1'), so the reader cannot derive why age 10 passes 75. No edit of the batch touches this; generation variance on a 6-slot eval.

## WON `description-no-irrelevant-information` — eval-22-event-registration-tt

Grader said: _Validation desc: "Registration date and group size are held at a valid early-bird single registration."; pricing: "Name and email are valid..."_

- Output: `eval-22-event-registration-tt/outputs/`
- Narration: `eval-22-event-registration-tt/narration.md`
- Raw transcript: `eval-22-event-registration-tt/conversation.jsonl` (gitignored, trimmed each cycle — mine it now)
- Cause (from artefact): Grader noise. Both descriptions hold the same kind of sentence ('Registration date and group size are held at ...', 'Name and email are valid ...'); the grader quotes it as the fault in iteration-92 and as the pass here.

## WON `no-duplicate-rows-within-a-table` — eval-22-event-registration-tt

Grader said: _Validation: 'Name absent' and 'Name empty or blank' plus 'Optional details empty' are distinct; pricing 5 rows each distinct. Validation PASS, pricing PASS_

- Output: `eval-22-event-registration-tt/outputs/`
- Narration: `eval-22-event-registration-tt/narration.md`
- Raw transcript: `eval-22-event-registration-tt/conversation.jsonl` (gitignored, trimmed each cycle — mine it now)
- Cause (from artefact): Real difference in the output. The validation table has 8 rows against 11 (one row for the optional details, not four) and the pricing table 5 against 7 (no 'Long before the cutoff'). Not a target of the batch; one draw.

## WON `scenario-names-describe-conditions` — eval-22-event-registration-tt

Grader said: _'After cutoff, just under group size' beside date 2025-03-01 (on cutoff) is misleading, but names don't repeat expectation cells; 'Complete details' fine_

- Output: `eval-22-event-registration-tt/outputs/`
- Narration: `eval-22-event-registration-tt/narration.md`
- Raw transcript: `eval-22-event-registration-tt/conversation.jsonl` (gitignored, trimmed each cycle — mine it now)
- Cause (from artefact): Real, target of hoist § 2. Every name is a condition ('On the cutoff day, single', 'After cutoff, at group size'); iteration-92 had 'No discount applies' beside a discount of 0. Second win of two variant draws (iteration 5 also won). One name is inexact ('After cutoff' beside the cutoff day itself), which the slot does not judge.

## LOST `factor-legible-in-a-row` — eval-29-shopping-cart-tt

Grader said: _10% cart: "No coupon" 45.00 vs "10% off cart" 40.50, same inputs, shows it. Per-unit $3 off Widget (3 units → 46.00) has no unit row or one-input pair._

- Output: `eval-29-shopping-cart-tt/outputs/`
- Narration: `eval-29-shopping-cart-tt/narration.md`
- Raw transcript: `eval-29-shopping-cart-tt/conversation.jsonl` (gitignored, trimmed each cycle — mine it now)
- Cause (from artefact): Real difference in the output. The product coupon row has 3 Widgets (46.00) and no row has the same cart without the coupon, so the 3.00 for each unit is not legible from a pair. Iteration-92 kept one cart for all coupon rows. Row choice, not an edit of the batch.

## WON `scenario-names-describe-conditions` — eval-29-shopping-cart-tt

Grader said: _Names like 'Expired code, one active', 'Stock one unit short', 'Product not in catalogue' describe input situations, not result cells_

- Output: `eval-29-shopping-cart-tt/outputs/`
- Narration: `eval-29-shopping-cart-tt/narration.md`
- Raw transcript: `eval-29-shopping-cart-tt/conversation.jsonl` (gitignored, trimmed each cycle — mine it now)
- Cause (from artefact): Real. No name holds a word of its expectation cells; iteration-92 had 'Percentage coupon takes everything' beside 0.00 and 'Active coupon is kept'. Draw 1 (iteration 5) failed on one name, so this slot is 1 of 2 on the variant. Not a gate.
