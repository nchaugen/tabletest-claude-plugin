# Analysis to-do — tabletest, iteration 97

Compared against **iteration 96**, grading claude-sonnet-5-5/default.

**1 of 1 evals comparable.**

**6 assertion verdicts moved.**

These are deltas, not attributions. Before explaining any of them, read the generated
output for that eval and its narration — a grader justification can name the right
assertion and still name the wrong cause, and graders do misfire outright. Fill in the
cause line from the artefact, not from the justification.

Do not start the next iteration until every line below has a cause.

## WON `annotation-order` — eval-29-shopping-cart-tt

Grader said: _Annotations in correct order (@DisplayName, @Description, @TableTest) across 7 annotated method(s)_

- Output: `eval-29-shopping-cart-tt/outputs/`
- Narration: `eval-29-shopping-cart-tt/narration.md`
- Raw transcript: `eval-29-shopping-cart-tt/conversation.jsonl` (gitignored, trimmed each cycle — mine it now)
- Cause (from artefact): The answer has no Javadoc that names `@Description`, so the false match of iteration 96 is gone. See the checker fault in iteration 96.

## LOST `concern-not-over-split` — eval-29-shopping-cart-tt

Grader said: _activatesValidCoupon and rejectsExpiredOrUnknownCoupon share columns, fixture and assertResult; 2 rows each_

- Output: `eval-29-shopping-cart-tt/outputs/`
- Narration: `eval-29-shopping-cart-tt/narration.md`
- Raw transcript: `eval-29-shopping-cart-tt/conversation.jsonl` (gitignored, trimmed each cycle — mine it now)
- Cause (from artefact): Real. The coupon rule is two tables, `activatesValidCoupon` and `rejectsExpiredOrUnknownCoupon`, with the same columns and 2 rows each. First loss in the stored draws; one draw.

## LOST `consistent-quantity-naming` — eval-29-shopping-cart-tt

Grader said: _checksOutWhenStockCoversCart uses 'Cart Before' with no 'Cart After?' column, while the total tables call the same quantity 'Cart'_

- Output: `eval-29-shopping-cart-tt/outputs/`
- Narration: `eval-29-shopping-cart-tt/narration.md`
- Raw transcript: `eval-29-shopping-cart-tt/conversation.jsonl` (gitignored, trimmed each cycle — mine it now)
- Cause (from artefact): Real, small. The checkout table names the cart 'Cart Before' and has no 'Cart After?'; the total table names it 'Cart'. One draw.

## WON `factor-legible-in-a-row` — eval-29-shopping-cart-tt

Grader said: _Factor: 10% off. Subtotal 40.00 ('absent product' row) beside '10% off cart | 36.00'; '100% off' → 0.00_

- Output: `eval-29-shopping-cart-tt/outputs/`
- Narration: `eval-29-shopping-cart-tt/narration.md`
- Raw transcript: `eval-29-shopping-cart-tt/conversation.jsonl` (gitignored, trimmed each cycle — mine it now)
- Cause (from artefact): Moves on its own; see iteration 96.

## WON `no-duplicate-rows-within-a-table` — eval-29-shopping-cart-tt

Grader said: _addsCatalogueProductToCart PASS; removesProductFromCart PASS; activatesValidCoupon PASS; rejectsExpiredOrUnknownCoupon PASS; checksOut... PASS; totalsCartFromCataloguePrices PASS (two price samples); subtractsCouponDiscountFromTotal PASS_

- Output: `eval-29-shopping-cart-tt/outputs/`
- Narration: `eval-29-shopping-cart-tt/narration.md`
- Raw transcript: `eval-29-shopping-cart-tt/conversation.jsonl` (gitignored, trimmed each cycle — mine it now)
- Cause (from artefact): Moves on its own on this eval (F in 92, 93, 94, 95, 96). The coupon table is split in two, so the three 'none active' rows are gone.

## LOST `rule-falsifiable-by-a-row` — eval-29-shopping-cart-tt

Grader said: _activatesValidCoupon: Success? is 'true' in both rows (FAIL); rejectsExpiredOrUnknownCoupon: Success? is 'false' in both rows (FAIL). Other tables vary._

- Output: `eval-29-shopping-cart-tt/outputs/`
- Narration: `eval-29-shopping-cart-tt/narration.md`
- Raw transcript: `eval-29-shopping-cart-tt/conversation.jsonl` (gitignored, trimmed each cycle — mine it now)
- Cause (from artefact): Real, and the same artefact as `concern-not-over-split`: after the split, `Success?` is true in every row of one table and false in every row of the other. This is the constant outcome of rule 02; the split made it.
