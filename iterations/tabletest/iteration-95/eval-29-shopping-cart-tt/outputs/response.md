I wrote the TableTests in `src/test/java/com/example/cart/CartServiceTest.java`. They compile, and all 39 generated cases fail with `UnsupportedOperationException: Cart logic not implemented yet`. None fail on table parsing or type conversion. I haven't run the table formatter script. The cart logic itself is untouched.

I added `org.tabletest:tabletest-junit:1.2.3` to `build.gradle`. No stubs needed changing, because the existing `CartService` API was enough.

**What the five tables cover**
- **Add item:** a new product, the minimum quantity of 1, a different product already in the cart, the same product already in the cart (quantities accumulate), and a coupon staying active. Unknown product and quantity `{0, -1}` are rejected with the cart unchanged.
- **Remove item:** one of several, the last item, a coupon surviving the removal, and a product not in the cart (empty or non-empty cart) returning an error.
- **Apply coupon:** each of the three coupon types, a new code replacing the old one, and expired or unknown codes. A refused code leaves the active coupon untouched, whether or not one was already set.
- **Total:** empty cart, one line, several lines, percentage, fixed, product-specific (product in the cart and not), and flooring at zero. The fixed-amount rows sit just under, at and just over the subtotal.
- **Checkout:** stock above and exactly at the quantity, one unit short, only one of two products short, both short (with available 0 for a product missing from stock), and an empty cart.

**Assumptions** (also recorded in each table's `@Description`)
- **Message wording:** only "Added 2x Widget" and "Coupon expired" come from your brief. The rest are my wording and need aligning with the implementation:
  - `Removed Widget`
  - `Widget is not in the cart`
  - `Unknown product: Gizmo`
  - `Quantity must be at least 1`
  - `Coupon SAVE10 applied`
  - `Coupon not found`
  - `Checkout complete`
  - `Cannot check out an empty cart`
  - `Insufficient stock: Widget (requested 5, available 3), Gadget (requested 2, available 0)`
- **Product-specific coupon:** the `amount` is a percentage off only that product's lines. Your brief didn't say whether it is a percentage or a fixed amount, so this is flagged as an open question in the total table's description.
- **Quantity:** the minimum is 1, so 0 and negative quantities are rejected.
- **Coupon failures:** an expired code and an unknown code both fail without changing the active coupon.
- **Stock shortages:** all short products are listed, in cart order.
- **Add:** adding an existing product increases its quantity, and the message reports the quantity added, not the new total.
- **Remove:** removing takes the whole line out, whatever its quantity.
- **Totals:** compared by numeric value, so 45 equals 45.00.

**Conventions in the tests**
- **Cart cell:** `[Widget: 2, coupon: SAVE10]` — product IDs map to quantities, and the special key `coupon` holds the active coupon code. This is a convention of the test converter, not the domain API.
- **Coupon cell:** `[type: percent, amount: 10]`.
- **Stock cell:** `[Widget: 5]`.
- **Fixtures:** the catalogue (Widget 10.00, Gadget 25.00) and coupon store (SAVE10, FIVEOFF, WIDGET20, expired OLD2020) are fixed in the test class.