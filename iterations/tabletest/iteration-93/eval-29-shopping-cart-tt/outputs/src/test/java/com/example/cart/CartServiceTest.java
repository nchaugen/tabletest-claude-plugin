package com.example.cart;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import org.junit.jupiter.api.DisplayName;
import org.tabletest.junit.Description;
import org.tabletest.junit.TableTest;
import org.tabletest.junit.TypeConverter;

/**
 * Specification of the shopping cart, written before the implementation exists.
 *
 * <p>Notation shared by every table: a cart is written {@code [Widget: 2, Gadget: 1]} (product
 * ID: quantity; the catalogue uses the product ID as the product name) and an active coupon is
 * the reserved key {@code coupon}, as in {@code [Widget: 2, coupon: SAVE10]}. An empty cart is
 * {@code [:]}. A coupon is written {@code 10% off cart}, {@code $5.00 off cart} or
 * {@code $3.00 off Widget}; {@code (expired)} marks an expired one.
 */
public class CartServiceTest {

    private static final ProductCatalogue CATALOGUE =
            ProductCatalogue.from(Map.of("Widget", new BigDecimal("10.00"), "Gadget", new BigDecimal("25.00")));

    @DisplayName("Adds a catalogue product to the cart at the quantity requested")
    @Description("""
            Catalogue held for every row: Widget 10.00, Gadget 25.00. The customer supplies only the
            product ID and quantity; the price is never an input.
            Assumptions: adding a product already in the cart increases its quantity; a quantity
            below 1 and an unknown product are rejected and leave the cart untouched. Wording of the
            two rejection messages is an assumption (the specification only gives 'Added 2x Widget').
            """)
    @TableTest("""
        Scenario                    | Cart Before                 | Product | Quantity | Success? | Message?                    | Cart After?
        Product not yet in the cart | [:]                         | Widget  | 1        | true     | Added 1x Widget             | [Widget: 1]
        Several units at once       | [Gadget: 1]                 | Widget  | 2        | true     | Added 2x Widget             | [Gadget: 1, Widget: 2]
        Product already in the cart | [Widget: 1]                 | Widget  | 2        | true     | Added 2x Widget             | [Widget: 3]
        Coupon already active       | [Widget: 1, coupon: SAVE10] | Gadget  | 1        | true     | Added 1x Gadget             | [Widget: 1, Gadget: 1, coupon: SAVE10]
        Product not in catalogue    | [Widget: 1]                 | Gizmo   | 1        | false    | Product Gizmo not found     | [Widget: 1]
        Quantity below the minimum  | [Widget: 1]                 | Gadget  | {0, -1}  | false    | Quantity must be at least 1 | [Widget: 1]
        """)
    void addsItem(Cart cartBefore, String product, int quantity, boolean success, String message, Cart cartAfter) {
        CartResult result = CartService.addItem(cartBefore, product, quantity, CATALOGUE);

        assertEquals(success, result.success());
        assertEquals(message, result.message());
        assertEquals(cartAfter, result.cart());
    }

    @DisplayName("Removes a product from the cart, or explains that it is not there")
    @Description("""
            Assumptions: removing deletes the whole line whatever its quantity; the active coupon is
            kept even when the last item is removed; the 'not in the cart' wording is an assumption.
            """)
    @TableTest("""
        Scenario                     | Cart Before                 | Product | Success? | Message?                  | Cart After?
        One of several products      | [Widget: 2, Gadget: 1]      | Widget  | true     | Removed Widget            | [Gadget: 1]
        Last product, coupon active  | [Widget: 1, coupon: SAVE10] | Widget  | true     | Removed Widget            | [coupon: SAVE10]
        Product not in a filled cart | [Widget: 2]                 | Gadget  | false    | Gadget is not in the cart | [Widget: 2]
        """)
    void removesItem(Cart cartBefore, String product, boolean success, String message, Cart cartAfter) {
        CartResult result = CartService.removeItem(cartBefore, product);

        assertEquals(success, result.success());
        assertEquals(message, result.message());
        assertEquals(cartAfter, result.cart());
    }

