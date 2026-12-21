I've written the cart tests. They compile and all 32 cases fail with `UnsupportedOperationException` from the stubs. That's the expected red state, and none of them fail on table parsing or type conversion.

The file is `src/test/java/com/example/cart/ShoppingCartTest.java`. I also added `org.tabletest:tabletest-junit:1.2.3` to `build.gradle`. I didn't change any stubs or main code.

| Table | What it covers |
|---|---|
| Add item | Empty cart, a cart holding another product, adding to a product already in the cart, a product not in the catalogue, and zero and negative quantities |
| Remove item | Removing the only item, removing one of several, and removing a product that isn't there from a filled cart and from an empty one |
| Apply coupon | One row for each of the three coupon types, a new code replacing an old one, and expired and unknown codes. The failure rows check that the active coupon is kept (or still absent) |
| Checkout | Stock exactly matching, stock above the quantity, one unit short, one of two products short, several short, and an empty cart |
| Total | Empty cart, no coupon, each coupon type, a product coupon for a product not in the cart, and discounts that exceed or equal the subtotal (floored at zero) |

Every table checks the success flag, the message and the returned cart (checkout has no cart). The catalogue prices Widget at 10.00 and Gadget at 25.00. The cart, coupon and stock cells are converted by `@TypeConverter` methods.

I had to assume several things the rules don't state:
- **Message wording:** only "Added 2x Widget" and "Coupon expired" come from your examples. The rest are my guesses, such as "Widget is not in the cart", "Coupon not found", "Cart is empty", "Checkout complete" and "Insufficient stock: Widget (requested 3, available 2)". Adjust them to match the implementation.
- **Adding to an existing product:** the quantities add up.
- **Bad quantities:** quantities below 1 are rejected with "Quantity must be at least 1".
- **Returned cart on failure:** it is the unchanged cart, not null.
- **Shortfalls at checkout:** they are listed in cart order.
- **Product-specific coupons:** the amount comes off each unit of the target product.
- **Percentage coupons:** they apply to the subtotal of the whole cart.
- **Total comparison:** totals are compared by numeric value, so 45.0 and 45.00 match.
- **Product names:** `ProductCatalogue.from` uses the product ID as the name, so IDs like `Widget` are used.