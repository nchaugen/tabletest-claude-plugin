# Analysis to-do — tabletest, iteration 92

Compared against **iteration 91**, grading claude-sonnet-5-5/default.

> ⚠️ **The baseline was graded under a different regime** (claude-sonnet-5/default vs claude-sonnet-5-5/default).
> A comparison is void across a change of grading regime — re-baseline rather than interpret this.

## ⚠️ Partial comparison

**1 of 14 evals comparable.** The rest were excluded from them:

- `eval-1-convert-repetitive-tests` — the baseline never ran this eval; there is nothing to compare against
- `eval-2-parse-dates` — the baseline never ran this eval; there is nothing to compare against
- `eval-7-permission-check` — the baseline never ran this eval; there is nothing to compare against
- `eval-8-money-parse` — the baseline never ran this eval; there is nothing to compare against
- `eval-9-bonus-contractor-structure` — the baseline never ran this eval; there is nothing to compare against
- `eval-14-weekly-pay` — the baseline never ran this eval; there is nothing to compare against
- `eval-18-convert-from-code` — the baseline never ran this eval; there is nothing to compare against
- `eval-20-collections-and-quoting` — the baseline never ran this eval; there is nothing to compare against
- `eval-22-event-registration-tt` — the baseline never ran this eval; there is nothing to compare against
- `eval-23-loan-approval-tt` — the baseline never ran this eval; there is nothing to compare against
- `eval-25-convert-from-spock` — the baseline never ran this eval; there is nothing to compare against
- `eval-29-shopping-cart-tt` — the baseline never ran this eval; there is nothing to compare against
- `eval-30-order-splitting-tt` — the baseline never ran this eval; there is nothing to compare against

**10 assertion verdicts moved.**

These are deltas, not attributions. Before explaining any of them, read the generated
output for that eval and its narration — a grader justification can name the right
assertion and still name the wrong cause, and graders do misfire outright. Fill in the
cause line from the artefact, not from the justification.

Do not start the next iteration until every line below has a cause.

## LOST `2.1-decomposition-concern-separation` — eval-15-reis-discount

Grader said: _Ladder table mixes category and percentages: "Child with no history | CHILD | {0, 4, 39} | 20" alongside ladder rows_

- Output: `eval-15-reis-discount/outputs/`
- Narration: `eval-15-reis-discount/narration.md`
- Raw transcript: `eval-15-reis-discount/conversation.jsonl` (gitignored, trimmed each cycle — mine it now)
- Cause (from artefact): 

## WON `2.15-ticket-count-uses-value-sets` — eval-15-reis-discount

Grader said: _9 of 9 rungs group counts in a value set_

- Output: `eval-15-reis-discount/outputs/`
- Narration: `eval-15-reis-discount/narration.md`
- Raw transcript: `eval-15-reis-discount/conversation.jsonl` (gitignored, trimmed each cycle — mine it now)
- Cause (from artefact): 

## WON `2.20-readability-one-row-per-tier` — eval-15-reis-discount

Grader said: _Ladder rows such as "Fifth ticket | {ADULT, SENIOR} | {4, 8} | 5" put one tier in one row with a value set._

- Output: `eval-15-reis-discount/outputs/`
- Narration: `eval-15-reis-discount/narration.md`
- Raw transcript: `eval-15-reis-discount/conversation.jsonl` (gitignored, trimmed each cycle — mine it now)
- Cause (from artefact): 

## WON `2.9-correctness-value-set-tier-semantics` — eval-15-reis-discount

Grader said: _Sets like {4, 8} -> 5, {9, 13} -> 10 each within a single tier_

- Output: `eval-15-reis-discount/outputs/`
- Narration: `eval-15-reis-discount/narration.md`
- Raw transcript: `eval-15-reis-discount/conversation.jsonl` (gitignored, trimmed each cycle — mine it now)
- Cause (from artefact): 

## LOST `concerns-decomposed` — eval-15-reis-discount

Grader said: _forTraveler table mixes scheme selection (child flat 20%) with the ladder in one method; scheme and ladder are separate dimensions._

- Output: `eval-15-reis-discount/outputs/`
- Narration: `eval-15-reis-discount/narration.md`
- Raw transcript: `eval-15-reis-discount/conversation.jsonl` (gitignored, trimmed each cycle — mine it now)
- Cause (from artefact): 

## WON `held-constants-declared` — eval-15-reis-discount

Grader said: _The Description states the default adult/single/ZONE_1 and that Hours Ago is measured back from the new purchase; the +1 is declared as an assumption._

- Output: `eval-15-reis-discount/outputs/`
- Narration: `eval-15-reis-discount/narration.md`
- Raw transcript: `eval-15-reis-discount/conversation.jsonl` (gitignored, trimmed each cycle — mine it now)
- Cause (from artefact): 

## LOST `new-purchase-inclusion-published` — eval-15-reis-discount

Grader said: _Count table yields prior count (empty->0) named "Counted Tickets"; ladder column "Single Tickets Last 30 Days" 4->5%; different names, not same quantity_

- Output: `eval-15-reis-discount/outputs/`
- Narration: `eval-15-reis-discount/narration.md`
- Raw transcript: `eval-15-reis-discount/conversation.jsonl` (gitignored, trimmed each cycle — mine it now)
- Cause (from artefact): 

## WON `rule-falsifiable-by-a-row` — eval-15-reis-discount

Grader said: _setsDiscountFromCategoryAndRecentTickets: Discount (%)? varies, not copied from inputs, PASS. countsSingleTicketsBoughtForOneself: Counted Tickets? varies (0,1,3,1,2), PASS._

- Output: `eval-15-reis-discount/outputs/`
- Narration: `eval-15-reis-discount/narration.md`
- Raw transcript: `eval-15-reis-discount/conversation.jsonl` (gitignored, trimmed each cycle — mine it now)
- Cause (from artefact): 

## LOST `rule-statable-from-table` — eval-15-reis-discount

Grader said: _countsSingleTicketsBoughtForOneself: the 30-day window, the defaults (adult, SINGLE, ZONE_1) and the NOW reference are in the @Description, but the +1 for the new purchase is only partly visible; the converter default is described. Child row counts unclear._

- Output: `eval-15-reis-discount/outputs/`
- Narration: `eval-15-reis-discount/narration.md`
- Raw transcript: `eval-15-reis-discount/conversation.jsonl` (gitignored, trimmed each cycle — mine it now)
- Cause (from artefact): 

## WON `zone-independent-counting` — eval-15-reis-discount

Grader said: _countsSingleTicketsBoughtForOneself: zones 1, 2, 3 in its rows_

- Output: `eval-15-reis-discount/outputs/`
- Narration: `eval-15-reis-discount/narration.md`
- Raw transcript: `eval-15-reis-discount/conversation.jsonl` (gitignored, trimmed each cycle — mine it now)
- Cause (from artefact): 
