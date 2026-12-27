# Analysis to-do — tabletest variant=next, iteration 10

Compared against **official (iterations 101, 100, 97, 96, 95, 94, 93, 92, 91, 90, 89, 88, 87, 86, 85, 84, 83, 82, 81, 80, 79, 78, 77, 76, 75, 74, 73, 72, 71, 70, 69, 68, 67, 66, 65, 64, 63, 62, 61, 60, 59, 58, 57, 56, 55, 54, 53, 52, 51, 50, 49, 48, 47, 46, 45, 44, 43, 42, 41, 40 merged)**, grading claude-sonnet-5-5/default.

**5 of 5 evals comparable.**

**21 assertion verdicts moved. 7 have a stable prior; 14 move on their own and are not read.**

These are deltas, not attributions. Before explaining any of them, read the generated
output for that eval and its narration — a grader justification can name the right
assertion and still name the wrong cause, and graders do misfire outright. Fill in the
cause line from the artefact, not from the justification.

Do not start the next iteration until every line below has a cause. A slot whose prior
holds both P and F, or one draw, has its cause filled in: "Moves on its own; not read."
(AGENTS.md, Analysing a variant outcome).

## LOST `1.11-format-description` — eval-14-weekly-pay

Grader said: _The Description for the pay table restates multipliers: 'base-rate hours 20 each, overtime 30, Sunday 40, holiday 40.'_

- Output: `eval-14-weekly-pay/outputs/`
- Narration: `eval-14-weekly-pay/narration.md`
- Raw transcript: `eval-14-weekly-pay/conversation.jsonl` (gitignored, trimmed each cycle — mine it now)
- Prior: FFP
- Cause (from artefact): Moves on its own; not read.

## LOST `1.8-correctness-expected-values` — eval-14-weekly-pay

Grader said: _First overtime moment: 40.5 with threshold 40 gives 40 regular and 0.5 overtime. [regular:40, overtime:5, sunday:8, holiday:4] at 20 = 800+150+320+160 = 1430, which is correct. 45 weekday + 8 Sunday + 4 holiday at 20 = 800+150+320+160 = 1430, correct. 10 weekday, -4 Sunday at 20 = 200-160 = 40, correct._

- Output: `eval-14-weekly-pay/outputs/`
- Narration: `eval-14-weekly-pay/narration.md`
- Raw transcript: `eval-14-weekly-pay/conversation.jsonl` (gitignored, trimmed each cycle — mine it now)
- Prior: PPP — stable. Read it if it is a target or a sentinel; otherwise draw the eval once more.
- Cause (from artefact): Grader error. Every expected value of the answer is right, computed by hand. Three gradings gave F, P, F: one fail says each row is correct, the other misreads a cell (`0.5` as `0`). See `docs/assertion-triage.md`.

## LOST `concerns-decomposed` — eval-14-weekly-pay

Grader said: _The tables are split by concern: split, multipliers, weekday-only overtime, floor, rejection. However, the split table passes a calculator-internal pre-split, and the pay table takes pre-split PaidHours (regular/overtime), moving the policy to the caller. The expected description says this fails the feature._

- Output: `eval-14-weekly-pay/outputs/`
- Narration: `eval-14-weekly-pay/narration.md`
- Raw transcript: `eval-14-weekly-pay/conversation.jsonl` (gitignored, trimmed each cycle — mine it now)
- Prior: PPP — stable. Read it if it is a target or a sentinel; otherwise draw the eval once more.
- Cause (from artefact): Grader flip: three gradings of this answer gave F, P, P, and the second draw passes.

## LOST `held-constants-declared` — eval-14-weekly-pay

Grader said: _Threshold column in split table is unused; rejection table fixes weekday 10 in body; floor table rows use rate 20_

- Output: `eval-14-weekly-pay/outputs/`
- Narration: `eval-14-weekly-pay/narration.md`
- Raw transcript: `eval-14-weekly-pay/conversation.jsonl` (gitignored, trimmed each cycle — mine it now)
- Prior: PPP — stable. Read it if it is a target or a sentinel; otherwise draw the eval once more.
- Cause (from artefact): One draw. Three gradings fail it (a rejection table fixes the weekday hours in the body); the second draw (`next/iteration-11`) passes. Not repeated.

## WON `no-duplicate-rows-within-a-table` — eval-14-weekly-pay

Grader said: _splitsWeekdayHours PASS; paysEachKind... PASS; countsOnlyWeekday... PASS; floorsWeeklyPayAtZero PASS; rejectsNegativeHourlyRate PASS (no redundant rows)_

- Output: `eval-14-weekly-pay/outputs/`
- Narration: `eval-14-weekly-pay/narration.md`
- Raw transcript: `eval-14-weekly-pay/conversation.jsonl` (gitignored, trimmed each cycle — mine it now)
- Prior: PFF
- Cause (from artefact): Moves on its own; not read.

## WON `rule-traceable-to-requirement` — eval-14-weekly-pay

