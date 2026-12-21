I wrote the cart tests in `src/test/java/com/example/cart/ShoppingCartTest.java`. They compile, and all 30 generated cases currently fail with the stub's `UnsupportedOperationException: Cart logic not implemented yet`. That is the expected red state. None of the failures is a table parse or type-conversion error.

I did not run the TableTest formatter script, so the tables aren't column-aligned and I haven't checked them with its parse check. I also didn't change any source under `src/main`. The only other edit is adding `org.tabletest:tabletest-junit:1.2.3` to `build.gradle`.

**Tables**

| Test | What it covers |
|---|---|
| `addsProductToCart` | New or existing product, another product already in the cart, an active coupon kept, an unknown product, and quantity 0. |
| `removesProductFromCart` | One of several lines, the last line (cart becomes empty), a product not in the cart, and an empty cart. |
| `appliesCouponCode` | First coupon, a valid code replacing the old one, and an expired or nonexistent code leaving the active coupon alone. |
| `verifiesStockAtCheckout` | Stock exactly equal to quantity, one short, product not stocked, one of two lines short, every line short (details for each), and an empty cart. |
| `calculatesCartTotal` | An empty cart, summing lines, catalogue prices, percentage, fixed and product-specific coupons, an unused product coupon, and the floor at zero. |

Each row checks the success flag and the user-facing message. The add, remove and coupon tables also check the cart afterwards. Cart, stock, catalogue and coupon cells are converted by `@TypeConverter` methods in the test class.

**Assumptions** (also recorded in each table's `@Description`)
- **Message wording:** I made up everything except the two examples you gave, "Added 2x Widget" and "Coupon expired". The rest are "Removed Widget", "Widget is not in the cart", "Coupon applied", "Coupon not found", "Unknown product X", "Quantity must be at least 1", "Cart is empty", "Checkout complete" and "Insufficient stock: Widget (wanted 3, available 2)". Several shortages are comma-separated in cart order.
- **Adding an existing product** increases its quantity.
- **Quantity below 1** is rejected.
- **Failed operations** leave the cart unchanged.
- **Removing a product** removes its whole line.
- **Product-specific coupons:** the amount comes off that product's line once, in currency, not per unit. A coupon for a product not in the cart discounts nothing. This is the least certain assumption, because `Coupon.productSpecific` takes a `BigDecimal` and the spec doesn't say what it means.
- **Product names:** the catalogue stub uses the product id as the name, so ids like `Widget` appear in messages.

**Coverage gaps**
- The coupon-code table only exercises percentage and fixed coupons. All three coupon types are covered only in the total table.
- Whether checkout clears the cart isn't tested, because the spec doesn't say.