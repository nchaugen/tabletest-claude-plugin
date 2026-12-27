package com.example.cart;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import org.junit.jupiter.api.DisplayName;
import org.tabletest.junit.Description;
import org.tabletest.junit.TableTest;
import org.tabletest.junit.TypeConverter;

public class ShoppingCartTest {

    @DisplayName("Adds a catalogue product to the cart at the catalogue price")
    @Description("""
        The catalogue stocks widget (Widget) and gadget (Gadget). Customers supply only a product ID and
        a quantity, never a price. A cart cell lists quantities per product ID.
        Assumptions: adding a product already in the cart increases its quantity; an unknown product
        or a quantity below 1 is refused and leaves the cart unchanged.
        """)
    @TableTest("""
        Scenario                   | Cart Before | Product ID | Quantity | Added? | Message?                    | Cart After?
        Empty cart                 | [:]         | widget     | 2        | true   | Added 2x Widget             | [widget: 2]
        Different product in cart  | [widget: 1] | gadget     | 3        | true   | Added 3x Gadget             | [widget: 1, gadget: 3]
        Same product already there | [widget: 1] | widget     | 2        | true   | Added 2x Widget             | [widget: 3]
        Product not in catalogue   | [widget: 1] | sprocket   | 1        | false  | Unknown product: sprocket   | [widget: 1]
        Quantity below one         | [widget: 1] | gadget     | {0, -1}  | false  | Quantity must be at least 1 | [widget: 1]
        """)
    void addsProductToCart(Cart cartBefore, String productId, int quantity,
                           boolean added, String message, Cart cartAfter) {
        CartResult result = CartService.addItem(cartBefore, productId, quantity, catalogue());

        assertAll(
                () -> assertEquals(added, result.success()),
                () -> assertEquals(message, result.message()),
                () -> assertEquals(cartAfter, result.cart()));
    }

    @DisplayName("Removes a product from the cart")
    @Description("""
        Remove messages name the product by its ID because removal is not given the catalogue.
        Assumption: removal takes the whole line, whatever its quantity.
        """)
    @TableTest("""
        Scenario              | Cart Before            | Product ID | Removed? | Message?                   | Cart After?
        Only item in the cart | [widget: 2]            | widget     | true     | Removed widget             | [:]
        One of several items  | [widget: 2, gadget: 1] | widget     | true     | Removed widget             | [gadget: 1]
        Product not in cart   | [widget: 2]            | gadget     | false    | gadget is not in your cart | [widget: 2]
        Empty cart            | [:]                    | widget     | false    | widget is not in your cart | [:]
        """)
    void removesProductFromCart(Cart cartBefore, String productId,
                                boolean removed, String message, Cart cartAfter) {
        CartResult result = CartService.removeItem(cartBefore, productId);

        assertAll(
                () -> assertEquals(removed, result.success()),
                () -> assertEquals(message, result.message()),
                () -> assertEquals(cartAfter, result.cart()));
    }

    @DisplayName("Replaces the active coupon only when the new code is valid")
    @Description("""
        The coupon store holds SAVE10 (percentage), FIVEOFF (fixed amount), WIDGET3 (product-specific)
        and OLD (expired). A cart cell's coupon key is the code of its active coupon.
        """)
    @TableTest("""
        Scenario                    | Cart Before      | Code    | Applied? | Message?               | Cart After?
        Percentage coupon, none yet | [widget: 1]      | SAVE10  | true     | Coupon SAVE10 applied  | [widget: 1, coupon: SAVE10]
        Fixed coupon, none yet      | [widget: 1]      | FIVEOFF | true     | Coupon FIVEOFF applied | [widget: 1, coupon: FIVEOFF]
        Product coupon, none yet    | [widget: 1]      | WIDGET3 | true     | Coupon WIDGET3 applied | [widget: 1, coupon: WIDGET3]
        Another coupon is active    | [coupon: SAVE10] | FIVEOFF | true     | Coupon FIVEOFF applied | [coupon: FIVEOFF]
        Code past its expiry        | [coupon: SAVE10] | OLD     | false    | Coupon expired         | [coupon: SAVE10]
        Code the store lacks        | [coupon: SAVE10] | BOGUS   | false    | Coupon not found       | [coupon: SAVE10]
        """)
    void appliesCouponReplacingTheActiveOne(Cart cartBefore, String code,
                                            boolean applied, String message, Cart cartAfter) {
        CartResult result = CartService.applyCoupon(cartBefore, code, couponStore());

        assertAll(
                () -> assertEquals(applied, result.success()),
                () -> assertEquals(message, result.message()),
                () -> assertEquals(cartAfter, result.cart()));
    }

