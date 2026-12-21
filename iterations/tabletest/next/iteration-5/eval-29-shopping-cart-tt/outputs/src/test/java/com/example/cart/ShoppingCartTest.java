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
 * Notation shared by all tables: a cart is a map of product ID to quantity with an optional
 * 'coupon' key holding the active coupon code, e.g. [Widget: 2, coupon: SAVE10]. A coupon is
 * [type: percent|fixed|product, amount: n, product: id]. Stock is a map of product ID to units
 * available; a product absent from it has no stock. The catalogue prices Widget at 10.00 and
 * Gadget at 25.00, and a product's name equals its ID.
 */
public class ShoppingCartTest {

    private static final ProductCatalogue CATALOGUE = ProductCatalogue.from(Map.of(
            "Widget", new BigDecimal("10.00"),
            "Gadget", new BigDecimal("25.00")));

    private static final CouponStore COUPONS = CouponStore.of(
            Map.of("SAVE10", Coupon.percentage(10),
                    "FIVEOFF", Coupon.fixed(new BigDecimal("5.00")),
                    "WIDGET3", Coupon.productSpecific("Widget", new BigDecimal("3.00"))),
            Set.of("OLD50"));

    @DisplayName("Adds a catalogue product to the cart at the requested quantity")
    @Description("""
        Assumptions (the rules do not state them): adding a product already in the cart increases its
        quantity; quantities below 1 are rejected; a rejected add leaves the cart unchanged; the
        returned cart is populated on failure too. Prices are never supplied by the customer, so
        the operation takes none. Message wording is assumed.
        """)
    @TableTest("""
        Scenario                       | Cart Before | Product | Quantity | Cart After?            | Success? | Message?
        Empty cart                     | [:]         | Widget  | 2        | [Widget: 2]            | true     | Added 2x Widget
        Cart holding another product   | [Gadget: 1] | Widget  | 1        | [Gadget: 1, Widget: 1] | true     | Added 1x Widget
        Product already in the cart    | [Widget: 2] | Widget  | 3        | [Widget: 5]            | true     | Added 3x Widget
        Product missing from catalogue | [Widget: 1] | Gizmo   | 1        | [Widget: 1]            | false    | Unknown product Gizmo
        Zero quantity                  | [Widget: 1] | Gadget  | 0        | [Widget: 1]            | false    | Quantity must be at least 1
        Negative quantity              | [:]         | Widget  | -1       | [:]                    | false    | Quantity must be at least 1
        """)
    void addsItemToCart(Cart cartBefore, String product, int quantity, Cart cartAfter,
                        boolean success, String message) {
        CartResult result = CartService.addItem(cartBefore, product, quantity, CATALOGUE);

        assertEquals(success, result.success());
        assertEquals(message, result.message());
        assertEquals(cartAfter, result.cart());
    }

    @DisplayName("Removes a product from the cart or reports that it is absent")
    @Description("Message wording is assumed. An absent product leaves the cart unchanged.")
    @TableTest("""
        Scenario                     | Cart Before            | Product | Cart After? | Success? | Message?
        Only item in the cart        | [Widget: 2]            | Widget  | [:]         | true     | Removed Widget
        One of several items         | [Widget: 2, Gadget: 1] | Widget  | [Gadget: 1] | true     | Removed Widget
        Product not in a filled cart | [Gadget: 1]            | Widget  | [Gadget: 1] | false    | Widget is not in the cart
        Empty cart                   | [:]                    | Widget  | [:]         | false    | Widget is not in the cart
        """)
    void removesItemFromCart(Cart cartBefore, String product, Cart cartAfter,
                             boolean success, String message) {
        CartResult result = CartService.removeItem(cartBefore, product);

        assertEquals(success, result.success());
        assertEquals(message, result.message());
        assertEquals(cartAfter, result.cart());
    }

    @DisplayName("Activates a valid coupon code, replacing any active coupon")
    @Description("""
        Coupon store: SAVE10 (percentage), FIVEOFF (fixed amount) and WIDGET3 (product-specific) are
        valid; OLD50 is expired; NOSUCH does not exist. Applying leaves the cart's items untouched.
        Message wording is assumed.
        """)
    @TableTest("""
        Scenario                       | Cart Before                 | Code Entered | Cart After?                  | Success? | Message?
        Percentage coupon, none active | [Widget: 1]                 | SAVE10       | [Widget: 1, coupon: SAVE10]  | true     | Coupon SAVE10 applied
        Fixed coupon, none active      | [:]                         | FIVEOFF      | [coupon: FIVEOFF]            | true     | Coupon FIVEOFF applied
        Product coupon, none active    | [Gadget: 1]                 | WIDGET3      | [Gadget: 1, coupon: WIDGET3] | true     | Coupon WIDGET3 applied
        New code replaces old          | [Widget: 1, coupon: SAVE10] | FIVEOFF      | [Widget: 1, coupon: FIVEOFF] | true     | Coupon FIVEOFF applied
        Expired code, one active       | [Widget: 1, coupon: SAVE10] | OLD50        | [Widget: 1, coupon: SAVE10]  | false    | Coupon expired
        Expired code, none active      | [Widget: 1]                 | OLD50        | [Widget: 1]                  | false    | Coupon expired
        Unknown code, one active       | [Widget: 1, coupon: SAVE10] | NOSUCH       | [Widget: 1, coupon: SAVE10]  | false    | Coupon not found
        Unknown code, none active      | [Widget: 1]                 | NOSUCH       | [Widget: 1]                  | false    | Coupon not found
        """)
    void appliesCoupon(Cart cartBefore, String codeEntered, Cart cartAfter,
                       boolean success, String message) {
        CartResult result = CartService.applyCoupon(cartBefore, codeEntered, COUPONS);

        assertEquals(success, result.success());
        assertEquals(message, result.message());
        assertEquals(cartAfter, result.cart());
    }

