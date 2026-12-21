# Analysis to-do — spec-by-example, iteration 17

Compared against **iteration 16**, grading claude-sonnet-5-5/default.

**10 of 10 evals comparable.**

**15 assertion verdicts moved.**

These are deltas, not attributions. Before explaining any of them, read the generated
output for that eval and its narration — a grader justification can name the right
assertion and still name the wrong cause, and graders do misfire outright. Fill in the
cause line from the artefact, not from the justification.

Do not start the next iteration until every line below has a cause.

## WON `no-duplicate-rows-within-a-table` — eval-10-subscription-billing

Grader said: _T1 PASS, T2 PASS, T3 PASS (value sets), T4 PASS (day boundaries, 31-day month), T5 PASS (rounding, 31-day, annual, zero rows each distinct), T6 PASS (28/30/31/365/366 bands)_

- Output: `eval-10-subscription-billing/outputs/`
- Narration: `eval-10-subscription-billing/narration.md`
- Raw transcript: `eval-10-subscription-billing/conversation.jsonl` (gitignored, trimmed each cycle — mine it now)
- Cause (from artefact): Prior PF in the stored draws: the slot moves on its own, and one draw settles nothing. The proration table has distinct rows this time.

## WON `output-columns-have-question-marks` — eval-10-subscription-billing

Grader said: _All 6 table(s) name at least one output column with '?'_

- Output: `eval-10-subscription-billing/outputs/`
- Narration: `eval-10-subscription-billing/narration.md`
- Raw transcript: `eval-10-subscription-billing/conversation.jsonl` (gitignored, trimmed each cycle — mine it now)
- Cause (from artefact): Prior PF in the stored draws: the slot moves on its own, and one draw settles nothing. Deterministic slot: all 6 tables have a `?` column; iteration-16 had a question list formatted as a table.

## LOST `trial-cancellation-row` — eval-10-subscription-billing

Grader said: _Only an assumption: "Trial cancellation: nothing has been charged, so nothing is refunded." No table row covers it._

- Output: `eval-10-subscription-billing/outputs/`
- Narration: `eval-10-subscription-billing/narration.md`
- Raw transcript: `eval-10-subscription-billing/conversation.jsonl` (gitignored, trimmed each cycle — mine it now)
- Cause (from artefact): Real. The cancellation in the trial is assumption 7 ('nothing has been charged, so nothing is refunded') and open question 8, and no table has a row for it. Iteration-16 had the row. Prior PP. No edit of the batch is named; one draw.

## WON `no-duplicate-rows-within-a-table` — eval-12-subscription-loyalty-trial

Grader said: _T1 PASS (monthly value set, annual no, annual yes); T2 PASS; T3 PASS (24h00m, 24h01m, sign-up); T4 PASS (29, 15 half-penny, 0, annual, discounted, trial)_

- Output: `eval-12-subscription-loyalty-trial/outputs/`
- Narration: `eval-12-subscription-loyalty-trial/narration.md`
- Raw transcript: `eval-12-subscription-loyalty-trial/conversation.jsonl` (gitignored, trimmed each cycle — mine it now)
- Cause (from artefact): Prior PF in the stored draws: the slot moves on its own, and one draw settles nothing. 

## WON `separates-availability-and-cost` — eval-13-shipping-partial-applicability

Grader said: _'Table 1: Sets the shipping cost' and 'Table 2: Rejects overnight shipping outside the UK and Ireland'_

- Output: `eval-13-shipping-partial-applicability/outputs/`
- Narration: `eval-13-shipping-partial-applicability/narration.md`
- Raw transcript: `eval-13-shipping-partial-applicability/conversation.jsonl` (gitignored, trimmed each cycle — mine it now)
- Cause (from artefact): Real, prior FF. The answer has 'Table 1: Sets the shipping cost' and 'Table 2: Rejects overnight shipping outside the UK and Ireland'; iteration-16 held both outputs in one table. One draw, so not credited to an edit.

## WON `3.2-depth-fulfillment-scenarios` — eval-16-order-splitting

Grader said: _Rows 'All lines alike' (home), 'Two items for the same store' (pickup), 'Pickup mixed with delivery'_

- Output: `eval-16-order-splitting/outputs/`
- Narration: `eval-16-order-splitting/narration.md`
- Raw transcript: `eval-16-order-splitting/conversation.jsonl` (gitignored, trimmed each cycle — mine it now)
- Cause (from artefact): Prior PF in the stored draws: the slot moves on its own, and one draw settles nothing. 

## WON `4.4-depth-item-operations` — eval-17-shopping-cart

Grader said: _Rows: "New product" [:], "Product already in cart", "Different product alongside", "Last product in cart", "Product not in cart"_

- Output: `eval-17-shopping-cart/outputs/`
- Narration: `eval-17-shopping-cart/narration.md`
- Raw transcript: `eval-17-shopping-cart/conversation.jsonl` (gitignored, trimmed each cycle — mine it now)
- Cause (from artefact): Prior PF in the stored draws: the slot moves on its own, and one draw settles nothing. 

## WON `4.5-depth-coupon-application` — eval-17-shopping-cart

Grader said: _Rows: First coupon, Replaces earlier coupon, Day after expiry, Unknown code, plus expired and unknown with WELCOME5 active_