    @DisplayName("Activates an entered coupon code, replacing the previous one only when the code is valid")
    @Description("""
            The coupon store held for every row: SAVE10 (10% off cart), FIVEOFF ($5.00 off cart),
            WIDGET3 ($3.00 off Widget), OLD10 (10% off cart, expired). Any other code is unknown.
            Assumption: wording of the 'applied' and 'not found' messages ('Coupon expired' is given).
            """)
    @TableTest("""
        Scenario                      | Cart Before                  | Code    | Success? | Message?               | Cart After?
        Percentage, none active       | [Widget: 1]                  | SAVE10  | true     | Coupon SAVE10 applied  | [Widget: 1, coupon: SAVE10]
        Fixed amount replaces another | [Widget: 1, coupon: SAVE10]  | FIVEOFF | true     | Coupon FIVEOFF applied | [Widget: 1, coupon: FIVEOFF]
        Product-specific replaces one | [Widget: 1, coupon: FIVEOFF] | WIDGET3 | true     | Coupon WIDGET3 applied | [Widget: 1, coupon: WIDGET3]
        Expired code, one active      | [Widget: 1, coupon: SAVE10]  | OLD10   | false    | Coupon expired         | [Widget: 1, coupon: SAVE10]
        Unknown code, one active      | [Widget: 1, coupon: SAVE10]  | NOPE    | false    | Coupon not found       | [Widget: 1, coupon: SAVE10]
        Expired code, none active     | [Widget: 1]                  | OLD10   | false    | Coupon expired         | [Widget: 1]
        """)
    void appliesCoupon(Cart cartBefore, String code, boolean success, String message, Cart cartAfter) {
        CouponStore store = parseCouponStore(Map.of(
                "SAVE10", "10% off cart",
                "FIVEOFF", "$5.00 off cart",
                "WIDGET3", "$3.00 off Widget",
                "OLD10", "10% off cart (expired)"));

        CartResult result = CartService.applyCoupon(cartBefore, code, store);

        assertEquals(success, result.success());
        assertEquals(message, result.message());
        assertEquals(cartAfter, result.cart());
    }

    @DisplayName("Fails checkout for an empty cart or when stock falls short, listing each shortfall")
    @Description("""
            Stock lists the units available per product; a product missing from it has none.
            Assumptions: shortfalls are listed in cart order and only for short products; message
            wording other than the shortfall details is an assumption.
            """)
    @TableTest("""
        Scenario                     | Cart                   | Stock                  | Success? | Message?
        Nothing in the cart          | [:]                    | [Widget: 9]            | false    | Cart is empty
        Stock equals the quantity    | [Widget: 3]            | [Widget: 3]            | true     | Checkout complete
        Stock one unit short         | [Widget: 3]            | [Widget: 2]            | false    | Insufficient stock: Widget (requested 3, available 2)
        Product with no stock record | [Gadget: 1]            | [Widget: 9]            | false    | Insufficient stock: Gadget (requested 1, available 0)
        Only one of two is short     | [Widget: 1, Gadget: 2] | [Widget: 5, Gadget: 1] | false    | Insufficient stock: Gadget (requested 2, available 1)
        Both products are short      | [Widget: 4, Gadget: 2] | [Widget: 1, Gadget: 0] | false    | Insufficient stock: Widget (requested 4, available 1), Gadget (requested 2, available 0)
        """)
    void checksOut(Cart cart, InventoryService stock, boolean success, String message) {
        CheckoutResult result = CartService.checkout(cart, stock);

        assertEquals(success, result.success());
        assertEquals(message, result.message());
    }