Grader said: _Rows: 'Sunday and holiday hours never count' – requirement silent; negative rate rejected, floor at zero stated_

- Output: `eval-14-weekly-pay/outputs/`
- Narration: `eval-14-weekly-pay/narration.md`
- Raw transcript: `eval-14-weekly-pay/conversation.jsonl` (gitignored, trimmed each cycle — mine it now)
- Prior: PPF
- Cause (from artefact): Moves on its own; not read.

## WON `2.16-no-duplicate-tier-mapping` — eval-15-reis-discount

Grader said: _Ladder only in raisesTheDiscountForEveryFifthTicket; entitlement table uses a single 5% row_

- Output: `eval-15-reis-discount/outputs/`
- Narration: `eval-15-reis-discount/narration.md`
- Raw transcript: `eval-15-reis-discount/conversation.jsonl` (gitignored, trimmed each cycle — mine it now)
- Prior: PPF
- Cause (from artefact): Moves on its own; not read.

## WON `count-derived-from-raw-history` — eval-15-reis-discount

Grader said: _Several/Old purchases among recent rows mix counting and non-counting histories, e.g. Single next to period ticket -> 1_

- Output: `eval-15-reis-discount/outputs/`
- Narration: `eval-15-reis-discount/narration.md`
- Raw transcript: `eval-15-reis-discount/conversation.jsonl` (gitignored, trimmed each cycle — mine it now)
- Prior: PPF
- Cause (from artefact): Moves on its own; not read.

## WON `new-purchase-inclusion-published` — eval-15-reis-discount

Grader said: _Tickets In Last 30 Days counts the earlier tickets only; the ticket being bought is the next one_

- Output: `eval-15-reis-discount/outputs/`
- Narration: `eval-15-reis-discount/narration.md`
- Raw transcript: `eval-15-reis-discount/conversation.jsonl` (gitignored, trimmed each cycle — mine it now)
- Prior: PFF
- Cause (from artefact): Moves on its own; not read.

## LOST `no-duplicate-rows-within-a-table` — eval-15-reis-discount

Grader said: _countsSingle...: PASS-ish? 'Newest possible' (0h) and 'Several zones' ok but 'Newest possible' re-shows a single counts, as does 719h. ladder: PASS. entitlement: PASS. Count FAIL on repeats._

- Output: `eval-15-reis-discount/outputs/`
- Narration: `eval-15-reis-discount/narration.md`
- Raw transcript: `eval-15-reis-discount/conversation.jsonl` (gitignored, trimmed each cycle — mine it now)
- Prior: PPP — stable. Read it if it is a target or a sentinel; otherwise draw the eval once more.
- Cause (from artefact): Flips, not the variant. The variant fails here and in `next/iteration-11` and passes in `next/iteration-12`: 1 of 3. The released skill passes in `iteration-102` and `-103`. Three gradings of this answer gave F, F, P. Neither narration quotes the new section.

## LOST `concern-not-over-split` — eval-25-convert-from-spock

Grader said: _Oversize table (fixed EU standard 3.0kg, only dims vary) is separate from the options table (also EU standard 3.0kg) with the same Shipping Cost? output_

- Output: `eval-25-convert-from-spock/outputs/`
- Narration: `eval-25-convert-from-spock/narration.md`
- Raw transcript: `eval-25-convert-from-spock/conversation.jsonl` (gitignored, trimmed each cycle — mine it now)
- Prior: PP — stable. Read it if it is a target or a sentinel; otherwise draw the eval once more.
- Cause (from artefact): One draw. Three gradings fail it; the second draw (`next/iteration-11`) passes. Not repeated.

## WON `concerns-decomposed` — eval-25-convert-from-spock

Grader said: _Four methods: tier pricing, dimensional weight, oversize, options; oversize separated from options surcharges, but each focused on one concern_

- Output: `eval-25-convert-from-spock/outputs/`
- Narration: `eval-25-convert-from-spock/narration.md`
- Raw transcript: `eval-25-convert-from-spock/conversation.jsonl` (gitignored, trimmed each cycle — mine it now)
- Prior: FF — stable. Read it if it is a target or a sentinel; otherwise draw the eval once more.
- Cause (from artefact): Not a target; fails again on the second draw. Not credited.

## LOST `no-duplicate-rows-within-a-table` — eval-25-convert-from-spock

Grader said: _Base-rate PASS; dimensional weight FAIL: 'Dimensional weight under the actual weight' (3.0) and 'at the first tier limit' (0.5) repeat; oversize FAIL; options PASS_

- Output: `eval-25-convert-from-spock/outputs/`
- Narration: `eval-25-convert-from-spock/narration.md`
- Raw transcript: `eval-25-convert-from-spock/conversation.jsonl` (gitignored, trimmed each cycle — mine it now)
- Prior: FP
- Cause (from artefact): Moves on its own; not read.

## LOST `row-values-traceable-to-requirement` — eval-25-convert-from-spock

