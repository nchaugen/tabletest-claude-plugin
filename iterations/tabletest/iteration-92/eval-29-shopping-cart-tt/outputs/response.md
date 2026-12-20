I wrote the shopping-cart tests in `src/test/java/com/example/cart/CartServiceTest.java`. They compile and expand to 38 cases. All 38 fail with `UnsupportedOperationException: Cart logic not implemented yet`, so none fail on a table or conversion error. I did not implement any cart behaviour.

I also added `org.tabletest:tabletest-junit:1.2.3` to `build.gradle`, because it wasn't a dependency yet. I removed the `.gitkeep` from `src/test/java`.

**What the five tables cover**
- **Add item:** a first item, a different product, a product already in the cart, and an active coupon surviving. It also rejects an unlisted product and a quantity of 0 or below.
- **Remove item:** the only item, one of several, a coupon surviving, and an item not in the cart (with a cart that has other items and with an empty one).
- **Apply coupon:** one row per coupon type, replacing an active coupon, and expired or unknown codes. The expired and unknown codes are tried with and without an active coupon, so the old coupon is shown to stay.
- **Checkout:**
  - Passes when stock equals the quantity wanted.
  - Fails one unit short, with a product missing from stock, with one product short, and with several short.
  - Fails on an empty cart.
- **Total:** catalogue price changes, each coupon type, a coupon that equals or exceeds the subtotal, and a 100% coupon. Prices are a column, so the tests show them coming from the catalogue.

Product IDs double as product names, because `ProductCatalogue.from` uses the ID as the name. That is why the message is `Added 2x Widget`.

**Assumptions to confirm** (also written into each table's `@Description`):
- **Messages:** the brief only gave `Added 2x Widget` and `Coupon expired`. The rest are mine:
  - `Removed Widget`
  - `Gadget is not in the cart`
  - `Coupon applied`
  - `Coupon not found`
  - `Unknown product Doohickey`
  - `Quantity must be at least 1`
  - `Cart is empty`
  - `Checkout complete`
  - `Insufficient stock: Widget (wanted 5, only 3 available); Gadget (...)`
- **Add and remove:** adding an existing product increases its quantity. Removal drops the whole line. Both leave the active coupon in place.
- **Invalid add:** an unknown product or a quantity below 1 fails and leaves the cart unchanged.
- **Checkout:** all shortages are reported together, in cart order. A product missing from stock counts as 0 available.
- **Product coupon:** it takes its amount off each unit of that product, and does nothing if the product isn't in the cart.
- **Floor at zero:** it applies to the whole cart total, not to a single product line. For example, a $15 Widget coupon on 2 Widgets at $10 plus 1 Gadget at $25 gives 15.00.
- **Totals:** compared by numeric value, so `40.5` equals `40.50`.

**Cart cell notation:** the `Cart` cell is a map such as `[Widget: 2, coupon: SAVE10]`. `coupon` is a reserved key for the active coupon code, because `Cart` keeps the code next to the items. A converter turns the map into a `Cart`.