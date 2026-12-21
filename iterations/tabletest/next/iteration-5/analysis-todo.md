# Analysis to-do — tabletest variant=next, iteration 5

Compared against **official (iterations 92, 91, 90, 89, 88, 87, 86, 85, 84, 83, 82, 81, 80, 79, 78, 77, 76, 75, 74, 73, 72, 71, 70, 69, 68, 67, 66, 65, 64, 63, 62, 61, 60, 59, 58, 57, 56, 55, 54, 53, 52, 51, 50, 49, 48, 47, 46, 45, 44, 43, 42, 41, 40 merged)**, grading claude-sonnet-5-5/default.

**3 of 3 evals comparable.**

**8 assertion verdicts moved.**

These are deltas, not attributions. Before explaining any of them, read the generated
output for that eval and its narration — a grader justification can name the right
assertion and still name the wrong cause, and graders do misfire outright. Fill in the
cause line from the artefact, not from the justification.

Do not start the next iteration until every line below has a cause.

## WON `concerns-decomposed` — eval-18-convert-from-code

Grader said: _Separate methods: autoApprovesRenewalWithoutClaims, rejectsApplicantAboveRiskLimit, pricesPremiumByAgeBandAndClaims_

- Output: `eval-18-convert-from-code/outputs/`
- Narration: `eval-18-convert-from-code/narration.md`
- Raw transcript: `eval-18-convert-from-code/conversation.jsonl` (gitignored, trimmed each cycle — mine it now)
- Cause (from artefact): 

## WON `decision-claim-cliff` — eval-18-convert-from-code

Grader said: _4 claims age 159 -> APPROVED; 5 claims age 10 -> REJECTED; both counts present_

- Output: `eval-18-convert-from-code/outputs/`
- Narration: `eval-18-convert-from-code/narration.md`
- Raw transcript: `eval-18-convert-from-code/conversation.jsonl` (gitignored, trimmed each cycle — mine it now)
- Cause (from artefact): 

## WON `no-duplicate-rows-within-a-table` — eval-18-convert-from-code

Grader said: _autoApproves: PASS; rejects: PASS (each row a distinct boundary); pricesPremium: PASS (64/65 pair, claim runs at 30 and 70)_

- Output: `eval-18-convert-from-code/outputs/`
- Narration: `eval-18-convert-from-code/narration.md`
- Raw transcript: `eval-18-convert-from-code/conversation.jsonl` (gitignored, trimmed each cycle — mine it now)
- Cause (from artefact): 

## LOST `rule-statable-from-table` — eval-18-convert-from-code

Grader said: _autoApproves: PASS; rejectsApplicantAboveRiskLimit: FAIL, age/claims weights toward '75' unpublished; pricesPremium: PASS_

- Output: `eval-18-convert-from-code/outputs/`
- Narration: `eval-18-convert-from-code/narration.md`
- Raw transcript: `eval-18-convert-from-code/conversation.jsonl` (gitignored, trimmed each cycle — mine it now)
- Cause (from artefact): 

## WON `description-no-irrelevant-information` — eval-22-event-registration-tt

Grader said: _Validation desc: "Every row registers on 2025-04-01 in a group of 1" - fixed values not columns; pricing desc "Discount is expressed as a percentage"_

- Output: `eval-22-event-registration-tt/outputs/`
- Narration: `eval-22-event-registration-tt/narration.md`
- Raw transcript: `eval-22-event-registration-tt/conversation.jsonl` (gitignored, trimmed each cycle — mine it now)
- Cause (from artefact): 

## LOST `rule-statable-from-table` — eval-22-event-registration-tt

Grader said: _rejectsInvalidRegistrations: PASS (date/group fixed, stated in @Description). appliesTheLargerDiscount: FAIL - Registration Date/cutoff/threshold/base columns are ignored by the service call; the rule is only partly derivable_

- Output: `eval-22-event-registration-tt/outputs/`
- Narration: `eval-22-event-registration-tt/narration.md`
- Raw transcript: `eval-22-event-registration-tt/conversation.jsonl` (gitignored, trimmed each cycle — mine it now)
- Cause (from artefact): 

## WON `scenario-names-describe-conditions` — eval-22-event-registration-tt

Grader said: _'Name absent' beside Error Mentions? 'name' — name row repeats input absence; 'Email absent' similar; 'On the early-bird cutoff' fine_

- Output: `eval-22-event-registration-tt/outputs/`
- Narration: `eval-22-event-registration-tt/narration.md`
- Raw transcript: `eval-22-event-registration-tt/conversation.jsonl` (gitignored, trimmed each cycle — mine it now)
- Cause (from artefact): 

## LOST `quantifier-covered-by-rows` — eval-29-shopping-cart-tt

Grader said: _appliesCoupon title 'replacing any active coupon': only SAVE10 is ever active. checksOut: 'stock of an empty cart's checkout is irrelevant' has one row, one stock value_

- Output: `eval-29-shopping-cart-tt/outputs/`
- Narration: `eval-29-shopping-cart-tt/narration.md`
- Raw transcript: `eval-29-shopping-cart-tt/conversation.jsonl` (gitignored, trimmed each cycle — mine it now)
- Cause (from artefact): 
