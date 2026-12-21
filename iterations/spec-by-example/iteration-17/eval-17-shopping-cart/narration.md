# Narration — 17

The agent's visible narration, thinking cost and file writes, in order, distilled from
`conversation.jsonl`. Thinking text appears when the run asked the CLI for a summary
(`thinking_display: "summarized"`); the per-block token counts appear either way.

_[~220 thinking tokens (13 deltas)]_

> (thinking) I'm going to use the spec-by-example skill here, since the user wants to work through test scenarios by looking at concrete examples. I'll invoke it now.

_[~760 thinking tokens (90 deltas)]_

> (thinking) I'm weighing whether the cart total needs its discount math in a separate table from the total itself, and I'm leaning toward a family table for the discount per coupon type, with coupon kind as a column. The total, being subtotal minus discount floored at zero, will get its own table.
> 
> I'm sketching out tables for the discount logic: one for how a coupon's discount applies to a product line, and one that floors the total at zero. The rest of the cart rules, like summing lines and handling adds and removes, will each get their own table.
> 
> I'm laying out tables for the rest of the cart behavior: removing items, with the case of removing the last item emptying the cart, and applying coupons. For coupons I'm covering a fresh apply, replacing an existing one, expired and unknown codes, and blank input, with a few open questions about boundaries and case. I'm also planning a checkout table covering empty carts, exact and short stock, and multiple shortages, leaving the expiry and stock-decrement cases open.

I haven't seen any code, so I worked from your description and wrote these as example tables in domain language. Each table is one rule, and each row is an example you can confirm or challenge. Cells marked **❓** are decisions your description doesn't settle. Settle those before you write the tests.

## Assumptions

- The "specific product" coupon takes a percentage off that product's line, and the discount applies to that line only.
- Expiry is checked against today's date, and a coupon is still valid on its expiry date.
- Message wording follows your examples. The other messages are my proposals.
- Each row stands alone. The tables give the state before and after instead of describing a sequence.

## 1. Adds an item to the cart

| Scenario | Cart Before | Product | Quantity | Cart After? | Message? |
|---|---|---|---|---|---|
| New product | [:] | Widget | 2 | [Widget: 2] | Added 2x Widget to cart |
| Product already in cart | [Widget: 2] | Widget | 3 | [Widget: 5] | Added 3x Widget to cart |
| Different product alongside | [Widget: 2] | Gadget | 1 | [Widget: 2, Gadget: 1] | Added 1x Gadget to cart |
| Zero quantity | [:] | Widget | 0 | [:] | Quantity must be at least 1 |
| Negative quantity | [Widget: 2] | Widget | -1 | [Widget: 2] | Quantity must be at least 1 |
| Product not in catalogue | [:] | Gizmo | 1 | [:] | Product not found |

The "already in cart" row is the one where existing content has to survive. The rejected rows leave the cart unchanged.

- ❓ Does adding check stock too, or only checkout? Your "Only 3 available" message could belong to either. If adding checks stock, add rows for exactly the available amount, one over it, and one over it when the cart already holds some of that product.
- ❓ Is there a maximum quantity per line?
- ❓ Does the cart store the price when the item is added, or look it up each time? You said it looks the price up. I assume it does so every time, which means a catalogue price change shows up in the total.

## 2. Removes an item from the cart

| Scenario | Cart Before | Product | Cart After? | Message? |
|---|---|---|---|---|
| One of several products | [Widget: 2, Gadget: 1] | Widget | [Gadget: 1] | Removed Widget from cart |
| Last product in cart | [Widget: 2] | Widget | [:] | Removed Widget from cart |
| Product not in cart | [Gadget: 1] | Widget | [Gadget: 1] | Widget is not in your cart |

- ❓ Can a customer remove part of a line, such as 1 of 3? If so, add rows for reducing, removing exactly the held quantity, and removing more than they hold.

## 3. Applies a coupon code

The "Today" column is the reference date, so the expiry boundary is visible.

| Scenario | Coupon Before | Code Entered | Code Status | Expires | Today | Coupon After? | Message? |
|---|---|---|---|---|---|---|---|
| First coupon | none | SAVE10 | exists | 2026-12-31 | 2026-12-21 | SAVE10 | Coupon SAVE10 applied |
| Replaces earlier coupon | WELCOME5 | SAVE10 | exists | 2026-12-31 | 2026-12-21 | SAVE10 | Coupon SAVE10 applied |
| Last day of validity | none | SAVE10 | exists | 2026-12-21 | 2026-12-21 | SAVE10 | Coupon SAVE10 applied |
| Day after expiry | none | SAVE10 | exists | 2026-12-20 | 2026-12-21 | none | Coupon has expired |
| Unknown code | none | NOPE | does not exist | | 2026-12-21 | none | Coupon not found |
| Expired code, with a valid coupon already active | WELCOME5 | SAVE10 | exists | 2026-12-20 | 2026-12-21 | ❓ | Coupon has expired |
| Unknown code, with a valid coupon already active | WELCOME5 | NOPE | does not exist | | 2026-12-21 | ❓ | Coupon not found |

