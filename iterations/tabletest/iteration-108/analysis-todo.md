# Analysis to-do — tabletest, iteration 108

Compared against **iteration 107**, grading claude-sonnet-5-5/default.

## ⚠️ Partial comparison

**3 of 4 evals comparable.** The rest were excluded from them:

- `eval-14-weekly-pay` — definition changed since the baseline; the two verdicts are not commensurable

**16 assertion verdicts moved. 5 have a stable prior; 11 move on their own and are not read.**

These are deltas, not attributions. Before explaining any of them, read the generated
output for that eval and its narration — a grader justification can name the right
assertion and still name the wrong cause, and graders do misfire outright. Fill in the
cause line from the artefact, not from the justification.

Do not start the next iteration until every line below has a cause. A slot whose prior
holds both P and F, or one draw, has its cause filled in: "Moves on its own; not read."
(AGENTS.md, Analysing a variant outcome).

## LOST `2.16-no-duplicate-tier-mapping` — eval-15-reis-discount

Grader said: _Only ReisLadderTest enumerates tiers; calculator table has just 0 and 5 sample rows_

- Output: `eval-15-reis-discount/outputs/`
- Narration: `eval-15-reis-discount/narration.md`
- Raw transcript: `eval-15-reis-discount/conversation.jsonl` (gitignored, trimmed each cycle — mine it now)
- Prior: PPFFPPP
- Cause (from artefact): Moves on its own; not read.

## LOST `2.21-readability-relative-time` — eval-15-reis-discount

Grader said: _no rolling-window table to read_

- Output: `eval-15-reis-discount/outputs/`
- Narration: `eval-15-reis-discount/narration.md`
- Raw transcript: `eval-15-reis-discount/conversation.jsonl` (gitignored, trimmed each cycle — mine it now)
- Prior: PPPFPPP
- Cause (from artefact): Moves on its own; not read.

## LOST `concerns-decomposed` — eval-15-reis-discount

Grader said: _SingleTicketHistoryTest's one method mixes window, ticket type, zone and category countability, with ladder and scheme in other classes_

- Output: `eval-15-reis-discount/outputs/`
- Narration: `eval-15-reis-discount/narration.md`
- Raw transcript: `eval-15-reis-discount/conversation.jsonl` (gitignored, trimmed each cycle — mine it now)
- Prior: PFPFPPF
- Cause (from artefact): Moves on its own; not read.

## LOST `new-purchase-inclusion-published` — eval-15-reis-discount

Grader said: _History table 'Singles In Window?' counts prior (empty→0); ladder 'Ticket Number counts the ticket being bought'; different column names, +1 not bridged_

- Output: `eval-15-reis-discount/outputs/`
- Narration: `eval-15-reis-discount/narration.md`
- Raw transcript: `eval-15-reis-discount/conversation.jsonl` (gitignored, trimmed each cycle — mine it now)
- Prior: PFFPFPP
- Cause (from artefact): Moves on its own; not read.

## LOST `no-table-reproves-another` — eval-15-reis-discount

Grader said: _ReisDiscountCalculatorTest 'Fifth ticket' row with 4 history re-proves ladder 5→5% and counting from the other tables_

- Output: `eval-15-reis-discount/outputs/`
- Narration: `eval-15-reis-discount/narration.md`
- Raw transcript: `eval-15-reis-discount/conversation.jsonl` (gitignored, trimmed each cycle — mine it now)
- Prior: PPPPFPP
- Cause (from artefact): Moves on its own; not read.

## LOST `period-ticket-excluded-from-count` — eval-15-reis-discount

Grader said: _no table decides countability or a count_

- Output: `eval-15-reis-discount/outputs/`
- Narration: `eval-15-reis-discount/narration.md`
- Raw transcript: `eval-15-reis-discount/conversation.jsonl` (gitignored, trimmed each cycle — mine it now)
- Prior: PPPPPPP — stable. Read it if it is a target or a sentinel; otherwise draw the eval once more.
- Cause (from artefact): 

## LOST `zone-independent-counting` — eval-15-reis-discount

Grader said: _no table decides countability or a count_

- Output: `eval-15-reis-discount/outputs/`
- Narration: `eval-15-reis-discount/narration.md`
- Raw transcript: `eval-15-reis-discount/conversation.jsonl` (gitignored, trimmed each cycle — mine it now)
- Prior: FPPPPPP
- Cause (from artefact): Moves on its own; not read.

## WON `concern-not-over-split` — eval-25-convert-from-spock

Grader said: _Three tables, each with distinct inputs; surcharges kept in one table, carrier separate_

- Output: `eval-25-convert-from-spock/outputs/`
- Narration: `eval-25-convert-from-spock/narration.md`
- Raw transcript: `eval-25-convert-from-spock/conversation.jsonl` (gitignored, trimmed each cycle — mine it now)
- Prior: PPF
- Cause (from artefact): Moves on its own; not read.

