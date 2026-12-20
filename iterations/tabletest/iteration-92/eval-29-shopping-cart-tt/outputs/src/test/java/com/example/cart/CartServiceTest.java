package com.example.cart;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import org.junit.jupiter.api.DisplayName;
import org.tabletest.junit.Description;
import org.tabletest.junit.TableTest;
import org.tabletest.junit.TypeConverter;

public class CartServiceTest {

    // Notation shared by every table below:
    //   Cart       [Widget: 2, Gadget: 1, coupon: SAVE10]  product -> quantity, optional reserved key "coupon"
    //   Coupon     10% off | $5 off | $3 off Widget          blank = no coupon
    //   Catalogue / Stock  [Widget: 10.00] / [Widget: 3]

    private static final ProductCatalogue STOCKED_RANGE = ProductCatalogue.from(Map.of(
            "Widget", new BigDecimal("10.00"),
            "Gadget", new BigDecimal("25.00")));

    private static final CouponStore COUPONS = CouponStore.of(
            Map.of(
                    "SAVE10", Coupon.percentage(10),
                    "FIVEOFF", Coupon.fixed(new BigDecimal("5.00")),
                    "WIDGET3", Coupon.productSpecific("Widget", new BigDecimal("3.00"))),
            Set.of("OLD2020"));

    // ---------------------------------------------------------------- add

    @DisplayName("Adds a catalogue product to the cart by quantity")
    @Description("""
            Catalogue fixed for every row: Widget and Gadget are listed, Doohickey is not.
            Assumptions (not in the brief): adding a product already in the cart increases its
            quantity; a quantity below 1 and an unlisted product are both rejected and leave
            the cart unchanged; the message names the quantity added, not the new cart quantity.
            """)
    @TableTest("""
        Scenario                 | Cart Before      | Product ID | Quantity | Cart After?                 | Succeeded? | Message?
        First item in empty cart | [:]              | Widget     | 2        | [Widget: 2]                 | true       | Added 2x Widget
        Different product        | [Widget: 2]      | Gadget     | 1        | [Widget: 2, Gadget: 1]      | true       | Added 1x Gadget
        Product already in cart  | [Widget: 2]      | Widget     | 3        | [Widget: 5]                 | true       | Added 3x Widget
        Active coupon is kept    | [coupon: SAVE10] | Widget     | 1        | [Widget: 1, coupon: SAVE10] | true       | Added 1x Widget
        Product not in catalogue | [Widget: 2]      | Doohickey  | 1        | [Widget: 2]                 | false      | Unknown product Doohickey
        Quantity below one       | [Widget: 2]      | Widget     | {0, -1}  | [Widget: 2]                 | false      | Quantity must be at least 1
        """)
    void addsCatalogueProductToCart(Cart cartBefore, String productId, int quantity,
                                    Cart cartAfter, boolean succeeded, String message) {
        CartResult result = CartService.addItem(cartBefore, productId, quantity, STOCKED_RANGE);

        assertEquals(succeeded, result.success());
        assertEquals(message, result.message());
        assertEquals(cartAfter, result.cart());
    }

    // ------------------------------------------------------------- remove

    @DisplayName("Removes a product from the cart")
    @Description("""
            Assumptions (not in the brief): removal drops the whole line whatever its quantity,
            and an active coupon survives the removal.
            """)
    @TableTest("""
        Scenario              | Cart Before                 | Product ID | Cart After?      | Succeeded? | Message?
        Only item in cart     | [Widget: 2]                 | Widget     | [:]              | true       | Removed Widget
        One of several items  | [Widget: 2, Gadget: 1]      | Gadget     | [Widget: 2]      | true       | Removed Gadget
        Active coupon is kept | [Widget: 2, coupon: SAVE10] | Widget     | [coupon: SAVE10] | true       | Removed Widget
        Product not in cart   | [Widget: 2]                 | Gadget     | [Widget: 2]      | false      | Gadget is not in the cart
        Cart is empty         | [:]                         | Widget     | [:]              | false      | Widget is not in the cart
        """)
    void removesProductFromCart(Cart cartBefore, String productId,
                                Cart cartAfter, boolean succeeded, String message) {
        CartResult result = CartService.removeItem(cartBefore, productId);

        assertEquals(succeeded, result.success());
        assertEquals(message, result.message());
        assertEquals(cartAfter, result.cart());
    }

