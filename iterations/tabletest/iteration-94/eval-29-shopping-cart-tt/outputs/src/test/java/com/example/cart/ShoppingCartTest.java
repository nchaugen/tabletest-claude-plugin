package com.example.cart;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.math.BigDecimal;
import java.util.Map;
import java.util.Set;
import org.junit.jupiter.api.DisplayName;
import org.tabletest.junit.Description;
import org.tabletest.junit.TableTest;
import org.tabletest.junit.TypeConverter;

/**
 * Behaviour of the shopping cart. Catalogue (id = display name): Widget 10.00, Gadget 25.00, Gizmo 4.50.
 * Coupon store: SAVE10 (10% off), FIVEOFF (5.00 off), WIDGET2 (2.00 off each Widget); EXPIRED20 is expired.
 * The user-facing message texts are assumptions where the requirements give no wording.
 */
public class ShoppingCartTest {

    private static final ProductCatalogue CATALOGUE = ProductCatalogue.from(Map.of(
            "Widget", new BigDecimal("10.00"),
            "Gadget", new BigDecimal("25.00"),
            "Gizmo", new BigDecimal("4.50")));

    private static final CouponStore COUPONS = CouponStore.of(
            Map.of("SAVE10", Coupon.percentage(10),
                    "FIVEOFF", Coupon.fixed(new BigDecimal("5.00")),
                    "WIDGET2", Coupon.productSpecific("Widget", new BigDecimal("2.00"))),
            Set.of("EXPIRED20"));

    @DisplayName("Adds a catalogue product to the cart in the requested quantity")
    @Description("""
            Assumptions: the message reports the quantity added by this call, not the new line quantity;
            quantities below 1 are rejected; unknown product IDs are rejected. A rejected add leaves the
            cart unchanged. Prices are never supplied by the customer: addItem takes only ID and quantity.
            """)
    @TableTest("""
        Scenario                    | Cart Before | Product ID | Quantity | Success? | Message?                    | Cart After?
        First item in an empty cart | [:]         | Widget     | 2        | true     | Added 2x Widget             | [Widget: 2]
        Different product in cart   | [Widget: 2] | Gadget     | 1        | true     | Added 1x Gadget             | [Widget: 2, Gadget: 1]
        Product already in cart     | [Widget: 2] | Widget     | 3        | true     | Added 3x Widget             | [Widget: 5]
        Product not in catalogue    | [Widget: 2] | Sprocket   | 1        | false    | Unknown product: Sprocket   | [Widget: 2]
        Zero quantity               | [Widget: 2] | Gadget     | 0        | false    | Quantity must be at least 1 | [Widget: 2]
        """)
    void addsItemToCart(Cart cartBefore, String productId, int quantity,
                        boolean success, String message, Cart cartAfter) {
        CartResult result = CartService.addItem(cartBefore, productId, quantity, CATALOGUE);

        assertEquals(success, result.success());
        assertEquals(message, result.message());
        assertEquals(cartAfter, result.cart());
    }

    @DisplayName("Removes a product's whole line from the cart")
    @Description("""
            Assumption: removal drops the entire line whatever its quantity.
            """)
    @TableTest("""
        Scenario                | Cart Before            | Product ID | Success? | Message?                  | Cart After?
        Only line in the cart   | [Widget: 3]            | Widget     | true     | Removed Widget            | [:]
        Other lines in the cart | [Widget: 3, Gadget: 1] | Widget     | true     | Removed Widget            | [Gadget: 1]
        Product not in the cart | [Widget: 3]            | Gadget     | false    | Gadget is not in the cart | [Widget: 3]
        """)
    void removesItemFromCart(Cart cartBefore, String productId,
                             boolean success, String message, Cart cartAfter) {
        CartResult result = CartService.removeItem(cartBefore, productId);

        assertEquals(success, result.success());
        assertEquals(message, result.message());
        assertEquals(cartAfter, result.cart());
    }

