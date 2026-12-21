package com.example.cart;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.junit.jupiter.api.DisplayName;
import org.tabletest.junit.Description;
import org.tabletest.junit.TableTest;
import org.tabletest.junit.TypeConverter;

public class ShoppingCartTest {

    // ---------------------------------------------------------------- add item

    @DisplayName("Adds a catalogue product to the cart at the catalogue price")
    @Description("""
            The customer supplies only a product ID and a quantity; prices are never an input.
            Assumption: adding a product already in the cart increases its quantity.
            Assumption: a failed operation returns the cart unchanged.
            Open: the exact wording of the messages is a proposal.
            """)
    @TableTest("""
        Scenario                       | Cart Before            | Catalogue                    | Product  | Quantity | Success? | Message?                    | Cart After?
        Product not yet in cart        | [:]                    | [Widget: 9.99, Gadget: 5.00] | Widget   | 2        | true     | Added 2x Widget             | [Widget: 2]
        Product already in cart        | [Widget: 1, Gadget: 1] | [Widget: 9.99, Gadget: 5.00] | Widget   | 2        | true     | Added 2x Widget             | [Widget: 3, Gadget: 1]
        Product missing from catalogue | [Widget: 1]            | [Widget: 9.99, Gadget: 5.00] | Sprocket | 1        | false    | Unknown product Sprocket    | [Widget: 1]
        Zero quantity                  | [Widget: 1]            | [Widget: 9.99, Gadget: 5.00] | Gadget   | 0        | false    | Quantity must be at least 1 | [Widget: 1]
        """)
    void addsCatalogueProductToCart(Cart cartBefore, ProductCatalogue catalogue, String product, int quantity,
            boolean success, String message, Cart cartAfter) {
        CartResult result = CartService.addItem(cartBefore, product, quantity, catalogue);
        assertResult(result, success, message, cartAfter);
    }

    // ------------------------------------------------------------ remove item

    @DisplayName("Removes a product from the cart, or reports that it is not there")
    @Description("""
            Assumption: removing takes the whole line, whatever its quantity, and leaves the active coupon alone.
            """)
    @TableTest("""
        Scenario                   | Cart Before                            | Product | Success? | Message?                  | Cart After?
        One line among several     | [Widget: 2, Gadget: 1]                 | Widget  | true     | Removed Widget            | [Gadget: 1]
        Only line in the cart      | [Widget: 2]                            | Widget  | true     | Removed Widget            | [:]
        Active coupon on the cart  | [Widget: 2, Gadget: 1, coupon: SAVE10] | Gadget  | true     | Removed Gadget            | [Widget: 2, coupon: SAVE10]
        Other products in the cart | [Widget: 2]                            | Gadget  | false    | Gadget is not in the cart | [Widget: 2]
        Empty cart                 | [:]                                    | Gadget  | false    | Gadget is not in the cart | [:]
        """)
    void removesProductFromCart(Cart cartBefore, String product, boolean success, String message, Cart cartAfter) {
        CartResult result = CartService.removeItem(cartBefore, product);
        assertResult(result, success, message, cartAfter);
    }

    // ----------------------------------------------------------------- coupons

    @DisplayName("Activates a valid coupon code, replacing any active coupon")
    @Description("""
            Coupon notation: '10% off cart' (percentage), '$5.00 off cart' (fixed),
            '$2.00 off Widget' (product-specific); 'expired' marks a code that has lapsed.
            Only one coupon is active at a time.
            """)
    @TableTest("""
        Scenario              | Cart Before                 | Coupon Store                                 | Code   | Success? | Message?              | Cart After?
        No coupon active      | [Widget: 1]                 | [SAVE10: 10% off cart, SAVE20: 20% off cart] | SAVE10 | true     | Applied coupon SAVE10 | [Widget: 1, coupon: SAVE10]
        Another coupon active | [Widget: 1, coupon: SAVE10] | [SAVE10: 10% off cart, SAVE20: 20% off cart] | SAVE20 | true     | Applied coupon SAVE20 | [Widget: 1, coupon: SAVE20]
        """)
    void activatesValidCoupon(Cart cartBefore, CouponStore couponStore, String code, boolean success,
            String message, Cart cartAfter) {
        CartResult result = CartService.applyCoupon(cartBefore, code, couponStore);
        assertResult(result, success, message, cartAfter);
    }

