# Analysis to-do — tabletest, iteration 95

Compared against **iteration 94**, grading claude-sonnet-5-5/default.

**1 of 1 evals comparable.**

**5 assertion verdicts moved.**

These are deltas, not attributions. Before explaining any of them, read the generated
output for that eval and its narration — a grader justification can name the right
assertion and still name the wrong cause, and graders do misfire outright. Fill in the
cause line from the artefact, not from the justification.

Do not start the next iteration until every line below has a cause.

## LOST `annotation-order` — eval-29-shopping-cart-tt

Grader said: _Order violations: src/test/java/com/example/cart/CartServiceTest.java @DisplayName (line 27) after @Description (line 15)_

- Output: `eval-29-shopping-cart-tt/outputs/`
- Narration: `eval-29-shopping-cart-tt/narration.md`
- Raw transcript: `eval-29-shopping-cart-tt/conversation.jsonl` (gitignored, trimmed each cycle — mine it now)
- Cause (from artefact): Real, deterministic checker. `@Description` stands above `@DisplayName` on one method (lines 15 and 27). Prior PPP. The batch does not touch the annotation order; one draw.

## WON `held-constants-declared` — eval-29-shopping-cart-tt

Grader said: _Add @Description: 'The catalogue sells Widget and Gadget; Gizmo is not in it'. Coupon @Description lists the codes and OLD2020 as expired. Checkout @Description: absent product 'has none'. Prices and stock are columns._

- Output: `eval-29-shopping-cart-tt/outputs/`
- Narration: `eval-29-shopping-cart-tt/narration.md`
- Raw transcript: `eval-29-shopping-cart-tt/conversation.jsonl` (gitignored, trimmed each cycle — mine it now)
- Cause (from artefact): Redraw of iteration 94. The total table has the column 'Catalogue Prices'. The slot returns.

## WON `quantifier-covered-by-rows` — eval-29-shopping-cart-tt

Grader said: _Remove 'whatever its quantity': rows [Widget: 2…] and [Widget: 1]; Add 'Quantity below the minimum' uses {0, -1}; checkout 'Empty cart' uses {[:], [Widget: 5]}_

- Output: `eval-29-shopping-cart-tt/outputs/`
- Narration: `eval-29-shopping-cart-tt/narration.md`
- Raw transcript: `eval-29-shopping-cart-tt/conversation.jsonl` (gitignored, trimmed each cycle — mine it now)
- Cause (from artefact): Redraw: the slot returns.

## WON `rule-statable-from-table` — eval-29-shopping-cart-tt

Grader said: _addsCatalogueProductToCart PASS; removesProductFromCart PASS; appliesCouponCode PASS; calculatesCartTotal PASS (prices, coupon columns); checksOut... PASS_

- Output: `eval-29-shopping-cart-tt/outputs/`
- Narration: `eval-29-shopping-cart-tt/narration.md`
- Raw transcript: `eval-29-shopping-cart-tt/conversation.jsonl` (gitignored, trimmed each cycle — mine it now)
- Cause (from artefact): Redraw: same column as above. The slot returns.

## WON `test-data-visible` — eval-29-shopping-cart-tt

Grader said: _Total table shows 'Catalogue Prices' [Widget: 10.00, ...] and 'Coupon' [type: percent, amount: 10] in columns; other tables don't depend on prices_

- Output: `eval-29-shopping-cart-tt/outputs/`
- Narration: `eval-29-shopping-cart-tt/narration.md`
- Raw transcript: `eval-29-shopping-cart-tt/conversation.jsonl` (gitignored, trimmed each cycle — mine it now)
- Cause (from artefact): Redraw: same column as above. The slot returns.

## Not moved, and still lost

`type-converters-for-complex-objects` fails again: the body of `calculatesCartTotal` calls `ProductCatalogue.from(cataloguePrices)`. See iteration-94.
