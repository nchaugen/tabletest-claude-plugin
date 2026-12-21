package com.example.cart;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.math.BigDecimal;
import java.util.Map;
import java.util.Set;
import org.junit.jupiter.api.DisplayName;
import org.tabletest.junit.Description;
import org.tabletest.junit.TableTest;
import org.tabletest.junit.TypeConverter;

public class CartServiceTest {

    // Fixtures held constant across the add, remove, coupon and checkout tables (declared in each @Description).
    private static final ProductCatalogue CATALOGUE = ProductCatalogue.from(Map.of(
            "Widget", new BigDecimal("10.00"),
            "Gadget", new BigDecimal("25.00")));

    private static final CouponStore COUPONS = CouponStore.of(
            Map.of(
                    "SAVE10", Coupon.percentage(10),
                    "FIVEOFF", Coupon.fixed(new BigDecimal("5.00")),
                    "WIDGET20", Coupon.productSpecific("Widget", new BigDecimal("20"))),
            Set.of("OLD2020"));

    @DisplayName("Adds a catalogue product to the cart by ID and quantity")
    @Description("""
            The catalogue sells Widget and Gadget; Gizmo is not in it. The customer supplies only the
            product ID and quantity, so prices cannot be influenced by the caller.
            Adding a product already in the cart increases its quantity; the message reports the quantity
            added, not the new total. Message wording other than 'Added 2x Widget' is an assumption.
            """)
    @TableTest("""
        Scenario                       | Cart Before                 | Product | Quantity | Success? | Message?                    | Cart After?
        Product not yet in cart        | [:]                         | Widget  | 2        | true     | Added 2x Widget             | [Widget: 2]
        Smallest valid quantity        | [:]                         | Widget  | 1        | true     | Added 1x Widget             | [Widget: 1]
        Cart holds a different product | [Widget: 1]                 | Gadget  | 3        | true     | Added 3x Gadget             | [Widget: 1, Gadget: 3]
        Product already in cart        | [Widget: 1]                 | Widget  | 2        | true     | Added 2x Widget             | [Widget: 3]
        Coupon already active          | [Widget: 1, coupon: SAVE10] | Gadget  | 1        | true     | Added 1x Gadget             | [Widget: 1, Gadget: 1, coupon: SAVE10]
        Product missing from catalogue | [Widget: 1]                 | Gizmo   | 1        | false    | Unknown product: Gizmo      | [Widget: 1]
        Quantity below the minimum     | [Widget: 1]                 | Widget  | {0, -1}  | false    | Quantity must be at least 1 | [Widget: 1]
        """)
    void addsCatalogueProductToCart(Cart cartBefore, String product, int quantity,
                                    boolean success, String message, Cart cartAfter) {
        CartResult result = CartService.addItem(cartBefore, product, quantity, CATALOGUE);

        assertEquals(success, result.success());
        assertEquals(message, result.message());
        assertEquals(cartAfter, result.cart());
    }

    @DisplayName("Removes a product from the cart or reports that it is not there")
    @Description("""
            Removing takes the whole line out, whatever its quantity. Message wording is an assumption.
            """)
    @TableTest("""
        Scenario                | Cart Before                 | Product | Success? | Message?                  | Cart After?
        One of several products | [Widget: 2, Gadget: 1]      | Widget  | true     | Removed Widget            | [Gadget: 1]
        Last product in cart    | [Widget: 1]                 | Widget  | true     | Removed Widget            | [:]
        Coupon active           | [Widget: 1, coupon: SAVE10] | Widget  | true     | Removed Widget            | [coupon: SAVE10]
        Other products in cart  | [Gadget: 1]                 | Widget  | false    | Widget is not in the cart | [Gadget: 1]
        Cart is empty           | [:]                         | Widget  | false    | Widget is not in the cart | [:]
        """)
    void removesProductFromCart(Cart cartBefore, String product,
                                boolean success, String message, Cart cartAfter) {
        CartResult result = CartService.removeItem(cartBefore, product);

        assertEquals(success, result.success());
        assertEquals(message, result.message());
        assertEquals(cartAfter, result.cart());
    }

