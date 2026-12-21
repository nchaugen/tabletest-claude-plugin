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

/**
 * Tests written ahead of the implementation. Message wording and the assumptions noted in each
 * {@code @Description} are proposals for the implementation to follow, or for the team to change.
 *
 * <p>A cart is written {@code [items: [Widget: 2], coupon: SAVE10]}; {@code [:]} is an empty cart.
 * The catalogue names a product by its id, so "Widget" is both id and name in messages.
 */
public class ShoppingCartTest {

    private static final ProductCatalogue CATALOGUE = ProductCatalogue.from(
            Map.of("Widget", new BigDecimal("10.00"), "Gadget", new BigDecimal("25.00")));

    private static final CouponStore COUPONS = CouponStore.of(
            Map.of("SAVE10", Coupon.percentage(10), "FIVEOFF", Coupon.fixed(new BigDecimal("5.00"))),
            Set.of("STALE"));

    @DisplayName("Adds the requested quantity of a catalogue product to the cart")
    @Description("""
            Catalogue: Widget 10.00, Gadget 25.00. The customer supplies only product and quantity.
            Assumptions: adding a product already in the cart increases its quantity; a quantity
            below 1 is rejected; a failed add leaves the cart as it was.
            """)
    @TableTest("""
        Scenario                  | Cart Before          | Product   | Quantity | Cart After?                          | Success? | Message?
        Product not yet in cart   | [:]                  | Widget    | 2        | [items: [Widget: 2]]                 | true     | Added 2x Widget
        Product already in cart   | [items: [Widget: 1]] | Widget    | 2        | [items: [Widget: 3]]                 | true     | Added 2x Widget
        Other product in cart     | [items: [Widget: 1]] | Gadget    | 1        | [items: [Widget: 1, Gadget: 1]]      | true     | Added 1x Gadget
        Coupon already active     | [coupon: SAVE10]     | Widget    | 1        | [items: [Widget: 1], coupon: SAVE10] | true     | Added 1x Widget
        Product not in catalogue  | [items: [Widget: 1]] | Doohickey | 1        | [items: [Widget: 1]]                 | false    | Unknown product Doohickey
        Smallest invalid quantity | [items: [Widget: 1]] | Widget    | 0        | [items: [Widget: 1]]                 | false    | Quantity must be at least 1
        """)
    void addsProductToCart(Cart cartBefore, String product, int quantity, Cart cartAfter,
                           boolean success, String message) {
        CartResult result = CartService.addItem(cartBefore, product, quantity, CATALOGUE);

        assertEquals(success, result.isSuccess());
        assertEquals(message, result.getMessage());
        assertEquals(cartAfter, cartBefore);
    }

    @DisplayName("Removes a product from the cart")
    @Description("""
            Assumption: removal takes out the whole line, whatever its quantity. Removal has no
            catalogue, so the message names the product by its id.
            """)
    @TableTest("""
        Scenario             | Cart Before                     | Product | Cart After?          | Success? | Message?
        One of several lines | [items: [Widget: 2, Gadget: 1]] | Widget  | [items: [Gadget: 1]] | true     | Removed Widget
        Last line in cart    | [items: [Widget: 1]]            | Widget  | [:]                  | true     | Removed Widget
        Other product only   | [items: [Gadget: 1]]            | Widget  | [items: [Gadget: 1]] | false    | Widget is not in the cart
        Empty cart           | [:]                             | Widget  | [:]                  | false    | Widget is not in the cart
        """)
    void removesProductFromCart(Cart cartBefore, String product, Cart cartAfter,
                                boolean success, String message) {
        CartResult result = CartService.removeItem(cartBefore, product);

        assertEquals(success, result.isSuccess());
        assertEquals(message, result.getMessage());
        assertEquals(cartAfter, cartBefore);
    }

    @DisplayName("Keeps a single active coupon, replaced only by a valid code")
    @Description("""
            Coupon store: SAVE10 (percentage off the cart) and FIVEOFF (fixed amount off) are valid,
            STALE is expired, any other code does not exist. How each coupon type discounts is
            covered by the total table. Assumption: success says only "Coupon applied".
            """)
    @TableTest("""
        Scenario                    | Cart Before          | Code Entered | Cart After?                          | Success? | Message?
        No coupon active yet        | [items: [Widget: 1]] | SAVE10       | [items: [Widget: 1], coupon: SAVE10] | true     | Coupon applied
        Valid code replaces old one | [coupon: SAVE10]     | FIVEOFF      | [coupon: FIVEOFF]                    | true     | Coupon applied
        Expired code                | [coupon: SAVE10]     | STALE        | [coupon: SAVE10]                     | false    | Coupon expired
        Nonexistent code            | [coupon: SAVE10]     | BOGUS        | [coupon: SAVE10]                     | false    | Coupon not found
        """)
    void appliesCouponCode(Cart cartBefore, String codeEntered, Cart cartAfter,
                           boolean success, String message) {
        CartResult result = CartService.applyCoupon(cartBefore, codeEntered, COUPONS);

        assertEquals(success, result.isSuccess());
        assertEquals(message, result.getMessage());
        assertEquals(cartAfter, cartBefore);
    }