    @DisplayName("Rejects an expired or unknown coupon code and keeps the active coupon")
    @TableTest("""
        Scenario          | Cart Before                 | Coupon Store                           | Code  | Success? | Message?         | Cart After?
        Expired code      | [Widget: 1, coupon: SAVE10] | [SAVE10: 10% off cart, OLD20: expired] | OLD20 | false    | Coupon expired   | [Widget: 1, coupon: SAVE10]
        Code not in store | [Widget: 1, coupon: SAVE10] | [SAVE10: 10% off cart, OLD20: expired] | BOGUS | false    | Coupon not found | [Widget: 1, coupon: SAVE10]
        """)
    void rejectsExpiredOrUnknownCoupon(Cart cartBefore, CouponStore couponStore, String code, boolean success,
            String message, Cart cartAfter) {
        CartResult result = CartService.applyCoupon(cartBefore, code, couponStore);
        assertResult(result, success, message, cartAfter);
    }

    // ---------------------------------------------------------------- checkout

    @DisplayName("Checks out only a non-empty cart whose products are all in stock")
    @Description("""
            Shortages are listed in cart order, only for short products. A product the inventory does not
            list has no stock.
            """)
    @TableTest("""
        Scenario                     | Cart Before            | Stock                  | Success? | Message?
        Stock equals requested       | [Widget: 2]            | [Widget: 2]            | true     | Order placed
        One unit short               | [Widget: 3]            | [Widget: 2]            | false    | Insufficient stock: Widget (requested 3, available 2)
        One of two products short    | [Widget: 1, Gadget: 3] | [Widget: 5, Gadget: 2] | false    | Insufficient stock: Gadget (requested 3, available 2)
        Several products short       | [Widget: 4, Gadget: 3] | [Widget: 1, Gadget: 2] | false    | Insufficient stock: Widget (requested 4, available 1), Gadget (requested 3, available 2)
        Product unknown to inventory | [Widget: 1, Gadget: 1] | [Widget: 5]            | false    | Insufficient stock: Gadget (requested 1, available 0)
        Nothing in the cart          | [:]                    | [Widget: 10]           | false    | Cart is empty
        """)
    void checksOutWhenStockCoversCart(Cart cartBefore, InventoryService stock, boolean success, String message) {
        CheckoutResult result = CartService.checkout(cartBefore, stock);
        assertAll(
                () -> assertEquals(success, result.success()),
                () -> assertEquals(message, result.message()));
    }

    // ------------------------------------------------------------------- total

    @DisplayName("Totals the cart as quantity times catalogue price for each line")
    @Description("""
            No coupon is active in any row. Totals are compared by numeric value, so 36.5 equals 36.50.
            """)
    @TableTest("""
        Scenario                | Cart                   | Catalogue                     | Total?
        Empty cart              | [:]                    | [Widget: 10.00, Gadget: 5.50] | 0.00
        One line, several units | [Widget: 3]            | [Widget: 10.00, Gadget: 5.50] | 30.00
        Several lines           | [Widget: 2, Gadget: 3] | [Widget: 10.00, Gadget: 5.50] | 36.50
        Catalogue price changed | [Widget: 3]            | [Widget: 12.00, Gadget: 5.50] | 36.00
        """)
    void totalsCartFromCataloguePrices(Cart cart, ProductCatalogue catalogue, BigDecimal total) {
        assertTotal(total, CartService.calculateTotal(cart, null, catalogue));
    }

