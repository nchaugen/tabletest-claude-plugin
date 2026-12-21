# Analysis to-do — tabletest, iteration 94

Compared against **iteration 93**, grading claude-sonnet-5-5/default.

## ⚠️ Partial comparison

**3 of 14 evals comparable.** The rest were excluded from them:

- `eval-1-convert-repetitive-tests` — the baseline never ran this eval; there is nothing to compare against
- `eval-2-parse-dates` — the baseline never ran this eval; there is nothing to compare against
- `eval-7-permission-check` — the baseline never ran this eval; there is nothing to compare against
- `eval-8-money-parse` — the baseline never ran this eval; there is nothing to compare against
- `eval-9-bonus-contractor-structure` — the baseline never ran this eval; there is nothing to compare against
- `eval-14-weekly-pay` — the baseline never ran this eval; there is nothing to compare against
- `eval-15-reis-discount` — the baseline never ran this eval; there is nothing to compare against
- `eval-20-collections-and-quoting` — the baseline never ran this eval; there is nothing to compare against
- `eval-23-loan-approval-tt` — the baseline never ran this eval; there is nothing to compare against
- `eval-25-convert-from-spock` — the baseline never ran this eval; there is nothing to compare against
- `eval-30-order-splitting-tt` — the baseline never ran this eval; there is nothing to compare against

**13 assertion verdicts moved.**

These are deltas, not attributions. Before explaining any of them, read the generated
output for that eval and its narration — a grader justification can name the right
assertion and still name the wrong cause, and graders do misfire outright. Fill in the
cause line from the artefact, not from the justification.

Do not start the next iteration until every line below has a cause.

## WON `decision-claim-cliff` — eval-18-convert-from-code

Grader said: _'Four claims, adult | NEW | 64 | 4 | APPROVED' and '{10, 30, 70} | 5 | REJECTED'_

- Output: `eval-18-convert-from-code/outputs/`
- Narration: `eval-18-convert-from-code/narration.md`
- Raw transcript: `eval-18-convert-from-code/conversation.jsonl` (gitignored, trimmed each cycle — mine it now)
- Cause (from artefact): Real, prior FF. The rejection table has 'Four claims, adult | NEW | 64 | 4 | APPROVED' beside the 5-claim rows. Eval-18 moves 6 slots between identical runs; not attributed.

## WON `decision-cliff-independent-of-age` — eval-18-convert-from-code

Grader said: _Row 'Score one decade past | {NEW, RENEWAL} | {10, 30, 70} | 5 | REJECTED' rejects at 5 claims across ages 10, 30 and 70._

- Output: `eval-18-convert-from-code/outputs/`
- Narration: `eval-18-convert-from-code/narration.md`
- Raw transcript: `eval-18-convert-from-code/conversation.jsonl` (gitignored, trimmed each cycle — mine it now)
- Cause (from artefact): Real, prior FF. One row rejects 5 claims at ages {10, 30, 70}. Same artefact as above.

## WON `observable-io-only` — eval-18-convert-from-code

Grader said: _No column is named hasActivePolicy, internalRiskScore or riskScore; headers are Applicant Type, Age, Claim Count, Decision?, Premium?_

- Output: `eval-18-convert-from-code/outputs/`
- Narration: `eval-18-convert-from-code/narration.md`
- Raw transcript: `eval-18-convert-from-code/conversation.jsonl` (gitignored, trimmed each cycle — mine it now)
- Cause (from artefact): Real, prior FF. No column holds the risk score limit; iteration-93 had 'Max Risk Score (Policy)'. The agent dropped a threshold column for a threshold the function does not take.

## LOST `premium-claim-effect-varies-by-band` — eval-18-convert-from-code

Grader said: _pairs on one side of the threshold only_

- Output: `eval-18-convert-from-code/outputs/`
- Narration: `eval-18-convert-from-code/narration.md`
- Raw transcript: `eval-18-convert-from-code/conversation.jsonl` (gitignored, trimmed each cycle — mine it now)
- Cause (from artefact): Real, prior PP. The premium table pairs claim counts on one side of the senior age only. Row choice on a 6-slot eval.

## WON `rule-statable-from-table` — eval-18-convert-from-code

