I wrote the tests in `src/test/java/com/example/cart/ShoppingCartTest.java` and added `testImplementation 'org.tabletest:tabletest-junit:1.2.3'` to `build.gradle`. The stubs in `src/main` are untouched.

The tests compile and run. All 32 generated cases fail with `UnsupportedOperationException: Cart logic not implemented yet`, which is the expected red state. None fail because of a table parse or conversion error.

## The tables
Each table covers one rule, and every one asserts success, message and resulting cart through `CartService`.

| Table | Rows |
|---|---|
| Add item | new product, product already in cart, unknown product, zero quantity |
| Remove item | one line among several, last line, active coupon survives, product not in cart, empty cart |
| Activate coupon | none active, replaces an active one |
| Reject coupon | expired code, unknown code. Both keep the active coupon. |
| Checkout | stock exactly equal (passes), one unit short, one of two products short, several short, product unknown to inventory, empty cart |
| Total, no coupon | empty cart, one line, several lines, a changed catalogue price |
| Total with coupon | percentage, 100%, fixed, product-specific (multi-unit line, larger than its line, absent product), and a discount one cent under the subtotal. A discount at or above the subtotal floors the total at zero. |

Test-only converters turn cells like `[Widget: 2, coupon: SAVE10]`, `10% off cart`, `$2.00 off Widget` and `[OLD20: expired]` into the domain types. In a cart cell, the key `coupon` holds the active coupon code. Every other key is a product ID.

## Assumptions
Your spec left these open, so I chose and recorded them in the `@Description` of the affected tables:
- **Message wording:** the exact strings are my proposals. Examples are `Removed Widget`, `Gadget is not in the cart`, `Coupon not found`, `Order placed`, `Cart is empty` and `Insufficient stock: Widget (requested 3, available 2)`.
- **Add and remove:**
  - Adding a product already in the cart increases its quantity.
  - Removing takes the whole line and leaves the coupon alone.
  - A zero quantity is rejected.
  - A failed operation leaves the cart unchanged.
- **Product-specific coupon:** its amount comes off that product's line once, whatever the quantity, and isn't capped at the line value. Only the cart total is floored at zero.
- **Open question:** rounding of percentage discounts is unspecified, so every percentage row divides exactly. Totals are compared with `compareTo`, so `36.5` equals `36.50`.
- **Product names:** `ProductCatalogue.from` uses the product ID as the name, so IDs like `Widget` produce messages like "Added 2x Widget".

I'd review the product-specific coupon rule first. It decides the "larger than its line" row, and it's the assumption most likely to differ from what you want.