    // ------------------------------------------------------------- coupon

    @DisplayName("Replaces the active coupon only when the new code is valid")
    @Description("""
            Coupon store fixed for every row: SAVE10 (percentage), FIVEOFF (fixed amount) and
            WIDGET3 (product-specific) are valid; OLD2020 is expired; any other code is unknown.
            Assumption (not in the brief): messages do not echo the code.
            """)
    @TableTest("""
        Scenario                       | Cart Before                 | Coupon Code | Cart After?                  | Succeeded? | Message?
        Percentage coupon, none active | [Widget: 2]                 | SAVE10      | [Widget: 2, coupon: SAVE10]  | true       | Coupon applied
        Fixed coupon, none active      | [Widget: 2]                 | FIVEOFF     | [Widget: 2, coupon: FIVEOFF] | true       | Coupon applied
        Product coupon, none active    | [Widget: 2]                 | WIDGET3     | [Widget: 2, coupon: WIDGET3] | true       | Coupon applied
        Valid code, another active     | [Widget: 2, coupon: SAVE10] | FIVEOFF     | [Widget: 2, coupon: FIVEOFF] | true       | Coupon applied
        Expired code, another active   | [Widget: 2, coupon: SAVE10] | OLD2020     | [Widget: 2, coupon: SAVE10]  | false      | Coupon expired
        Expired code, none active      | [Widget: 2]                 | OLD2020     | [Widget: 2]                  | false      | Coupon expired
        Unknown code, another active   | [Widget: 2, coupon: SAVE10] | BOGUS       | [Widget: 2, coupon: SAVE10]  | false      | Coupon not found
        Unknown code, none active      | [Widget: 2]                 | BOGUS       | [Widget: 2]                  | false      | Coupon not found
        """)
    void appliesCouponOnlyWhenValid(Cart cartBefore, String couponCode,
                                    Cart cartAfter, boolean succeeded, String message) {
        CartResult result = CartService.applyCoupon(cartBefore, couponCode, COUPONS);

        assertEquals(succeeded, result.success());
        assertEquals(message, result.message());
        assertEquals(cartAfter, result.cart());
    }

    // ----------------------------------------------------------- checkout

    @DisplayName("Refuses checkout of an empty cart or one the stock cannot cover")
    @Description("""
            Assumptions (not in the brief): every product in the cart is checked and all
            shortages are reported together, in cart order; a product absent from the stock
            list has none available; stock equal to the quantity wanted is enough.
            """)
    @TableTest("""
        Scenario                   | Cart                   | Stock                  | Succeeded? | Message?
        Stock equals quantity      | [Widget: 3]            | [Widget: 3]            | true       | Checkout complete
        Stock one short            | [Widget: 3]            | [Widget: 2]            | false      | Insufficient stock: Widget (wanted 3, only 2 available)
        Product has no stock entry | [Widget: 3]            | [:]                    | false      | Insufficient stock: Widget (wanted 3, only 0 available)
        Only one product short     | [Widget: 1, Gadget: 4] | [Widget: 9, Gadget: 3] | false      | Insufficient stock: Gadget (wanted 4, only 3 available)
        Several products short     | [Widget: 5, Gadget: 2] | [Widget: 3, Gadget: 0] | false      | Insufficient stock: Widget (wanted 5, only 3 available); Gadget (wanted 2, only 0 available)
        Empty cart                 | [:]                    | [Widget: 9]            | false      | Cart is empty
        """)
    void verifiesStockAtCheckout(Cart cart, InventoryService stock,
                                 boolean succeeded, String message) {
        CheckoutResult result = CartService.checkout(cart, stock);

        assertEquals(succeeded, result.success());
        assertEquals(message, result.message());
    }

