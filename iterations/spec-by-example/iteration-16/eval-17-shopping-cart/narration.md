# Narration — 17

The agent's visible narration, thinking cost and file writes, in order, distilled from
`conversation.jsonl`. Thinking text appears when the run asked the CLI for a summary
(`thinking_display: "summarized"`); the per-block token counts appear either way.

_[~232 thinking tokens (23 deltas)]_

> (thinking) I'm figuring the user wants to work through test scenarios, and since no language is specified and no code is needed, I'll keep it language-agnostic. The spec-by-example approach fits here, since it's built for clarifying behaviour through concrete example tables, especially when requirements are vague. I'll invoke that skill.

_[~1,418 thinking tokens (146 deltas)]_

> (thinking) I'm skipping a document and answering inline, with the tables set out alongside their assumptions. I'm laying out one table for each part of the cart logic: adding items, removing them, applying coupons, and calculating discounts per coupon type.
> 
> I'm moving on to the checkout side: the total, with the discount applied and floored at zero, and a separate check that stock covers the order at purchase.
> 
> I'm now working through the remaining tables: removing items from the cart, then the coupon application cases, including expiry boundaries and unknown codes.
> 
> I'm working through the discount calculation for each coupon kind: fixed amounts, percentages, and product-specific coupons. For the product-specific case I'm assuming the percentage applies to that product's whole line, and I still need to decide what happens when the product isn't in the cart and how rounding works on fractional amounts.
> 
> I'm checking the total next: subtotal from the lines, minus the discount, with the result floored at zero. I'm testing a discount just under the subtotal, one exactly equal to it, and one past it, since the floor should only matter in that last case.
> 
> I'm settling the checkout stock rows next: one where every item is in stock, one where the order exactly matches available stock, and one where it falls short.
> 
> I'm laying out the checkout cases now: a stock check where one item is short, a message that names only the shortfall, and a case where every item is out of stock. I also want an empty cart rejected, and I'm noting that I still need to decide whether a successful order decrements stock.
> 
> I'm weighing whether coupon validity should be rechecked at checkout, since a coupon could expire between entry and purchase, and I'm treating that as an open question rather than a table.

I've worked through this as a set of example tables, one per rule. I didn't write any code because you haven't said which language or test framework you're using. Each table maps directly to a parameterised test once you pick one.

## Assumptions

- **Product-specific coupon:** it takes a percentage off that product's line, covering all units of it. I assumed this because "a discount on a specific product" doesn't say whether it's a percentage or an amount.
- **Stock:** it's checked only at checkout, not when an item is added.
- **Failed operations:** a failed operation leaves the cart and the active coupon unchanged.
- **Messages:** only the three messages you quoted are real. Every other message text below is a placeholder.
- **Money:** amounts are in one currency with two decimals.

## 1. Adds an item at the catalogue price

| Scenario | Cart Before | Product | Quantity | Catalogue Price | Cart After? | Message? |
|---|---|---|---|---|---|---|
| Empty cart | [:] | Widget | 2 | 5.00 | [Widget: 2] | Added 2x Widget to cart |
| Product already in cart | [Widget: 2] | Widget | 3 | 5.00 | [Widget: 5] | Added 3x Widget to cart |
| Other products in cart | [Widget: 2] | Gadget | 1 | 12.50 | [Widget: 2, Gadget: 1] | Added 1x Gadget to cart |
| Product not in catalogue | [Widget: 2] | Gizmo | 1 | | [Widget: 2] | Product not found |
| Nothing to add | [Widget: 2] | Widget | {0, -1} | 5.00 | [Widget: 2] | Quantity must be at least 1 |

The "product already in cart" row is the only one showing that existing quantities survive and accumulate.

**Open:**
- Does the add operation accept a price at all? If a caller can pass one, add a column `Price Offered` and a row showing it's ignored. "Prices come from the catalogue" is untestable otherwise.
- What happens if the catalogue price changes after an item is added? Does the cart keep its snapshot or re-price?
- Is there a maximum quantity per line?
- Is the message on a merged add "Added 3x" or "Now 5x"?

## 2. Removes an item from the cart

| Scenario | Cart Before | Product | Cart After? | Message? |
|---|---|---|---|---|
| One of several products | [Widget: 2, Gadget: 1] | Widget | [Gadget: 1] | Removed Widget from cart |
| Last product in cart | [Widget: 2] | Widget | [:] | Removed Widget from cart |
| Product not in cart | [Gadget: 1] | Widget | [Gadget: 1] | Widget is not in your cart |

**Open:** can a customer remove part of a line, such as 1 of 3? If so, this table needs a `Quantity` column. That column needs a row where the quantity removed equals the quantity held, and another where it's greater.

## 3. Replaces the active coupon when a code is entered

`Days Until Expiry` is measured from today. The unit is whole days, and I've assumed the code is valid through its expiry day.