    @DisplayName("Activates a valid coupon code and keeps the current coupon when the code is refused")
    @Description("""
            Known coupons: SAVE10 (percentage off the whole cart), FIVEOFF (fixed amount off),
            WIDGET20 (product-specific). OLD2020 is expired; BOGUS does not exist.
            Only one coupon is active at a time, so a valid code replaces the previous one.
            The three coupon types are separate rows because the cart records each by its own code;
            the rule does not otherwise tell them apart. Message wording other than 'Coupon expired'
            is an assumption.
            """)
    @TableTest("""
        Scenario                    | Cart Before                 | Coupon Code | Success? | Message?                | Cart After?
        Percentage coupon, none yet | [Widget: 1]                 | SAVE10      | true     | Coupon SAVE10 applied   | [Widget: 1, coupon: SAVE10]
        Fixed coupon, none yet      | [Widget: 1]                 | FIVEOFF     | true     | Coupon FIVEOFF applied  | [Widget: 1, coupon: FIVEOFF]
        Product coupon, none yet    | [Widget: 1]                 | WIDGET20    | true     | Coupon WIDGET20 applied | [Widget: 1, coupon: WIDGET20]
        Another coupon active       | [Widget: 1, coupon: SAVE10] | FIVEOFF     | true     | Coupon FIVEOFF applied  | [Widget: 1, coupon: FIVEOFF]
        Expired code, none active   | [Widget: 1]                 | OLD2020     | false    | Coupon expired          | [Widget: 1]
        Expired code over active    | [Widget: 1, coupon: SAVE10] | OLD2020     | false    | Coupon expired          | [Widget: 1, coupon: SAVE10]
        Unknown code over active    | [Widget: 1, coupon: SAVE10] | BOGUS       | false    | Coupon not found        | [Widget: 1, coupon: SAVE10]
        Unknown code, none active   | [Widget: 1]                 | BOGUS       | false    | Coupon not found        | [Widget: 1]
        """)
    void appliesCouponCode(Cart cartBefore, String couponCode,
                           boolean success, String message, Cart cartAfter) {
        CartResult result = CartService.applyCoupon(cartBefore, couponCode, COUPONS);

        assertEquals(success, result.success());
        assertEquals(message, result.message());
        assertEquals(cartAfter, result.cart());
    }

    @DisplayName("Calculates the cart total from catalogue prices less the coupon discount, never below zero")
    @Description("""
            Totals are compared by numeric value, ignoring scale (45 equals 45.00).
            Assumption: a percentage coupon takes that percent off the whole cart; a product-specific
            coupon takes its amount as a percent off the lines of its target product only.
            Open question: should a product-specific coupon be a fixed amount per unit instead?
            The subtotal is not observable separately from the discount, so both are verified together.
            """)
    @TableTest("""
        Scenario                            | Cart                   | Catalogue Prices               | Coupon                                       | Total?
        Empty cart                          | [:]                    | [Widget: 10.00]                |                                              | 0
        One line                            | [Widget: 3]            | [Widget: 10.00]                |                                              | 30.00
        Several lines                       | [Widget: 2, Gadget: 1] | [Widget: 10.00, Gadget: 25.00] |                                              | 45.00
        Percentage off whole cart           | [Widget: 2, Gadget: 1] | [Widget: 10.00, Gadget: 25.00] | [type: percent, amount: 10]                  | 40.50
        Fixed amount off                    | [Widget: 2, Gadget: 1] | [Widget: 10.00, Gadget: 25.00] | [type: fixed, amount: 5.00]                  | 40.00
        Product coupon, product in cart     | [Widget: 2, Gadget: 1] | [Widget: 10.00, Gadget: 25.00] | [type: product, product: Widget, amount: 20] | 41.00
        Product coupon, product not in cart | [Gadget: 1]            | [Widget: 10.00, Gadget: 25.00] | [type: product, product: Widget, amount: 20] | 25.00
        Fixed amount just under subtotal    | [Widget: 2, Gadget: 1] | [Widget: 10.00, Gadget: 25.00] | [type: fixed, amount: 44.99]                 | 0.01
        Fixed amount equal to subtotal      | [Widget: 2, Gadget: 1] | [Widget: 10.00, Gadget: 25.00] | [type: fixed, amount: 45.00]                 | 0
        Fixed amount over subtotal          | [Widget: 2, Gadget: 1] | [Widget: 10.00, Gadget: 25.00] | [type: fixed, amount: 45.01]                 | 0
        Whole cart percentage at 100        | [Widget: 2, Gadget: 1] | [Widget: 10.00, Gadget: 25.00] | [type: percent, amount: 100]                 | 0
        """)
    void calculatesCartTotal(Cart cart, Map<String, BigDecimal> cataloguePrices,
                             Coupon coupon, BigDecimal total) {
        BigDecimal actual = CartService.calculateTotal(cart, coupon, ProductCatalogue.from(cataloguePrices));

        assertEquals(0, total.compareTo(actual), "expected " + total + " but was " + actual);
    }