    @DisplayName("Checks out only a non-empty cart whose stock is available")
    @Description("""
        Shortfalls are listed in cart order, each as requested vs available units. Message wording
        is assumed. The stock of an empty cart's checkout is irrelevant.
        """)
    @TableTest("""
        Scenario                       | Cart                   | Stock                   | Success? | Message?
        Stock exactly matches          | [Widget: 3]            | [Widget: 3]             | true     | Checkout complete
        Stock above the quantity       | [Widget: 3, Gadget: 1] | [Widget: 10, Gadget: 1] | true     | Checkout complete
        Stock one unit short           | [Widget: 3]            | [Widget: 2]             | false    | Insufficient stock: Widget (requested 3, available 2)
        Only one of two products short | [Widget: 3, Gadget: 1] | [Widget: 2, Gadget: 5]  | false    | Insufficient stock: Widget (requested 3, available 2)
        Several products short         | [Widget: 3, Gadget: 1] | [Widget: 2]             | false    | Insufficient stock: Widget (requested 3, available 2), Gadget (requested 1, available 0)
        Empty cart                     | [:]                    | [Widget: 5]             | false    | Cart is empty
        """)
    void checksOut(Cart cart, InventoryService stock, boolean success, String message) {
        CheckoutResult result = CartService.checkout(cart, stock);

        assertEquals(success, result.success());
        assertEquals(message, result.message());
    }

    @DisplayName("Totals the cart from catalogue prices less the coupon discount, never below zero")
    @Description("""
        A product-specific coupon takes its amount off each unit of the target product (assumed).
        A percentage coupon applies to the whole cart's subtotal. A blank coupon means none is active.
        Totals are compared by numeric value, ignoring trailing zeros.
        """)
    @TableTest("""
        Scenario                         | Cart                   | Coupon                                         | Total?
        Empty cart                       | [:]                    |                                                | 0
        Several products, no coupon      | [Widget: 2, Gadget: 1] |                                                | 45.00
        Percentage off whole cart        | [Widget: 2, Gadget: 1] | [type: percent, amount: 10]                    | 40.50
        Fixed amount off                 | [Widget: 2, Gadget: 1] | [type: fixed, amount: 5.00]                    | 40.00
        Product-specific discount        | [Widget: 2, Gadget: 1] | [type: product, amount: 3.00, product: Widget] | 39.00
        Product-specific, product absent | [Gadget: 1]            | [type: product, amount: 3.00, product: Widget] | 25.00
        Discount exceeds the subtotal    | [Widget: 1]            | [type: fixed, amount: 50.00]                   | 0
        Whole cart discounted away       | [Widget: 1, Gadget: 1] | [type: percent, amount: 100]                   | 0
        """)
    void calculatesTotal(Cart cart, Coupon coupon, BigDecimal total) {
        BigDecimal actual = CartService.calculateTotal(cart, coupon, CATALOGUE);

        assertEquals(0, total.compareTo(actual), "expected " + total + " but was " + actual);
    }

    @TypeConverter
    public static Cart parseCart(Map<String, String> fields) {
        Cart cart = Cart.empty();
        fields.forEach((key, value) -> {
            if (key.equals("coupon")) {
                cart.setActiveCouponCode(value);
            } else {
                cart.putItem(key, Integer.parseInt(value));
            }
        });
        return cart;
    }

    @TypeConverter
    public static Coupon parseCoupon(Map<String, String> fields) {
        BigDecimal amount = new BigDecimal(fields.get("amount"));
        return switch (fields.get("type")) {
            case "percent" -> Coupon.percentage(amount.intValueExact());
            case "fixed" -> Coupon.fixed(amount);
            case "product" -> Coupon.productSpecific(fields.get("product"), amount);
            default -> throw new IllegalArgumentException("Unknown coupon type " + fields.get("type"));
        };
    }

    @TypeConverter
    public static InventoryService parseStock(Map<String, Integer> stock) {
        return productId -> stock.getOrDefault(productId, 0);
    }
}