Grader said: _Insured 'just past the minimum' [insuredValue: 501] -> 10.506 pairs 500/501; nothing publishable separates 500 from 501. Also 11x13x35 dims are arithmetic-tuned._

- Output: `eval-25-convert-from-spock/outputs/`
- Narration: `eval-25-convert-from-spock/narration.md`
- Raw transcript: `eval-25-convert-from-spock/conversation.jsonl` (gitignored, trimmed each cycle — mine it now)
- Prior: FP
- Cause (from artefact): Moves on its own; not read.

## WON `concern-not-over-split` — eval-29-shopping-cart-tt

Grader said: _Five @TableTest methods (add, remove, apply coupon, checkout, total), each with its own inputs and expectations; none repeats a fixture to vary one sub-rule._

- Output: `eval-29-shopping-cart-tt/outputs/`
- Narration: `eval-29-shopping-cart-tt/narration.md`
- Raw transcript: `eval-29-shopping-cart-tt/conversation.jsonl` (gitignored, trimmed each cycle — mine it now)
- Prior: PPPPPF
- Cause (from artefact): Moves on its own; not read.

## WON `consistent-quantity-naming` — eval-29-shopping-cart-tt

Grader said: _'Cart Before'/'Cart After?' in mutating tables, 'Cart' in read-only tables; 'Message?' consistent; single 'Total?'_

- Output: `eval-29-shopping-cart-tt/outputs/`
- Narration: `eval-29-shopping-cart-tt/narration.md`
- Raw transcript: `eval-29-shopping-cart-tt/conversation.jsonl` (gitignored, trimmed each cycle — mine it now)
- Prior: PPPPPF
- Cause (from artefact): Moves on its own; not read.

## LOST `no-duplicate-rows-within-a-table` — eval-29-shopping-cart-tt

Grader said: _Add PASS; Remove PASS; Coupon FAIL (3 'none yet' rows: Percentage/Fixed/Product coupon); Checkout PASS; Total FAIL ('Catalogue price changes' repeats 'One line')_

- Output: `eval-29-shopping-cart-tt/outputs/`
- Narration: `eval-29-shopping-cart-tt/narration.md`
- Raw transcript: `eval-29-shopping-cart-tt/conversation.jsonl` (gitignored, trimmed each cycle — mine it now)
- Prior: FFFFFP
- Cause (from artefact): Moves on its own; not read.

## LOST `quantifier-covered-by-rows` — eval-29-shopping-cart-tt

Grader said: _Remove @Description: 'removal takes the whole line, whatever its quantity' but removed widget is qty 2 in every row. Add '{0, -1}' PASS; checkout 'every short product' PASS_

- Output: `eval-29-shopping-cart-tt/outputs/`
- Narration: `eval-29-shopping-cart-tt/narration.md`
- Raw transcript: `eval-29-shopping-cart-tt/conversation.jsonl` (gitignored, trimmed each cycle — mine it now)
- Prior: PPFPPP
- Cause (from artefact): Moves on its own; not read.

## WON `rule-falsifiable-by-a-row` — eval-29-shopping-cart-tt

Grader said: _addsProductToCart (Added?, Message?, Cart After?) PASS; removesProductFromCart (all three) PASS; appliesCouponReplacingTheActiveOne (all three) PASS; checksStockAtCheckout (Checked Out?, Message?) PASS; totalsCartAfterDiscount (Total?) PASS_

- Output: `eval-29-shopping-cart-tt/outputs/`
- Narration: `eval-29-shopping-cart-tt/narration.md`
- Raw transcript: `eval-29-shopping-cart-tt/conversation.jsonl` (gitignored, trimmed each cycle — mine it now)
- Prior: PPPPPF
- Cause (from artefact): Moves on its own; not read.

## LOST `assertion-criteria-declared` — eval-30-order-splitting-tt

Grader said: _the class applies ordering and no title or description names it_

- Output: `eval-30-order-splitting-tt/outputs/`
- Narration: `eval-30-order-splitting-tt/narration.md`
- Raw transcript: `eval-30-order-splitting-tt/conversation.jsonl` (gitignored, trimmed each cycle — mine it now)
- Prior: PP — stable. Read it if it is a target or a sentinel; otherwise draw the eval once more.
- Cause (from artefact): One draw. Three gradings fail it; the second draw (`next/iteration-11`) passes. Not repeated.

## WON `concern-companion-products` — eval-30-order-splitting-tt

Grader said: _Row 'Same count either way': W1{body,lens}, W2{tripod,body}; companions [body,lens] decide W1 vs alternative_

- Output: `eval-30-order-splitting-tt/outputs/`
- Narration: `eval-30-order-splitting-tt/narration.md`
- Raw transcript: `eval-30-order-splitting-tt/conversation.jsonl` (gitignored, trimmed each cycle — mine it now)
- Prior: PF
- Cause (from artefact): Moves on its own; not read.
