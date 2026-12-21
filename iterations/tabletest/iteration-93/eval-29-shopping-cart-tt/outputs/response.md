I've written `src/test/java/com/example/cart/CartServiceTest.java`, with five TableTest tables. All the tests fail right now with `UnsupportedOperationException` from the stubs, which is what you want before implementing. The test sources compile and every table parses. I added `org.tabletest:tabletest-junit:1.2.3` to `build.gradle` and left the shopping-cart stubs unchanged.

| Table | What it pins down |
|---|---|
| `addsItem` | New product, several units, adding to a product already in the cart, and a coupon staying active. Rejects an unknown product and quantities of 0 or -1. |
| `removesItem` | Removing one of several products, removing the last product with a coupon active, and a product that isn't in the cart. |
| `appliesCoupon` | All three coupon types, a valid code replacing the active one, and expired or unknown codes leaving the active coupon alone. |
| `checksOut` | Empty cart, stock exactly equal to the quantity, one unit short, a product with no stock record, and one or both of two products short, with each shortfall listed. |
| `calculatesTotal` | No coupon, empty cart, percentage, fixed amount just under and just over the subtotal, product-specific coupons (product present and absent), and a different catalogue price. |

**Notation in the tables:**
- Carts are written `[Widget: 2, coupon: SAVE10]`, where `coupon` is a reserved key.
- Coupons are written like `10% off cart` or `$3.00 off Widget`.
- The sample catalogue uses the product ID as the product name, because `ProductCatalogue.from` does. That's why messages read "Widget".

**Assumptions** (also stated in each table's `@Description`; change the tests if any are wrong):
- Message wording other than your two examples is my invention: "Removed Widget", "Coupon SAVE10 applied", "Coupon not found", "Product Gizmo not found", "Quantity must be at least 1", "Cart is empty", "Checkout complete", and "Insufficient stock: Widget (requested 3, available 2)".
- Adding a product already in the cart increases its quantity.
- Removing a product deletes the whole line, and the coupon stays even if the cart ends up empty.
- Failed operations return the cart unchanged.
- A product-specific coupon takes its amount off each unit of that product. This is the likeliest to be wrong, since your rules don't say.
- A coupon for a product that isn't in the cart discounts nothing.
- Amounts are exact to the cent, so percentage rounding isn't tested.
- A blank coupon means none is active, so `calculateTotal` is called with `null`.
- Totals are compared by value, so 45 equals 45.00.

Two other limits:
- Each operation has one table with a `Success?` column instead of separate accept and reject tables.
- "Prices come from the catalogue" is enforced by the API signature. `calculatesTotal` has one row showing a changed catalogue price changing the total.