| Scenario | Active Coupon Before | Code Entered | Code Kind | Days Until Expiry | Active Coupon After? | Message? |
|---|---|---|---|---|---|---|
| No coupon yet | | SAVE10 | percentage | 30 | SAVE10 | Coupon SAVE10 applied |
| Different code replaces existing | SAVE10 | FIVEOFF | fixed | 30 | FIVEOFF | Coupon FIVEOFF applied |
| Last day of validity | | SAVE10 | {percentage, fixed, product-specific} | 0 | SAVE10 | Coupon SAVE10 applied |
| Expired yesterday | SAVE10 | OLD20 | percentage | -1 | SAVE10 | Coupon has expired |
| Code does not exist | SAVE10 | NOPE | | | SAVE10 | Coupon not found |
| Same code re-entered | SAVE10 | SAVE10 | percentage | 30 | SAVE10 | Coupon SAVE10 applied |

The kind makes no difference to whether a code is accepted, so it's a value set in the boundary row. A blank in `Active Coupon Before` means no coupon.

**Open:**
- When a new code is rejected, does the old coupon stay? I assumed it does. Clearing it would be a defensible alternative.
- Are codes case-sensitive?
- What happens with an empty or whitespace-only code?
- Can a coupon be entered on an empty cart?

## 4. Calculates the discount from the coupon kind

Kind is the family column. The three kinds compute differently, but they answer one question: how much comes off.

| Scenario | Cart | Coupon | Discount? |
|---|---|---|---|
| Percentage of whole cart | [Widget: 2 @ 5.00, Gadget: 1 @ 12.50] | percentage 10% | 2.25 |
| Fixed amount | [Widget: 2 @ 5.00, Gadget: 1 @ 12.50] | fixed 5.00 | 5.00 |
| Product-specific, one product in cart | [Widget: 2 @ 5.00, Gadget: 1 @ 12.50] | Widget 50% | 5.00 |
| Product-specific applies to every unit | [Widget: 4 @ 5.00] | Widget 50% | 10.00 |
| Product-specific, product not in cart | [Gadget: 1 @ 12.50] | Widget 50% | 0.00 |
| No coupon | [Widget: 2 @ 5.00] | | 0.00 |

Do not assert that the discount is ever capped here. The floor at zero belongs to the total, which is the next table.

**Open:**
- How is the discount rounded? For example, 15% of 19.99 is 2.9985. Add a row once you've decided.
- Does a fixed coupon have a minimum spend?
- Can a percentage be 100% or more?

## 5. Totals the cart and floors it at zero

This is the one place where several inputs combine. The subtotal here is 2×5.00 + 1×12.50 = 22.50.

| Scenario | Cart | Discount | Total? |
|---|---|---|---|
| No discount | [Widget: 2 @ 5.00, Gadget: 1 @ 12.50] | 0.00 | 22.50 |
| Discount just under subtotal | [Widget: 2 @ 5.00, Gadget: 1 @ 12.50] | 22.49 | 0.01 |
| Discount equals subtotal | [Widget: 2 @ 5.00, Gadget: 1 @ 12.50] | 22.50 | 0.00 |
| Discount exceeds subtotal | [Widget: 2 @ 5.00, Gadget: 1 @ 12.50] | 22.51 | 0.00 |
| Empty cart | [:] | 0.00 | 0.00 |

The "exceeds" row at 22.51 catches an implementation that returns -0.01. The "equals" row alone can't catch that. Using 500.00 instead adds nothing, since it's further past the same boundary.

**Open:** with a "massive coupon on a small order," do you want the response to say anything, such as "Discount limited to order total"?

## 6. Verifies stock at checkout

| Scenario | Cart | Stock | Checkout Succeeds? | Messages? |
|---|---|---|---|---|
| All items in stock | [Widget: 2, Gadget: 1] | [Widget: 10, Gadget: 5] | yes | [Order placed] |
| Stock exactly equals quantity | [Widget: 3] | [Widget: 3] | yes | [Order placed] |
| One unit short | [Widget: 4] | [Widget: 3] | no | [Only 3 available of Widget] |
| Out of stock entirely | [Widget: 1] | [Widget: 0] | no | [Widget is out of stock] |
| Several items short | [Widget: 4, Gadget: 2] | [Widget: 3, Gadget: 1] | no | [Only 3 available of Widget, Only 1 available of Gadget] |
| Mix of short and sufficient | [Widget: 4, Gadget: 1] | [Widget: 3, Gadget: 5] | no | [Only 3 available of Widget] |
| Nothing in cart | [:] | [Widget: 10] | no | [Your cart is empty] |

Each short item should get its own message, as the "several items short" row shows, so the customer sees the full shortage list. I kept this as one table because the whole question is whether checkout succeeds.

**Open:**
- Does a successful checkout decrement stock? That's a state transition and needs a `Stock After?` column.
- What if stock changes between the stock check and the decrement (a race)?
- A product with no stock record: is that out of stock, or an error?

## Cross-cutting questions

These could each become a combining table, but only once you've decided the behaviour. They're all interactions that none of the tables above can show.

1. **Coupon expires between entry and checkout.** Is it re-validated at checkout? This is the most likely production bug.
2. **A product-specific coupon is active and that product is removed.** Does the coupon stay, with a discount of 0?
3. **A fixed coupon is active and the cart empties.** Checkout fails on the empty cart anyway, but is the coupon retained?
4. **Price changes after add.** This is the same question as in table 1, and it matters at checkout.

If you tell me the language and test framework, I can turn these into executable parameterised tests. I'd also start with the open questions in tables 1 and 3, since those most change the expected values.

