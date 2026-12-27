# Analysis to-do — tabletest variant=next, iteration 11

Compared against **official (iterations 101, 100, 97, 96, 95, 94, 93, 92, 91, 90, 89, 88, 87, 86, 85, 84, 83, 82, 81, 80, 79, 78, 77, 76, 75, 74, 73, 72, 71, 70, 69, 68, 67, 66, 65, 64, 63, 62, 61, 60, 59, 58, 57, 56, 55, 54, 53, 52, 51, 50, 49, 48, 47, 46, 45, 44, 43, 42, 41, 40 merged)**, grading claude-sonnet-5-5/default.

**4 of 4 evals comparable.**

**16 assertion verdicts moved. 9 have a stable prior; 7 move on their own and are not read.**

These are deltas, not attributions. Before explaining any of them, read the generated
output for that eval and its narration — a grader justification can name the right
assertion and still name the wrong cause, and graders do misfire outright. Fill in the
cause line from the artefact, not from the justification.

Do not start the next iteration until every line below has a cause. A slot whose prior
holds both P and F, or one draw, has its cause filled in: "Moves on its own; not read."
(AGENTS.md, Analysing a variant outcome).

## LOST `1.11-format-description` — eval-14-weekly-pay

Grader said: _Descriptions state assumptions (Sunday not counting toward threshold; negative hours corrections) but one restates 'Regular weekday hours pay 1x, weekday overtime 1.5x, Sunday and holiday hours 2x'_

- Output: `eval-14-weekly-pay/outputs/`
- Narration: `eval-14-weekly-pay/narration.md`
- Raw transcript: `eval-14-weekly-pay/conversation.jsonl` (gitignored, trimmed each cycle — mine it now)
- Prior: FFP
- Cause (from artefact): Moves on its own; not read.

## LOST `1.8-correctness-expected-values` — eval-14-weekly-pay

Grader said: _45h@15.5: 40*15.5=620 + 5*23.25=116.25 + 8*31=248 + 4*31=124 = 1108.25, not 1108.50_

- Output: `eval-14-weekly-pay/outputs/`
- Narration: `eval-14-weekly-pay/narration.md`
- Raw transcript: `eval-14-weekly-pay/conversation.jsonl` (gitignored, trimmed each cycle — mine it now)
- Prior: PPP — stable. Read it if it is a target or a sentinel; otherwise draw the eval once more.
- Cause (from artefact): A real arithmetic slip in the answer, not the variant text: the row `45 | 8 | 4 | 15.50` states 1108.50 and the value is 1108.25. The two earlier variant answers are right; the released skill passes in `iteration-102`.

## WON `no-duplicate-rows-within-a-table` — eval-14-weekly-pay

Grader said: _split: PASS (each row distinct band/boundary); pay: PASS; floor: PASS (below/at/above); rejection: PASS (zero vs negative)_

- Output: `eval-14-weekly-pay/outputs/`
- Narration: `eval-14-weekly-pay/narration.md`
- Raw transcript: `eval-14-weekly-pay/conversation.jsonl` (gitignored, trimmed each cycle — mine it now)
- Prior: PFF
- Cause (from artefact): Moves on its own; not read.

## WON `rule-traceable-to-requirement` — eval-14-weekly-pay

Grader said: _Sunday/holiday excluded from threshold: "(assumption)"; requirement silent; negative hours netting is also silent_

- Output: `eval-14-weekly-pay/outputs/`
- Narration: `eval-14-weekly-pay/narration.md`
- Raw transcript: `eval-14-weekly-pay/conversation.jsonl` (gitignored, trimmed each cycle — mine it now)
- Prior: PPF
- Cause (from artefact): Moves on its own; not read.

## LOST `2.21-readability-relative-time` — eval-15-reis-discount

Grader said: _no rolling-window table to read_

- Output: `eval-15-reis-discount/outputs/`
- Narration: `eval-15-reis-discount/narration.md`
- Raw transcript: `eval-15-reis-discount/conversation.jsonl` (gitignored, trimmed each cycle — mine it now)
- Prior: PPP — stable. Read it if it is a target or a sentinel; otherwise draw the eval once more.
- Cause (from artefact): Not the variant: the released skill loses the same slot in `iteration-102`. The variant passes it in `next/iteration-10` and `-12`.

## LOST `concerns-decomposed` — eval-15-reis-discount

Grader said: _SingleTicketHistoryTest's one method mixes window, ticket type, zone and category countability, with ladder and scheme in other classes_

- Output: `eval-15-reis-discount/outputs/`
- Narration: `eval-15-reis-discount/narration.md`
- Raw transcript: `eval-15-reis-discount/conversation.jsonl` (gitignored, trimmed each cycle — mine it now)
- Prior: PFP
- Cause (from artefact): Moves on its own; not read.

## WON `count-derived-from-raw-history` — eval-15-reis-discount

Grader said: _Several inside and outside | [[hoursAgo: 1], ... 720, 2000] | 3_

- Output: `eval-15-reis-discount/outputs/`
- Narration: `eval-15-reis-discount/narration.md`
- Raw transcript: `eval-15-reis-discount/conversation.jsonl` (gitignored, trimmed each cycle — mine it now)
- Prior: PPF
- Cause (from artefact): Moves on its own; not read.

## LOST `no-duplicate-rows-within-a-table` — eval-15-reis-discount

Grader said: _ReisLadderTest PASS; SingleTicketHistoryTest PASS (rows distinct); ReisDiscountCalculatorTest FAIL: child rows repeat, 'Child with no history' and 'Child with a history' overlap_