- ❓ **Does a failed code clear the active coupon or keep it?** Your "replaces whatever was there" could be read either way. I'd expect it to keep the old one, but you need to decide. The last two rows exist to pin this down.
- ❓ Is the code case-sensitive? Is surrounding whitespace trimmed? What happens with a blank code?
- All three coupon kinds go through this same path, so they don't need separate rows here. In the real test, put `{percentage, fixed amount, product}` in the Coupon Before and Code Entered cells to show the kind makes no difference.

## 4. Calculates the coupon discount

This is a family table: the coupon kind is a column. The cart is `Widget 2 × 20.00`, `Gadget 1 × 10.00`, so the subtotal is 50.00.

| Scenario | Coupon | Discount? |
|---|---|---|
| No coupon active | none | 0.00 |
| Percentage off the whole cart | 10% off cart | 5.00 |
| Fixed amount off | 8.00 off | 8.00 |
| Discount on a product in the cart | 25% off Widget | 10.00 |
| Discount on a product not in the cart | 25% off Gizmo | 0.00 |

- ❓ Is "discount on a specific product" a percentage, a fixed amount, or both? Is it per unit or per line? I assumed a percentage of the line total. If it's a fixed amount per unit, the Widget row becomes `5.00 off Widget` → 10.00.
- ❓ Is a percentage above 100% possible, or does it get rejected when the coupon is created?
- ❓ Is the percentage rounded to the nearest cent, and which way? Add a row like `15% off a 33.33 cart`.

## 5. Floors the total at zero

| Scenario | Subtotal | Discount | Total? |
|---|---|---|---|
| Discount smaller than subtotal | 50.00 | 8.00 | 42.00 |
| Discount equals subtotal | 50.00 | 50.00 | 0.00 |
| Discount just above subtotal | 50.00 | 50.01 | 0.00 |
| Large coupon on small order | 5.00 | 100.00 | 0.00 |
| No discount | 50.00 | 0.00 | 50.00 |

The pair "equals" and "just above" straddles the floor. The "large coupon" row is the case you called out. I would keep it even though it overlaps with "just above", because it is the scenario you named.

## 6. Sums the cart subtotal

| Scenario | Cart | Catalogue Prices | Subtotal? |
|---|---|---|---|
| Empty cart | [:] | [Widget: 20.00] | 0.00 |
| One product, quantity above 1 | [Widget: 3] | [Widget: 20.00] | 60.00 |
| Several products | [Widget: 2, Gadget: 1] | [Widget: 20.00, Gadget: 10.00] | 50.00 |
| Catalogue price changed since adding | [Widget: 2] | [Widget: 25.00] | 50.00 |

Quantity 3 shows the price is multiplied per unit, not charged once. The last row checks that the cart reads the catalogue each time.

## 7. Verifies stock at checkout

| Scenario | Cart | Stock | Outcome? | Message? |
|---|---|---|---|---|
| Empty cart | [:] | [Widget: 10] | rejected | Your cart is empty |
| Enough stock | [Widget: 2] | [Widget: 10] | accepted | Order placed |
| Exactly the stock available | [Widget: 3] | [Widget: 3] | accepted | Order placed |
| One unit short | [Widget: 4] | [Widget: 3] | rejected | Only 3 available for Widget |
| Product out of stock | [Widget: 1] | [Widget: 0] | rejected | Widget is out of stock |
| Several products short | [Widget: 4, Gadget: 5, Gizmo: 1] | [Widget: 3, Gadget: 2, Gizmo: 9] | rejected | Only 3 available for Widget; only 2 available for Gadget |

The last row shows that one failed check doesn't hide the others, and the message names all of them.

- ❓ Is the stock decremented on success? Add a "Stock After?" column if so. On a rejection it should be unchanged.
- ❓ Is the cart emptied on success and kept on failure?
- ❓ Is the coupon re-validated at checkout? A coupon valid when entered could expire before the order goes through. I'd add a row for that.
- ❓ Is the stock check atomic with the decrement? Two customers buying the last unit is a concurrency test, which a table doesn't express well.

## What to take from this

- **Keep the rules in separate tables.** Discount calculation, the floor and the subtotal are three tables, not one end-to-end "cart total" table. An end-to-end table would only re-run those rules. If you want a wiring check, one row through the public cart API is enough.
- **Test the messages as expected output.** Every operation has a `Message?` column, so the user-facing text is part of the spec. The exact wording matters because the frontend displays it.
- **Settle the decisions first:** (1) what a failed coupon does to the active one, (2) what the product coupon discounts, (3) whether adding an item checks stock, and (4) what checkout does to stock and the cart. They change the expected values in several rows.

When you've settled those, I can turn the tables into executable tests. Tell me the language and test framework you use.