    @DisplayName("Replaces the active coupon only with a valid code")
    @Description("""
            The cart holds one Widget in every row; the coupon type (percentage, fixed, product-specific)
            does not affect whether a code is accepted, so the replacement rows range over all three.
            Assumption: a rejected code leaves the previously active coupon in place.
            """)
    @TableTest("""
        Scenario                      | Active Coupon Before | Code Entered | Success? | Message?         | Active Coupon After?
        No coupon active              |                      | SAVE10       | true     | Coupon applied   | SAVE10
        Replaces a different coupon   | SAVE10               | FIVEOFF      | true     | Coupon applied   | FIVEOFF
        Replaces with product coupon  | FIVEOFF              | WIDGET2      | true     | Coupon applied   | WIDGET2
        Expired code over active one  | SAVE10               | EXPIRED20    | false    | Coupon expired   | SAVE10
        Expired code with none active |                      | EXPIRED20    | false    | Coupon expired   |
        Nonexistent code over active  | FIVEOFF              | NOSUCH       | false    | Coupon not found | FIVEOFF
        """)
    void appliesCoupon(String activeCouponBefore, String codeEntered,
                       boolean success, String message, String activeCouponAfter) {
        Cart cart = Cart.withItems(Map.of("Widget", 1)).withActiveCouponCode(activeCouponBefore);

        CartResult result = CartService.applyCoupon(cart, codeEntered, COUPONS);

        assertEquals(success, result.success());
        assertEquals(message, result.message());
        assertEquals(activeCouponAfter, result.cart().activeCouponCode());
    }

    @DisplayName("Calculates the cart total after the coupon discount, never below zero")
    @Description("""
            No active coupon is a blank cell (null). Assumptions: a product-specific coupon takes its amount
            off each unit of its target product and does nothing when that product is not in the cart.
            Totals are compared by value, ignoring decimal scale.
            """)
    @TableTest("""
        Scenario                          | Cart                   | Coupon                                      | Total?
        Empty cart                        | [:]                    |                                             | 0
        Several lines, no coupon          | [Widget: 2, Gadget: 1] |                                             | 45.00
        Percentage off whole cart         | [Widget: 2, Gadget: 1] | [type: percent, amount: 10]                 | 40.50
        Fixed amount off                  | [Widget: 2, Gadget: 1] | [type: fixed, amount: 5]                    | 40.00
        Product discount on a 2-unit line | [Widget: 2, Gadget: 1] | [type: product, product: Widget, amount: 2] | 41.00
        Product discount, target absent   | [Gadget: 1]            | [type: product, product: Widget, amount: 2] | 25.00
        Fixed amount exceeds the cart     | [Widget: 2, Gadget: 1] | [type: fixed, amount: 50]                   | 0
        Product discount exceeds the line | [Gizmo: 1]             | [type: product, product: Gizmo, amount: 10] | 0
        """)
    void calculatesCartTotal(Cart cart, Coupon coupon, BigDecimal total) {
        BigDecimal actual = CartService.calculateTotal(cart, coupon, CATALOGUE);

        assertEquals(0, total.compareTo(actual), "expected " + total + " but was " + actual);
    }

    @DisplayName("Completes checkout only for a non-empty cart the stock can cover")
    @Description("""
            Stock lists available units per product; a product missing from it has none. Shortfalls are listed
            in cart order as 'requested N, available M'. Assumption: an empty cart is refused before stock
            is looked at.
            """)
    @TableTest("""
        Scenario                      | Cart                   | Stock                  | Success? | Message?
        Stock exactly covers the cart | [Widget: 3]            | [Widget: 3]            | true     | Checkout complete
        Stock short by one unit       | [Widget: 3]            | [Widget: 2]            | false    | Insufficient stock: Widget (requested 3, available 2)
        Several lines short           | [Widget: 3, Gadget: 2] | [Widget: 1]            | false    | Insufficient stock: Widget (requested 3, available 1), Gadget (requested 2, available 0)
        One line short among covered  | [Widget: 1, Gadget: 2] | [Widget: 5, Gadget: 1] | false    | Insufficient stock: Gadget (requested 2, available 1)
        Empty cart with stock on hand | [:]                    | [Widget: 5]            | false    | Cart is empty
        """)
    void checksOut(Cart cart, InventoryService stock, boolean success, String message) {
        CheckoutResult result = CartService.checkout(cart, stock);

        assertEquals(success, result.success());
        assertEquals(message, result.message());
    }

    // --- shared converters: one cell notation per domain type across all tables ---

    @TypeConverter
    public static Cart parseCart(Map<String, String> lines) {
        Cart cart = Cart.empty();
        lines.forEach((productId, quantity) -> cart.putItem(productId, Integer.parseInt(quantity)));
        return cart;
    }

    @TypeConverter
    public static InventoryService parseInventory(Map<String, String> stock) {
        return productId -> Integer.parseInt(stock.getOrDefault(productId, "0"));
    }

    @TypeConverter
    public static Coupon parseCoupon(Map<String, String> fields) {
        BigDecimal amount = new BigDecimal(fields.get("amount"));
        return switch (fields.get("type")) {
            case "percent" -> Coupon.percentage(amount.intValueExact());
            case "fixed" -> Coupon.fixed(amount);
            case "product" -> Coupon.productSpecific(fields.get("product"), amount);
            default -> throw new IllegalArgumentException("Unknown coupon type: " + fields.get("type"));
        };
    }
}