    @DisplayName("Totals the cart from catalogue prices less the coupon discount, never below zero")
    @Description("""
            Assumptions: a product-specific coupon takes its amount off every unit of that product
            in the cart; a coupon for a product not in the cart discounts nothing; amounts are exact
            to the cent (rounding of percentages is not specified). Totals are compared by value,
            so 45 and 45.00 are equal. A blank coupon means none is active.
            """)
    @TableTest("""
        Scenario                         | Cart                   | Prices                         | Coupon           | Total?
        No coupon                        | [Widget: 2, Gadget: 1] | [Widget: 10.00, Gadget: 25.00] |                  | 45.00
        Empty cart                       | [:]                    | [Widget: 10.00, Gadget: 25.00] |                  | 0.00
        Percentage off the whole cart    | [Widget: 2, Gadget: 1] | [Widget: 10.00, Gadget: 25.00] | 10% off cart     | 40.50
        Fixed amount just under subtotal | [Widget: 2, Gadget: 1] | [Widget: 10.00, Gadget: 25.00] | $44.99 off cart  | 0.01
        Fixed amount just over subtotal  | [Widget: 2, Gadget: 1] | [Widget: 10.00, Gadget: 25.00] | $45.01 off cart  | 0.00
        Product coupon, several units    | [Widget: 3, Gadget: 1] | [Widget: 10.00, Gadget: 25.00] | $3.00 off Widget | 46.00
        Product coupon, product absent   | [Gadget: 1]            | [Widget: 10.00, Gadget: 25.00] | $3.00 off Widget | 25.00
        Repriced catalogue               | [Widget: 2, Gadget: 1] | [Widget: 12.50, Gadget: 25.00] | 10% off cart     | 45.00
        """)
    void calculatesTotal(Cart cart, ProductCatalogue prices, Coupon coupon, BigDecimal total) {
        BigDecimal actual = CartService.calculateTotal(cart, coupon, prices);

        assertEquals(0, total.compareTo(actual), "expected " + total + " but was " + actual);
    }

    // --- converters shared by all tables -------------------------------------------------

    @TypeConverter
    public static Cart parseCart(Map<String, String> entries) {
        Map<String, Integer> items = new LinkedHashMap<>();
        String coupon = null;
        for (Map.Entry<String, String> entry : entries.entrySet()) {
            if (entry.getKey().equals("coupon")) {
                coupon = entry.getValue();
            } else {
                items.put(entry.getKey(), Integer.parseInt(entry.getValue()));
            }
        }
        return new Cart(items, coupon);
    }

    @TypeConverter
    public static Coupon parseCoupon(String text) {
        boolean expired = text.endsWith("(expired)");
        String[] parts = text.replace("(expired)", "").trim().split(" off ");
        String discount = parts[0];
        String target = parts[1];
        Coupon coupon;
        if (discount.endsWith("%")) {
            coupon = Coupon.percentage(Integer.parseInt(discount.substring(0, discount.length() - 1)));
        } else if (target.equals("cart")) {
            coupon = Coupon.fixed(new BigDecimal(discount.substring(1)));
        } else {
            coupon = Coupon.productSpecific(target, new BigDecimal(discount.substring(1)));
        }
        return new Coupon(coupon.type(), coupon.amount(), coupon.targetProductId(), expired);
    }

    @TypeConverter
    public static ProductCatalogue parseCatalogue(Map<String, String> prices) {
        Map<String, BigDecimal> parsed = new LinkedHashMap<>();
        prices.forEach((id, price) -> parsed.put(id, new BigDecimal(price)));
        return ProductCatalogue.from(parsed);
    }

    @TypeConverter
    public static InventoryService parseInventory(Map<String, String> stock) {
        return productId -> Integer.parseInt(stock.getOrDefault(productId, "0"));
    }

    private static CouponStore parseCouponStore(Map<String, String> coupons) {
        Map<String, Coupon> available = new LinkedHashMap<>();
        Set<String> expired = new TreeSet<>();
        coupons.forEach((code, text) -> {
            available.put(code, parseCoupon(text));
            if (text.endsWith("(expired)")) {
                expired.add(code);
            }
        });
        return CouponStore.of(available, expired);
    }
}