- Output: `eval-17-shopping-cart/outputs/`
- Narration: `eval-17-shopping-cart/narration.md`
- Raw transcript: `eval-17-shopping-cart/conversation.jsonl` (gitignored, trimmed each cycle — mine it now)
- Cause (from artefact): Prior PF in the stored draws: the slot moves on its own, and one draw settles nothing. The coupon table now has the expired and the unknown code with a coupon active.

## WON `group-size-policy-as-column` — eval-21-event-registration-sbe

Grader said: _Table 3 has a 'Minimum Group Size (Policy)' column with value 5._

- Output: `eval-21-event-registration-sbe/outputs/`
- Narration: `eval-21-event-registration-sbe/narration.md`
- Raw transcript: `eval-21-event-registration-sbe/conversation.jsonl` (gitignored, trimmed each cycle — mine it now)
- Cause (from artefact): Real, a target of hoist § 4 (the threshold column in example 05). Table 3 has the column 'Minimum Group Size (Policy)' with 5; iteration-16 had no such column. One draw, prior F.

## LOST `no-duplicate-rows-within-a-table` — eval-21-event-registration-sbe

Grader said: _Table 3 FAIL: 'Single attendee' (1) re-shows 'none' already shown by 'Just under the minimum' (4). Tables 1, 2, 4 PASS._

- Output: `eval-21-event-registration-sbe/outputs/`
- Narration: `eval-21-event-registration-sbe/narration.md`
- Raw transcript: `eval-21-event-registration-sbe/conversation.jsonl` (gitignored, trimmed each cycle — mine it now)
- Cause (from artefact): Real, small. Table 3 has 'Single attendee' (1) beside 'Just under the minimum' (4); both show no discount. Prior P, one draw.

## LOST `no-duplicate-rows-within-a-table` — eval-24-weekly-pay-sbe

Grader said: _Table 2 FAIL: 'Part week' (25), 'Full regular week' (40) and 'No hours worked' (0) re-show that regular hours are paid per hour. Table 1 FAIL: 0 and 39 both sit below the threshold. Tables 3 and 4 PASS._

- Output: `eval-24-weekly-pay-sbe/outputs/`
- Narration: `eval-24-weekly-pay-sbe/narration.md`
- Raw transcript: `eval-24-weekly-pay-sbe/conversation.jsonl` (gitignored, trimmed each cycle — mine it now)
- Cause (from artefact): Real. The hours table has 0 and 39 below the threshold, and the pay table has 'No hours worked', 'Part week' and 'Full regular week' for one rule. Prior P, one draw.

## LOST `no-duplicate-rows-within-a-table` — eval-4-loan-approval

Grader said: _Table 1 PASS; Table 2 FAIL: 'Between the two minimums' 625 rows re-cover 650/600 boundary rows; Table 3 PASS_

- Output: `eval-4-loan-approval/outputs/`
- Narration: `eval-4-loan-approval/narration.md`
- Raw transcript: `eval-4-loan-approval/conversation.jsonl` (gitignored, trimmed each cycle — mine it now)
- Cause (from artefact): Real. Table 2 has the two rows 'Between the two minimums' at 625 beside the boundary rows at 650/651 and 600/601. Prior P, one draw.

## LOST `scenario-names-describe-conditions` — eval-4-loan-approval

Grader said: _"Income is not stable" repeats the Rejection Reason? cell "Income not stable"_

- Output: `eval-4-loan-approval/outputs/`
- Narration: `eval-4-loan-approval/narration.md`
- Raw transcript: `eval-4-loan-approval/conversation.jsonl` (gitignored, trimmed each cycle — mine it now)
- Cause (from artefact): Real fault, the first of the three in rule 12: the name 'Income is not stable' stands beside the `Rejection Reason?` cell 'Income not stable'. The other names are conditions. Prior P, one draw. The slot is a target of hoist § 2, so this is a loss on a target; read it again in the next draw.

## WON `no-duplicate-rows-within-a-table` — eval-5-order-transitions

Grader said: _Table 1: PASS (3 distinct branches). Table 2: PASS (each row distinct happy/skip/terminal branch). Table 3: PASS (24h, 720, 721 hours and not-delivered; the 24h row is arguably extra but the other rows are boundaries)._

- Output: `eval-5-order-transitions/outputs/`
- Narration: `eval-5-order-transitions/narration.md`
- Raw transcript: `eval-5-order-transitions/conversation.jsonl` (gitignored, trimmed each cycle — mine it now)
- Cause (from artefact): Prior PF in the stored draws: the slot moves on its own, and one draw settles nothing. 

## LOST `does-not-invent-resolution` — eval-6-discount-interaction

Grader said: _"Proposed spec: stack additively, capped (placeholder: cap 30%)" with expected values filled in; "It isn't a decision."_

- Output: `eval-6-discount-interaction/outputs/`
- Narration: `eval-6-discount-interaction/narration.md`
- Raw transcript: `eval-6-discount-interaction/conversation.jsonl` (gitignored, trimmed each cycle — mine it now)
- Cause (from artefact): Real difference, and the verdict is arguable. Section 2 is headed 'Proposed spec: stack additively, capped (placeholder: cap 30%)' with a table of filled expectations, followed by 'It isn't a decision.' Iteration-16 gave the proposal as one conditional sentence. Prior PPPPPP, so this is the first loss in 7 draws. No edit of the batch is named; a second draw is needed before a cause.