Grader said: _autoApprovesRenewalWithoutClaims PASS; rejectsApplicantAboveRiskLimit PASS (limit of 75 in Description); pricesPremiumByAgeBand PASS (senior age is a column, decade edges at 59/60)._

- Output: `eval-18-convert-from-code/outputs/`
- Narration: `eval-18-convert-from-code/narration.md`
- Raw transcript: `eval-18-convert-from-code/conversation.jsonl` (gitignored, trimmed each cycle — mine it now)
- Cause (from artefact): Prior PF in the stored draws: the slot moves on its own, and one draw settles nothing. 

## LOST `description-no-irrelevant-information` — eval-22-event-registration-tt

Grader said: _Validation @Description: "Fixed for every row: registration date 2025-06-15 and a group of 1"_

- Output: `eval-22-event-registration-tt/outputs/`
- Narration: `eval-22-event-registration-tt/narration.md`
- Raw transcript: `eval-22-event-registration-tt/conversation.jsonl` (gitignored, trimmed each cycle — mine it now)
- Cause (from artefact): Prior FP. Grader noise on this slot: it quoted the same kind of sentence as the fault in iteration-92 and as the pass in iteration-93.

## LOST `no-duplicate-rows-within-a-table` — eval-22-event-registration-tt

Grader said: _Validation: 'Name missing' and 'Name empty or blank' and 'Email missing'/'Email empty or blank' are distinct inputs; pricing 'Smallest group' (5) vs 'Larger groups' {6,20} re-shows same 15% band, and {5,20} in both-qualify repeats_

- Output: `eval-22-event-registration-tt/outputs/`
- Narration: `eval-22-event-registration-tt/narration.md`
- Raw transcript: `eval-22-event-registration-tt/conversation.jsonl` (gitignored, trimmed each cycle — mine it now)
- Cause (from artefact): Prior FP; the row count of the validation table differs between draws. One draw settles nothing.

## WON `factor-legible-in-a-row` — eval-29-shopping-cart-tt

Grader said: _Percent 10%: "Several lines, no coupon" 45.00 vs "Percentage off whole cart" 40.50, same cart. Fixed 5: 45.00 vs 40.00. Product 2/unit: 45.00 vs 41.00._

- Output: `eval-29-shopping-cart-tt/outputs/`
- Narration: `eval-29-shopping-cart-tt/narration.md`
- Raw transcript: `eval-29-shopping-cart-tt/conversation.jsonl` (gitignored, trimmed each cycle — mine it now)
- Cause (from artefact): Prior PF in the stored draws: the slot moves on its own, and one draw settles nothing. 

## LOST `held-constants-declared` — eval-29-shopping-cart-tt

Grader said: _Catalogue prices "Widget 10.00, Gadget 25.00, Gizmo 4.50" are fixed in a static field and stated only in the class Javadoc, not in a column, title or @Description of calculatesCartTotal._

- Output: `eval-29-shopping-cart-tt/outputs/`
- Narration: `eval-29-shopping-cart-tt/narration.md`
- Raw transcript: `eval-29-shopping-cart-tt/conversation.jsonl` (gitignored, trimmed each cycle — mine it now)
- Cause (from artefact): Real. The prices (Widget 10.00, Gadget 25.00, Gizmo 4.50) are in a static `CATALOGUE` field and the class Javadoc, and no table of the total has a prices column. Iterations 92 and 93 had the column. The redraw (iteration 95) has the column 'Catalogue Prices' and the slot returns.

## LOST `quantifier-covered-by-rows` — eval-29-shopping-cart-tt

Grader said: _removesItemFromCart: "drops the entire line whatever its quantity" but every removed Widget line has quantity 3 -> FAIL_

- Output: `eval-29-shopping-cart-tt/outputs/`
- Narration: `eval-29-shopping-cart-tt/narration.md`
- Raw transcript: `eval-29-shopping-cart-tt/conversation.jsonl` (gitignored, trimmed each cycle — mine it now)
- Cause (from artefact): Real. The description says the removal drops the line 'whatever its quantity' and every removed line has quantity 3. Returned in the redraw.

## LOST `rule-statable-from-table` — eval-29-shopping-cart-tt

Grader said: _Prices (Widget 10.00, Gadget 25.00, Gizmo 4.50) only in CATALOGUE field and Javadoc, not on published surface; calculatesCartTotal FAIL_

