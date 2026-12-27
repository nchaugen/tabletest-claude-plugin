I wrote the cart tests in `src/test/java/com/example/cart/ShoppingCartTest.java`, and they compile and parse. Every row fails with `UnsupportedOperationException` from the stubs, which is the expected red state before implementation. I only read the output for the add, coupon and checkout tables and part of checkout. The remove and total tables should fail the same way, but I didn't see their output. I didn't touch the cart logic.

I added `org.tabletest:tabletest-junit:1.3.0` to `build.gradle`.

There are five tables:

| Table | Rows | What it covers |
|---|---|---|
| Add item | 5 | Adding to an empty cart, adding a second product, adding to an existing line, and an unknown product. A quantity of 0 or -1 is refused. The catalogue sets the price and the customer never supplies one. |
| Remove item | 4 | Removing the only item, removing one of several, a product not in the cart, and an empty cart. |
| Apply coupon | 6 | Each of the three coupon types, a new code replacing the active one, and expired and unknown codes. Both of the last two keep the old coupon. |
| Checkout | 5 | Enough stock, stock exactly equal to the cart, one unit short, several products short (only the short ones are listed), and an empty cart. |
| Total | 12 | Empty cart, one line, several lines, a catalogue price change, each coupon type, rounding to the cent, and both sides of the floor at zero. |

I made a few assumptions, each noted in the relevant `@Description`:
- **Product-specific coupon:** its amount comes off that product's line once, never more than the line is worth. It does nothing if the product isn't in the cart. The spec doesn't say whether it is a flat amount, a per-unit amount or a percentage, so this is the likeliest thing to change.
- **Percentage discounts:** they round half-up to the cent.
- **Adding:** adding a product already in the cart increases its quantity. An unknown product or a quantity below 1 is refused and leaves the cart unchanged.
- **Removing:** removal takes the whole line. Its messages use the product ID, because `removeItem` isn't given the catalogue.
- **Message wording:** only "Added 2x Widget" and "Coupon expired" come from your spec. I invented the rest, for example "Coupon not found", "Order placed", "Your cart is empty" and "Insufficient stock: widget (requested 3, available 2)". Adjust them as needed.
- **Cart state:** the tests check the cart on the returned `CartResult`, not the cart object that was passed in.
- **Total comparison:** totals are compared by numeric value, so scale doesn't matter.

I didn't change any stubs or domain types. The helper converters in the test file turn cells like `[widget: 2, coupon: SAVE10]`, `10% off` and `$3.00 off widget` into `Cart`, `Coupon`, `ProductCatalogue` and `InventoryService` objects.