    @DisplayName("Subtracts the active coupon's discount from the total, never going below zero")
    @Description("""
            Assumption: a product-specific coupon takes its amount off that product's line once, regardless of
            quantity, and is not capped at the line value; only the cart total is floored at zero.
            A product-specific coupon for a product not in the cart gives no discount.
            Open: rounding of percentage discounts is unspecified, so all amounts here divide exactly.
            """)
    @TableTest("""
        Scenario                              | Cart                   | Catalogue                     | Coupon                             | Total?
        Percentage off whole cart             | [Widget: 3, Gadget: 2] | [Widget: 10.00, Gadget: 5.00] | 10% off cart                       | 36.00
        Percentage taking everything          | [Widget: 3, Gadget: 2] | [Widget: 10.00, Gadget: 5.00] | 100% off cart                      | 0.00
        Fixed amount off whole cart           | [Widget: 3, Gadget: 2] | [Widget: 10.00, Gadget: 5.00] | $5.00 off cart                     | 35.00
        Product coupon on a multi-unit line   | [Widget: 3, Gadget: 2] | [Widget: 10.00, Gadget: 5.00] | $2.00 off Widget                   | 38.00
        Product coupon larger than its line   | [Widget: 3, Gadget: 2] | [Widget: 10.00, Gadget: 5.00] | $15.00 off Gadget                  | 25.00
        Product coupon for absent product     | [Widget: 3, Gadget: 2] | [Widget: 10.00, Gadget: 5.00] | $2.00 off Sprocket                 | 40.00
        Discount one cent under subtotal      | [Widget: 3, Gadget: 2] | [Widget: 10.00, Gadget: 5.00] | $39.99 off cart                    | 0.01
        Discount reaching or passing subtotal | [Widget: 3, Gadget: 2] | [Widget: 10.00, Gadget: 5.00] | {$40.00 off cart, $45.00 off cart} | 0.00
        """)
    void subtractsCouponDiscountFromTotal(Cart cart, ProductCatalogue catalogue, Coupon coupon, BigDecimal total) {
        assertTotal(total, CartService.calculateTotal(cart, coupon, catalogue));
    }

    // ----------------------------------------------------------------- helpers

    private static void assertResult(CartResult result, boolean success, String message, Cart cartAfter) {
        assertAll(
                () -> assertEquals(success, result.success()),
                () -> assertEquals(message, result.message()),
                () -> assertEquals(cartAfter, result.cart()));
    }

    private static void assertTotal(BigDecimal expected, BigDecimal actual) {
        assertEquals(0, expected.compareTo(actual), "expected " + expected + " but was " + actual);
    }

    // -------------------------------------------------------------- converters

    /** Keys are product IDs mapped to quantities; the key 'coupon' holds the active coupon code. */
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
    public static ProductCatalogue parseCatalogue(Map<String, String> prices) {
        Map<String, BigDecimal> parsed = new HashMap<>();
        prices.forEach((id, price) -> parsed.put(id, new BigDecimal(price)));
        return ProductCatalogue.from(parsed);
    }

    @TypeConverter
    public static InventoryService parseInventory(Map<String, String> stock) {
        return productId -> Integer.parseInt(stock.getOrDefault(productId, "0"));
    }

    @TypeConverter
    public static CouponStore parseCouponStore(Map<String, String> entries) {
        Map<String, Coupon> available = new HashMap<>();
        Set<String> expired = new HashSet<>();
        entries.forEach((code, description) -> {
            if (description.equals("expired")) {
                expired.add(code);
            } else {
                available.put(code, parseCoupon(description));
            }
        });
        return CouponStore.of(available, expired);
    }

    private static final Pattern COUPON = Pattern.compile("(?:(\\d+)%|\\$(\\d+\\.\\d{2})) off (.+)");

    @TypeConverter
    public static Coupon parseCoupon(String description) {
        Matcher matcher = COUPON.matcher(description);
        if (!matcher.matches()) {
            throw new IllegalArgumentException("Unrecognised coupon: " + description);
        }
        if (matcher.group(1) != null) {
            return Coupon.percentage(Integer.parseInt(matcher.group(1)));
        }
        BigDecimal amount = new BigDecimal(matcher.group(2));
        String target = matcher.group(3);
        return target.equals("cart") ? Coupon.fixed(amount) : Coupon.productSpecific(target, amount);
    }
}