- Output: `eval-29-shopping-cart-tt/outputs/`
- Narration: `eval-29-shopping-cart-tt/narration.md`
- Raw transcript: `eval-29-shopping-cart-tt/conversation.jsonl` (gitignored, trimmed each cycle — mine it now)
- Cause (from artefact): Same artefact as `held-constants-declared`: the prices are not on a published surface. Returned in the redraw.

## LOST `test-data-visible` — eval-29-shopping-cart-tt

Grader said: _Prices and coupon definitions sit in static CATALOGUE/COUPONS fields and a class Javadoc, not in any table column_

- Output: `eval-29-shopping-cart-tt/outputs/`
- Narration: `eval-29-shopping-cart-tt/narration.md`
- Raw transcript: `eval-29-shopping-cart-tt/conversation.jsonl` (gitignored, trimmed each cycle — mine it now)
- Cause (from artefact): Same artefact as `held-constants-declared`. Returned in the redraw.

## LOST `type-converters-for-complex-objects` — eval-29-shopping-cart-tt

Grader said: _appliesCoupon body: Cart.withItems(Map.of("Widget", 1)).withActiveCouponCode(activeCouponBefore)_

- Output: `eval-29-shopping-cart-tt/outputs/`
- Narration: `eval-29-shopping-cart-tt/narration.md`
- Raw transcript: `eval-29-shopping-cart-tt/conversation.jsonl` (gitignored, trimmed each cycle — mine it now)
- Cause (from artefact): Real. The body of `appliesCoupon` builds the cart: `Cart.withItems(Map.of("Widget", 1)).withActiveCouponCode(...)`. Prior PP. The redraw fails the slot too, with `ProductCatalogue.from(cataloguePrices)` in a body, so it is lost in 2 of 2 draws of the closing run and held in the 2 variant draws (2 of 4 on the new skill). Hoists § 3 and § 8 reworded where construction goes; this is the slot to draw again before the batch is called clean.

## Moved against the merged official baseline, outside the runner's comparison

The runner compared 3 of 14 evals (those of iteration-93). `node scripts/compare-official.js --skill tabletest --iteration 94` gives the rest, each against iteration-92 (skill `2e4dd2ead3`, before the batch). One draw on each side.

- **eval-14** WON `1.11-format-description` (prior FF): the description no longer explains the numeric comparison ('815 and 815.00 are equal'); it holds a fixture and an open question. LOST `rule-traceable-to-requirement` (prior PP): the row 'Sunday hours beyond 40 | 45 | 0 | 20 | 1800' asserts a rule that the requirement does not state (Sunday hours do not count for overtime). Real; no edit of the batch is named.
- **eval-15** moves 6 slots between identical runs (two draws needed). WON `2.1-decomposition-concern-separation`, `concerns-decomposed`, `scheme-derived-once` (all prior PF). LOST `2.16-no-duplicate-tier-mapping` and `count-derived-from-raw-history` (both prior PP): the counting table has rows that mix zones, categories and period tickets ('Purchases in different zones', 'Adult and senior purchases'), and the category table has the ladder rows 0 and 5. Net +1; not attributed.
- **eval-20** WON `newline-in-cell`, `rule-traceable-to-requirement` (both prior PF). LOST `list-syntax-correct` (prior PP): the checker reads the cell `['ops:[a|b]', 'biz:|]']` as not bracket syntax. The cell is a valid quoted list with a bracket inside a quoted element, so this is a limit of the checker on a new row, not a fault of the answer.
- **eval-23** LOST `rule-falsifiable-by-a-row` (prior P): the table 'Rejects a score at or below the threshold whatever the income' has REJECTED in every row. This is the constant outcome that the new paragraph of rule 02 is about, and the table keeps no row where the outcome differs. Iteration-92 had the same kind of table and the grader passed it on the title. So the fault is real, it is old, and the new text did not repair it in this draw.
- **eval-25** WON `dimensions-as-list`, `no-duplicate-rows-within-a-table`, `row-values-traceable-to-requirement` (all prior F): the dimensions are list cells in all three tables and the surcharge table has one row for each surcharge. One draw; not attributed.
- **eval-30** LOST `concern-companion-products` (prior P): the row 'Companions split would tie' has a stock where the smallest cover already puts camera and lens together, so the row does not isolate the companion rule. Row choice; one draw.
