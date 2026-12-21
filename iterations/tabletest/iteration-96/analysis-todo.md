# Analysis to-do — tabletest, iteration 96

Compared against **iteration 95**, grading claude-sonnet-5-5/default.

**1 of 1 evals comparable.**

**2 assertion verdicts moved.**

These are deltas, not attributions. Before explaining any of them, read the generated
output for that eval and its narration — a grader justification can name the right
assertion and still name the wrong cause, and graders do misfire outright. Fill in the
cause line from the artefact, not from the justification.

Do not start the next iteration until every line below has a cause.

## LOST `factor-legible-in-a-row` — eval-29-shopping-cart-tt

Grader said: _Percentage factor only in "15% off cart" on 45.00 -> 38.25 (needs 6.75 computed) and 100% off; no unit-scale row or one-input pair_

- Output: `eval-29-shopping-cart-tt/outputs/`
- Narration: `eval-29-shopping-cart-tt/narration.md`
- Raw transcript: `eval-29-shopping-cart-tt/conversation.jsonl` (gitignored, trimmed each cycle — mine it now)
- Cause (from artefact): Prior moves on its own (PFPF over the last draws). The percentage rows have no pair that differs in one input. Row choice.

## WON `type-converters-for-complex-objects` — eval-29-shopping-cart-tt

Grader said: _@TypeConverter parseCart, parseStock, parseCatalogue and parseCoupon; bodies only call CartService then assertEquals_

- Output: `eval-29-shopping-cart-tt/outputs/`
- Narration: `eval-29-shopping-cart-tt/narration.md`
- Raw transcript: `eval-29-shopping-cart-tt/conversation.jsonl` (gitignored, trimmed each cycle — mine it now)
- Cause (from artefact): Real. No test body builds an object from a cell. With iteration 97 the slot passes in 4 of 6 draws on the new skill (2 variant draws, 96, 97) and fails in 94 and 95.

## Not moved, and a checker fault

`annotation-order` fails on a false match: line 16 is a class Javadoc that holds the text `{@code @Description}`, and the checker reads it as an annotation above `@DisplayName` (line 30). Every method has `@DisplayName` first. The loss in iteration 95 needs the same check. A repair is a suite change, so it waits for the batch to close.