    @DisplayName("Fails checkout for an empty cart or stock that falls short")
    @Description("""
            Stock is what the inventory reports per product; a product it does not list has none.
            Shortage details list each short product in cart order as wanted and available.
            Assumption: success says "Checkout complete".
            """)
    @TableTest("""
        Scenario                    | Cart                            | Stock                  | Success? | Message?
        Stock equals quantity       | [items: [Widget: 3]]            | [Widget: 3]            | true     | Checkout complete
        One short of quantity       | [items: [Widget: 3]]            | [Widget: 2]            | false    | Insufficient stock: Widget (wanted 3, available 2)
        Product not stocked at all  | [items: [Widget: 1]]            | [:]                    | false    | Insufficient stock: Widget (wanted 1, available 0)
        One of two lines short      | [items: [Widget: 1, Gadget: 2]] | [Widget: 5, Gadget: 1] | false    | Insufficient stock: Gadget (wanted 2, available 1)
        Every line short            | [items: [Widget: 4, Gadget: 2]] | [Widget: 3, Gadget: 0] | false    | Insufficient stock: Widget (wanted 4, available 3), Gadget (wanted 2, available 0)
        Empty cart, stock available | [:]                             | [Widget: 5]            | false    | Cart is empty
        """)
    void verifiesStockAtCheckout(Cart cart, InventoryService stock, boolean success, String message) {
        CheckoutResult result = CartService.checkout(cart, stock);

        assertEquals(success, result.isSuccess());
        assertEquals(message, result.getMessage());
    }

    @DisplayName("Totals quantity times catalogue price less the coupon discount, never below zero")
    @Description("""
            Assumptions: a product-specific coupon's amount comes off that product's line once, in
            currency, not per unit; a coupon naming a product not in the cart discounts nothing.
            A percentage coupon applies to the whole subtotal.
            """)
    @TableTest("""
        Scenario                                 | Cart                            | Catalogue                      | Coupon        | Total?
        Empty cart                               | [:]                             | [Widget: 10.00, Gadget: 25.00] |               | 0.00
        Several lines, no coupon                 | [items: [Widget: 2, Gadget: 1]] | [Widget: 10.00, Gadget: 25.00] |               | 45.00
        Catalogue price used                     | [items: [Widget: 2, Gadget: 1]] | [Widget: 12.00, Gadget: 20.00] |               | 44.00
        Percentage off whole cart                | [items: [Widget: 2, Gadget: 1]] | [Widget: 10.00, Gadget: 25.00] | 15% off cart  | 38.25
        Everything off by percentage             | [items: [Widget: 2, Gadget: 1]] | [Widget: 10.00, Gadget: 25.00] | 100% off cart | 0.00
        Fixed amount off                         | [items: [Widget: 2, Gadget: 1]] | [Widget: 10.00, Gadget: 25.00] | $5 off cart   | 40.00
        Fixed amount just under subtotal         | [items: [Widget: 2, Gadget: 1]] | [Widget: 10.00, Gadget: 25.00] | $44 off cart  | 1.00
        Fixed amount over subtotal               | [items: [Widget: 2, Gadget: 1]] | [Widget: 10.00, Gadget: 25.00] | $50 off cart  | 0.00
        Product-specific coupon, product in cart | [items: [Widget: 2, Gadget: 1]] | [Widget: 10.00, Gadget: 25.00] | $4 off Widget | 41.00
        Product-specific coupon, product absent  | [items: [Gadget: 1]]            | [Widget: 10.00, Gadget: 25.00] | $4 off Widget | 25.00
        """)
    void calculatesCartTotal(Cart cart, ProductCatalogue catalogue, Coupon coupon, BigDecimal total) {
        BigDecimal actual = CartService.calculateTotal(cart, coupon, catalogue);

        assertEquals(total.stripTrailingZeros(), actual.stripTrailingZeros());
    }

    // --- Type converters: one cell format per domain type, shared by every table above ---

    @TypeConverter
    public static Cart parseCart(Map<String, Object> fields) {
        Map<String, Integer> items = new LinkedHashMap<>();
        if (fields.get("items") instanceof Map<?, ?> lines) {
            lines.forEach((product, quantity) ->
                    items.put(String.valueOf(product), Integer.parseInt(String.valueOf(quantity))));
        }
        Object coupon = fields.get("coupon");
        return new Cart(items, coupon == null ? null : String.valueOf(coupon));
    }

    @TypeConverter
    public static InventoryService parseStock(Map<String, Integer> stock) {
        return productId -> stock.getOrDefault(productId, 0);
    }

    @TypeConverter
    public static ProductCatalogue parseCatalogue(Map<String, BigDecimal> prices) {
        return ProductCatalogue.from(prices);
    }

    /** "15% off cart", "$5 off cart", "$4 off Widget". */
    @TypeConverter
    public static Coupon parseCoupon(String text) {
        String[] words = text.split(" off ");
        String discount = words[0];
        String target = words[1];
        if (discount.endsWith("%")) {
            return Coupon.percentage(Integer.parseInt(discount.substring(0, discount.length() - 1)));
        }
        BigDecimal amount = new BigDecimal(discount.substring(1));
        return target.equals("cart") ? Coupon.fixed(amount) : Coupon.productSpecific(target, amount);
    }
}