    @DisplayName("Checks out only a non-empty cart whose items are all in stock")
    @Description("""
            Stock counts a product's units on hand; a product absent from the Stock map has none.
            Assumption: every short product is reported, in cart order, as
            'Insufficient stock: <product> (requested N, available M)' joined by ', '.
            Message wording other than the stock details is an assumption.
            """)
    @TableTest("""
        Scenario                       | Cart                   | Stock                   | Success? | Message?
        Stock above the quantity       | [Widget: 2]            | [Widget: 5]             | true     | Checkout complete
        Stock equal to the quantity    | [Widget: 5]            | [Widget: 5]             | true     | Checkout complete
        Stock one unit short           | [Widget: 5]            | [Widget: 4]             | false    | Insufficient stock: Widget (requested 5, available 4)
        Only one of two products short | [Widget: 2, Gadget: 3] | [Widget: 10, Gadget: 1] | false    | Insufficient stock: Gadget (requested 3, available 1)
        Both products short            | [Widget: 5, Gadget: 2] | [Widget: 3]             | false    | Insufficient stock: Widget (requested 5, available 3), Gadget (requested 2, available 0)
        Empty cart                     | [:]                    | {[:], [Widget: 5]}      | false    | Cannot check out an empty cart
        """)
    void checksOutOnlyWhenCartIsNotEmptyAndInStock(Cart cart, InventoryService stock,
                                                   boolean success, String message) {
        CheckoutResult result = CartService.checkout(cart, stock);

        assertEquals(success, result.success());
        assertEquals(message, result.message());
    }

    /**
     * Cart cell: each key is a product ID with its quantity, except the key {@code coupon}, which
     * holds the active coupon code. {@code [:]} is an empty cart with no coupon.
     */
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

    /** Coupon cell keys: type (percent, fixed, product), amount, and product for product coupons. */
    @TypeConverter
    public static Coupon parseCoupon(Map<String, String> fields) {
        BigDecimal amount = new BigDecimal(fields.get("amount"));
        return switch (fields.get("type")) {
            case "percent" -> new Coupon(CouponType.PERCENT, amount, null, false);
            case "fixed" -> Coupon.fixed(amount);
            case "product" -> Coupon.productSpecific(fields.get("product"), amount);
            default -> throw new IllegalArgumentException("Unknown coupon type: " + fields.get("type"));
        };
    }

    /** Stock cell: product ID to units on hand; products not listed have none. */
    @TypeConverter
    public static InventoryService parseStock(Map<String, Integer> unitsOnHand) {
        return productId -> unitsOnHand.getOrDefault(productId, 0);
    }
}