- Output: `eval-15-reis-discount/outputs/`
- Narration: `eval-15-reis-discount/narration.md`
- Raw transcript: `eval-15-reis-discount/conversation.jsonl` (gitignored, trimmed each cycle — mine it now)
- Prior: PPP — stable. Read it if it is a target or a sentinel; otherwise draw the eval once more.
- Cause (from artefact): Flips, not the variant. The variant fails in `next/iteration-10` and here and passes in `next/iteration-12`: 1 of 3. The released skill passes in `iteration-102` and `-103`. The grader faults two child rows that show that the history does not change the child discount. Neither narration quotes the new section.

## LOST `no-table-reproves-another` — eval-15-reis-discount

Grader said: _ReisDiscountCalculatorTest 'Fifth ticket' row with 4 history re-proves ladder 5→5% and counting from the other tables_

- Output: `eval-15-reis-discount/outputs/`
- Narration: `eval-15-reis-discount/narration.md`
- Raw transcript: `eval-15-reis-discount/conversation.jsonl` (gitignored, trimmed each cycle — mine it now)
- Prior: PPP — stable. Read it if it is a target or a sentinel; otherwise draw the eval once more.
- Cause (from artefact): Not the variant: the released skill loses the same slot in `iteration-103`. The variant passes it in `next/iteration-10` and `-12`.

## LOST `period-ticket-excluded-from-count` — eval-15-reis-discount

Grader said: _no table decides countability or a count_

- Output: `eval-15-reis-discount/outputs/`
- Narration: `eval-15-reis-discount/narration.md`
- Raw transcript: `eval-15-reis-discount/conversation.jsonl` (gitignored, trimmed each cycle — mine it now)
- Prior: PPP — stable. Read it if it is a target or a sentinel; otherwise draw the eval once more.
- Cause (from artefact): One draw of three; the variant passes it in `next/iteration-10` and `-12`. Eval-15 moves about 6 slots between identical runs.

## LOST `zone-independent-counting` — eval-15-reis-discount

Grader said: _no table decides countability or a count_

- Output: `eval-15-reis-discount/outputs/`
- Narration: `eval-15-reis-discount/narration.md`
- Raw transcript: `eval-15-reis-discount/conversation.jsonl` (gitignored, trimmed each cycle — mine it now)
- Prior: FPP
- Cause (from artefact): Moves on its own; not read.

## WON `concern-companion-products` — eval-30-order-splitting-tt

Grader said: _Row 'Tie broken in favour of the pair': W1{camera,bag}+W3 vs W1/W2 split; companion rule decides [W1:{bag}, W3:{camera, lens}]_

- Output: `eval-30-order-splitting-tt/outputs/`
- Narration: `eval-30-order-splitting-tt/narration.md`
- Raw transcript: `eval-30-order-splitting-tt/conversation.jsonl` (gitignored, trimmed each cycle — mine it now)
- Prior: PF
- Cause (from artefact): Moves on its own; not read.

## WON `held-constants-declared` — eval-30-order-splitting-tt

Grader said: _Descriptions: 'Every product is in stock at a single warehouse'; 'one delivery address, one unit of each product'; camera/lens declared_

- Output: `eval-30-order-splitting-tt/outputs/`
- Narration: `eval-30-order-splitting-tt/narration.md`
- Raw transcript: `eval-30-order-splitting-tt/conversation.jsonl` (gitignored, trimmed each cycle — mine it now)
- Prior: FF — stable. Read it if it is a target or a sentinel; otherwise draw the eval once more.
- Cause (from artefact): Second draw of eval-30; the first draw (`next/iteration-10`) has the opposite verdict. 1 of 2, not repeated and not read.

## LOST `row-kills-a-wrong-implementation` — eval-30-order-splitting-tt

Grader said: _Greedy-pick row exists: 'Largest warehouse is not in the best covering' W3 largest; greedy picks W3 then needs W2 -> {W3,W2} also 2 shipments_

- Output: `eval-30-order-splitting-tt/outputs/`
- Narration: `eval-30-order-splitting-tt/narration.md`
- Raw transcript: `eval-30-order-splitting-tt/conversation.jsonl` (gitignored, trimmed each cycle — mine it now)
- Prior: PP — stable. Read it if it is a target or a sentinel; otherwise draw the eval once more.
- Cause (from artefact): Second draw of eval-30; the first draw (`next/iteration-10`) has the opposite verdict. 1 of 2, not repeated and not read.

## LOST `rule-traceable-to-requirement` — eval-30-order-splitting-tt

Grader said: _Row 'Pickup at the delivery address' asserts {{kettle},{tent}} though pickup address handling is an invented rule_

- Output: `eval-30-order-splitting-tt/outputs/`
- Narration: `eval-30-order-splitting-tt/narration.md`
- Raw transcript: `eval-30-order-splitting-tt/conversation.jsonl` (gitignored, trimmed each cycle — mine it now)
- Prior: PP — stable. Read it if it is a target or a sentinel; otherwise draw the eval once more.
- Cause (from artefact): Second draw of eval-30; the first draw (`next/iteration-10`) has the opposite verdict. 1 of 2, not repeated and not read.

## LOST `scenario-names-describe-conditions` — eval-30-order-splitting-tt

Grader said: _'Tie broken in favour of the pair' repeats outcome W3:{camera, lens} pair together in Shipments cell_

- Output: `eval-30-order-splitting-tt/outputs/`
- Narration: `eval-30-order-splitting-tt/narration.md`
- Raw transcript: `eval-30-order-splitting-tt/conversation.jsonl` (gitignored, trimmed each cycle — mine it now)
- Prior: PP — stable. Read it if it is a target or a sentinel; otherwise draw the eval once more.
- Cause (from artefact): Second draw of eval-30; the first draw (`next/iteration-10`) has the opposite verdict. 1 of 2, not repeated and not read.
