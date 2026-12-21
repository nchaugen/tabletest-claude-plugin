I wrote 27 TableTest cases in `src/test/java/com/example/cart/ShoppingCartTest.java`. They compile, and all 27 currently fail with `UnsupportedOperationException` from the stubs, as intended before the implementation exists. I didn't change any production code. The one build change was adding `org.tabletest:tabletest-junit:1.2.3` to `build.gradle`.

## Tests

| Test (title) | Rows | What the rows cover |
|---|---|---|
| Adds a catalogue product to the cart | 5 | New cart, a different product, an existing product (quantities merge), an unknown product, quantity 0. |
| Removes a product's whole line | 3 | Only line, other lines kept, product not in the cart. |
| Replaces the active coupon only with a valid code | 6 | First coupon, replacing with a fixed and then a product-specific coupon, an expired code, a nonexistent code. |
| Calculates the cart total … never below zero | 8 | No coupon, percentage, fixed and product discounts, a product coupon whose target isn't in the cart, and flooring at zero for fixed and product coupons. |
| Completes checkout only for a non-empty cart the stock can cover | 5 | Stock exactly covering the cart, one unit short, several lines short, one short among covered lines, empty cart. |

In the coupon table, a rejected code leaves the active coupon in place. That is shown with an expired code and a nonexistent code over an active one, and with an expired code when none is active.

Converters turn the table cells into `Cart`, `Coupon` and `InventoryService`, so the test methods only act and assert.

## Assumptions

The brief gave only two message texts, so the others are my wording. The `@Description` of each table records its assumptions.
- **Message wording:**
  - Add: `Added 2x Widget` (the quantity added by that call), `Unknown product: X`, `Quantity must be at least 1`.
  - Remove: `Removed Widget`, `Gadget is not in the cart`.
  - Coupon: `Coupon applied`, `Coupon expired`, `Coupon not found`.
  - Checkout: `Checkout complete`, `Cart is empty`, and `Insufficient stock: Widget (requested 3, available 2), …`, listing shortfalls in cart order.
- **Product-specific coupon:** its amount comes off each unit of the target product, and it does nothing if that product isn't in the cart.
- **Other behaviour:**
  - Removing an item drops the whole line.
  - Quantities below 1 and unknown product IDs are rejected.
  - A failed operation leaves the cart unchanged.
  - An empty cart is refused before stock is checked.
- **No coupon:** it is passed to `calculateTotal` as `null`. The test catalogue's display name equals the product ID, because `ProductCatalogue.from` does that.
- **Total comparison:** totals are compared by value, ignoring decimal scale.

If any of these wordings or rules differ from what you want, they're plain table cells and easy to change.