    @DisplayName("Refuses checkout for an empty cart or one that exceeds stock")
    @Description("""
        Stock lists units available per product ID; a product it omits has none.
        The shortage message lists every short product in cart order, with the quantity requested
        and the quantity available, and leaves out products that are fully stocked.
        """)
    @TableTest("""
        Scenario                    | Cart                            | Stock                  | Checked Out? | Message?
        Plenty in stock             | [widget: 2]                     | [widget: 5]            | true         | Order placed
        Exactly the stock available | [widget: 2]                     | [widget: 2]            | true         | Order placed
        One unit short              | [widget: 3]                     | [widget: 2]            | false        | Insufficient stock: widget (requested 3, available 2)
        Several products short      | [widget: 3, gadget: 1, bolt: 2] | [widget: 1, gadget: 5] | false        | Insufficient stock: widget (requested 3, available 1), bolt (requested 2, available 0)
        Nothing in the cart         | [:]                             | [widget: 5]            | false        | Your cart is empty
        """)
    void checksStockAtCheckout(Cart cart, InventoryService stock, boolean checkedOut, String message) {
        CheckoutResult result = CartService.checkout(cart, stock);

        assertAll(
                () -> assertEquals(checkedOut, result.success()),
                () -> assertEquals(message, result.message()));
    }

    @DisplayName("Totals the cart from catalogue prices less the coupon discount")
    @Description("""
        Totals are compared by numeric value, not scale. Assumptions (open questions): a percentage
        discount rounds half-up to the cent; a product-specific coupon takes its amount off that
        product's line once, never more than the line is worth, and does nothing if the product is
        not in the cart; the total never drops below zero.
        """)
    @TableTest("""
        Scenario                          | Cart                   | Prices                         | Coupon            | Total?
        Empty cart                        | [:]                    | [widget: 10.00]                |                   | 0.00
        One line                          | [widget: 2]            | [widget: 10.00]                |                   | 20.00
        Several lines                     | [widget: 2, gadget: 1] | [widget: 10.00, gadget: 25.00] |                   | 45.00
        Catalogue price changes           | [widget: 2]            | [widget: 12.50]                |                   | 25.00
        Percentage off whole cart         | [widget: 2, gadget: 1] | [widget: 10.00, gadget: 25.00] | 10% off           | 40.50
        Percentage rounds to the cent     | [widget: 1]            | [widget: 10.05]                | 10% off           | 9.05
        Fixed amount off whole cart       | [widget: 2, gadget: 1] | [widget: 10.00, gadget: 25.00] | $5.00 off         | 40.00
        Fixed amount just under the total | [widget: 2, gadget: 1] | [widget: 10.00, gadget: 25.00] | $44.99 off        | 0.01
        Fixed amount just over the total  | [widget: 2, gadget: 1] | [widget: 10.00, gadget: 25.00] | $45.01 off        | 0.00
        Product discount on a cart line   | [widget: 1, gadget: 1] | [widget: 10.00, gadget: 25.00] | $3.00 off widget  | 32.00
        Product discount over the line    | [widget: 1, gadget: 1] | [widget: 10.00, gadget: 25.00] | $15.00 off widget | 25.00
        Product discount, product absent  | [gadget: 1]            | [widget: 10.00, gadget: 25.00] | $3.00 off widget  | 25.00
        """)
    void totalsCartAfterDiscount(Cart cart, ProductCatalogue prices, Coupon coupon, BigDecimal total) {
        BigDecimal actual = CartService.calculateTotal(cart, coupon, prices);

        assertEquals(0, total.compareTo(actual), () -> "expected " + total + " but was " + actual);
    }

    // ---- fixtures ----

    private static ProductCatalogue catalogue() {
        return parseProductCatalogue(Map.of("widget", "10.00", "gadget", "25.00"));
    }

    private static CouponStore couponStore() {
        return CouponStore.of(
                Map.of(
                        "SAVE10", Coupon.percentage(10),
                        "FIVEOFF", Coupon.fixed(new BigDecimal("5.00")),
                        "WIDGET3", Coupon.productSpecific("widget", new BigDecimal("3.00"))),
                Set.of("OLD"));
    }

    // ---- converters ----

    @TypeConverter
    public static Cart parseCart(Map<String, String> cell) {
        Map<String, Integer> items = new LinkedHashMap<>();
        String coupon = null;
        for (Map.Entry<String, String> entry : cell.entrySet()) {
            if (entry.getKey().equals("coupon")) {
                coupon = entry.getValue();
            } else {
                items.put(entry.getKey(), Integer.parseInt(entry.getValue()));
            }
        }
        return new Cart(items, coupon);
    }

    @TypeConverter
    public static ProductCatalogue parseProductCatalogue(Map<String, String> prices) {
        return productId -> Optional.ofNullable(prices.get(productId))
                .map(price -> new Product(
                        productId,
                        productId.substring(0, 1).toUpperCase() + productId.substring(1),
                        new BigDecimal(price)));
    }

    @TypeConverter
    public static InventoryService parseInventory(Map<String, String> stock) {
        return productId -> Integer.parseInt(stock.getOrDefault(productId, "0"));
    }

    /** "10% off", "$5.00 off", or "$3.00 off widget" for a product-specific coupon. */
    @TypeConverter
    public static Coupon parseCoupon(String cell) {
        String[] words = cell.split(" ");
        if (words[0].endsWith("%")) {
            return Coupon.percentage(Integer.parseInt(words[0].substring(0, words[0].length() - 1)));
        }
        BigDecimal amount = new BigDecimal(words[0].substring(1)).setScale(2, RoundingMode.UNNECESSARY);
        return words.length == 3 ? Coupon.productSpecific(words[2], amount) : Coupon.fixed(amount);
    }
}