    // -------------------------------------------------------------- total

    @DisplayName("Totals the cart from catalogue prices less the coupon discount")
    @Description("""
            Assumptions (not in the brief): a product-specific coupon takes its amount off
            every unit of that product and nothing off a cart without it; the floor at zero
            applies to the cart total only, not to a single product line; totals are compared
            by numeric value, so 40.5 equals 40.50.
            """)
    @TableTest("""
        Scenario                           | Cart                   | Catalogue                      | Coupon         | Total?
        Single product                     | [Widget: 2]            | [Widget: 10.00, Gadget: 25.00] |                | 20.00
        Several products                   | [Widget: 2, Gadget: 1] | [Widget: 10.00, Gadget: 25.00] |                | 45.00
        Empty cart                         | [:]                    | [Widget: 10.00, Gadget: 25.00] |                | 0.00
        Price follows the catalogue        | [Widget: 2]            | [Widget: 12.50, Gadget: 25.00] |                | 25.00
        Percentage coupon                  | [Widget: 2, Gadget: 1] | [Widget: 10.00, Gadget: 25.00] | 10% off        | 40.50
        Fixed amount coupon                | [Widget: 2, Gadget: 1] | [Widget: 10.00, Gadget: 25.00] | $5 off         | 40.00
        Product coupon on several units    | [Widget: 2, Gadget: 1] | [Widget: 10.00, Gadget: 25.00] | $3 off Widget  | 39.00
        Product coupon, product absent     | [Gadget: 1]            | [Widget: 10.00, Gadget: 25.00] | $3 off Widget  | 25.00
        Fixed coupon equals subtotal       | [Widget: 2]            | [Widget: 10.00, Gadget: 25.00] | $20 off        | 0.00
        Fixed coupon exceeds subtotal      | [Widget: 2]            | [Widget: 10.00, Gadget: 25.00] | $20.01 off     | 0.00
        Percentage coupon takes everything | [Widget: 2]            | [Widget: 10.00, Gadget: 25.00] | 100% off       | 0.00
        Product discount beyond its line   | [Widget: 2, Gadget: 1] | [Widget: 10.00, Gadget: 25.00] | $15 off Widget | 15.00
        """)
    void totalsCartLessCouponDiscount(Cart cart, ProductCatalogue catalogue, Coupon coupon, BigDecimal total) {
        BigDecimal actual = CartService.calculateTotal(cart, coupon, catalogue);

        assertEquals(0, total.compareTo(actual), () -> "expected " + total + " but was " + actual);
    }

    // ---------------------------------------------------------- converters

    @TypeConverter
    public static Cart parseCart(Map<String, String> entries) {
        Map<String, Integer> items = new LinkedHashMap<>();
        String couponCode = null;
        for (Map.Entry<String, String> entry : entries.entrySet()) {
            if (entry.getKey().equals("coupon")) {
                couponCode = entry.getValue();
            } else {
                items.put(entry.getKey(), Integer.parseInt(entry.getValue()));
            }
        }
        return new Cart(items, couponCode);
    }

    @TypeConverter
    public static ProductCatalogue parseCatalogue(Map<String, String> prices) {
        Map<String, BigDecimal> parsed = new LinkedHashMap<>();
        prices.forEach((id, price) -> parsed.put(id, new BigDecimal(price)));
        return ProductCatalogue.from(parsed);
    }

    @TypeConverter
    public static InventoryService parseStock(Map<String, String> stock) {
        return productId -> Integer.parseInt(stock.getOrDefault(productId, "0"));
    }

    @TypeConverter
    public static Coupon parseCoupon(String text) {
        String[] parts = text.trim().split(" ");
        String amount = parts[0];
        if (amount.endsWith("%")) {
            return Coupon.percentage(Integer.parseInt(amount.substring(0, amount.length() - 1)));
        }
        BigDecimal money = new BigDecimal(amount.substring(1));
        return parts.length == 3
                ? Coupon.productSpecific(parts[2], money)
                : Coupon.fixed(money);
    }
}