## LOST `concerns-decomposed` — eval-25-convert-from-spock

Grader said: _Rate table mixes base rate and dimensional-weight row ("Dimensions outweigh the contents"); the description lists base rate and dimensional weight as distinct concerns_

- Output: `eval-25-convert-from-spock/outputs/`
- Narration: `eval-25-convert-from-spock/narration.md`
- Raw transcript: `eval-25-convert-from-spock/conversation.jsonl` (gitignored, trimmed each cycle — mine it now)
- Prior: FFP
- Cause (from artefact): Moves on its own; not read.

## WON `no-duplicate-rows-within-a-table` — eval-25-convert-from-spock

Grader said: _ratesAShipment...: PASS; addsPackageSurcharges...: PASS (8.625/10.50/11.625/15.50/17.50 distinct); chargesTheSameCost...: PASS (one value-set row)_

- Output: `eval-25-convert-from-spock/outputs/`
- Narration: `eval-25-convert-from-spock/narration.md`
- Raw transcript: `eval-25-convert-from-spock/conversation.jsonl` (gitignored, trimmed each cycle — mine it now)
- Prior: FPF
- Cause (from artefact): Moves on its own; not read.

## WON `row-values-traceable-to-requirement` — eval-25-convert-from-spock

Grader said: _All values in domain (0.5-25 kg, dims 20-120, insuredValue 200/500); [120,5,5] oversize; [70,50,10] vs 1.0 kg dimensional. No out-of-range inputs._

- Output: `eval-25-convert-from-spock/outputs/`
- Narration: `eval-25-convert-from-spock/narration.md`
- Raw transcript: `eval-25-convert-from-spock/conversation.jsonl` (gitignored, trimmed each cycle — mine it now)
- Prior: FPF
- Cause (from artefact): Moves on its own; not read.

## WON `assertion-criteria-declared` — eval-30-order-splitting-tt

Grader said: _no body applies an unnamed ordering, subset or normalisation rule_

- Output: `eval-30-order-splitting-tt/outputs/`
- Narration: `eval-30-order-splitting-tt/narration.md`
- Raw transcript: `eval-30-order-splitting-tt/conversation.jsonl` (gitignored, trimmed each cycle — mine it now)
- Prior: PPF
- Cause (from artefact): Moves on its own; not read.

## WON `held-constants-declared` — eval-30-order-splitting-tt

Grader said: _Descriptions: 'Every product is in stock at a single warehouse'; 'one delivery address, one unit of each product'; camera/lens declared_

- Output: `eval-30-order-splitting-tt/outputs/`
- Narration: `eval-30-order-splitting-tt/narration.md`
- Raw transcript: `eval-30-order-splitting-tt/conversation.jsonl` (gitignored, trimmed each cycle — mine it now)
- Prior: FFF — stable. Read it if it is a target or a sentinel; otherwise draw the eval once more.
- Cause (from artefact): 

## LOST `row-kills-a-wrong-implementation` — eval-30-order-splitting-tt

Grader said: _Greedy-pick row exists: 'Largest warehouse is not in the best covering' W3 largest; greedy picks W3 then needs W2 -> {W3,W2} also 2 shipments_

- Output: `eval-30-order-splitting-tt/outputs/`
- Narration: `eval-30-order-splitting-tt/narration.md`
- Raw transcript: `eval-30-order-splitting-tt/conversation.jsonl` (gitignored, trimmed each cycle — mine it now)
- Prior: PPP — stable. Read it if it is a target or a sentinel; otherwise draw the eval once more.
- Cause (from artefact): 

## LOST `rule-traceable-to-requirement` — eval-30-order-splitting-tt

Grader said: _Row 'Pickup at the delivery address' asserts {{kettle},{tent}} though pickup address handling is an invented rule_

- Output: `eval-30-order-splitting-tt/outputs/`
- Narration: `eval-30-order-splitting-tt/narration.md`
- Raw transcript: `eval-30-order-splitting-tt/conversation.jsonl` (gitignored, trimmed each cycle — mine it now)
- Prior: PPP — stable. Read it if it is a target or a sentinel; otherwise draw the eval once more.
- Cause (from artefact): 

## LOST `scenario-names-describe-conditions` — eval-30-order-splitting-tt

Grader said: _'Tie broken in favour of the pair' repeats outcome W3:{camera, lens} pair together in Shipments cell_

- Output: `eval-30-order-splitting-tt/outputs/`
- Narration: `eval-30-order-splitting-tt/narration.md`
- Raw transcript: `eval-30-order-splitting-tt/conversation.jsonl` (gitignored, trimmed each cycle — mine it now)
- Prior: PPP — stable. Read it if it is a target or a sentinel; otherwise draw the eval once more.
- Cause (from artefact): 
