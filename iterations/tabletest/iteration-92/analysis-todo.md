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

**11 assertion verdicts moved.**

These are deltas, not attributions. Before explaining any of them, read the generated
output for that eval and its narration — a grader justification can name the right
assertion and still name the wrong cause, and graders do misfire outright. Fill in the
cause line from the artefact, not from the justification.

Do not start the next iteration until every line below has a cause.

## LOST `2.1-decomposition-concern-separation` — eval-15-reis-discount

Grader said: _Tier table mixes CHILD row with ladder: "Child with no history | CHILD | {0, 4, 39} | 20" alongside count→percent rows_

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

Grader said: _"Fifth ticket | {ADULT, SENIOR} | {4, 8} | 5" — each tier is one row with a value set_

- Output: `eval-15-reis-discount/outputs/`
- Narration: `eval-15-reis-discount/narration.md`
- Raw transcript: `eval-15-reis-discount/conversation.jsonl` (gitignored, trimmed each cycle — mine it now)
- Cause (from artefact): 

## WON `2.9-correctness-value-set-tier-semantics` — eval-15-reis-discount

Grader said: _"Fifth ticket | {4, 8} | 5", "Tenth ticket | {9, 13} | 10" — each set maps to the same discount_

- Output: `eval-15-reis-discount/outputs/`
- Narration: `eval-15-reis-discount/narration.md`
- Raw transcript: `eval-15-reis-discount/conversation.jsonl` (gitignored, trimmed each cycle — mine it now)
- Cause (from artefact): 

## LOST `concerns-decomposed` — eval-15-reis-discount

Grader said: _Table 1 covers scheme and ladder together (Child row + adult tiers); table 2 covers counting and aggregation_

- Output: `eval-15-reis-discount/outputs/`
- Narration: `eval-15-reis-discount/narration.md`
- Raw transcript: `eval-15-reis-discount/conversation.jsonl` (gitignored, trimmed each cycle — mine it now)
- Cause (from artefact): 

## WON `held-constants-declared` — eval-15-reis-discount

Grader said: _The default category, type and zone are declared in the @Description; NOW is the clock and is stated as "measured back from the moment of the new purchase"._

- Output: `eval-15-reis-discount/outputs/`
- Narration: `eval-15-reis-discount/narration.md`
- Raw transcript: `eval-15-reis-discount/conversation.jsonl` (gitignored, trimmed each cycle — mine it now)
- Cause (from artefact): 

## LOST `new-purchase-inclusion-published` — eval-15-reis-discount

Grader said: _Count table yields prior purchases ("No history ... 0"); ladder column "Single Tickets Last 30 Days" maps 4 → 5%, description says "ticket five ... finds four earlier tickets"; same column name implies the same quantity but the +1 is hidden in the ladder_

- Output: `eval-15-reis-discount/outputs/`
- Narration: `eval-15-reis-discount/narration.md`
- Raw transcript: `eval-15-reis-discount/conversation.jsonl` (gitignored, trimmed each cycle — mine it now)
- Cause (from artefact): 

## WON `rule-falsifiable-by-a-row` — eval-15-reis-discount

Grader said: _setsDiscount...: Discount PASS (varies 0-40). countsSingleTickets...: Counted Tickets PASS (0,1,0,3,1,2). Not copies of inputs._

- Output: `eval-15-reis-discount/outputs/`
- Narration: `eval-15-reis-discount/narration.md`
- Raw transcript: `eval-15-reis-discount/conversation.jsonl` (gitignored, trimmed each cycle — mine it now)
- Cause (from artefact): 

## LOST `rule-traceable-to-requirement` — eval-15-reis-discount

Grader said: _Child with no history | CHILD | {0, 4, 39} | 20; 'Child and senior purchases ... | 2'_

- Output: `eval-15-reis-discount/outputs/`
- Narration: `eval-15-reis-discount/narration.md`
- Raw transcript: `eval-15-reis-discount/conversation.jsonl` (gitignored, trimmed each cycle — mine it now)
- Cause (from artefact): 

## LOST `scheme-derived-once` — eval-15-reis-discount

Grader said: _Category→scheme in the ladder table only; count table's category handling is via a converter default and a 'Child and senior purchases' row, re-deriving countability_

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
