package com.example.orders;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.Collection;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import org.tabletest.junit.Description;
import org.tabletest.junit.TableTest;
import org.tabletest.junit.TypeConverter;
import org.junit.jupiter.api.DisplayName;

/**
 * Specifies how {@link OrderSplitter} divides an order into shipments.
 *
 * <p>Notation shared by every table:
 * <ul>
 *   <li>Order item: {@code [product: camera-body, fulfillment: PICKUP, address: Office]};
 *       fulfillment defaults to DELIVERY, address to Home (pickup items have none), quantity is 1.</li>
 *   <li>Stock: {@code [W1: [camera-body: IN_STOCK], W2: [...]]}, warehouse then product then status.</li>
 *   <li>Shipment: {@code [warehouse: W1, availability: IMMEDIATE, products: {a, b}]}; type defaults to
 *       DELIVERY, address to Home (none for pickup), warehouse to W1, availability to IMMEDIATE.</li>
 * </ul>
 */
public class OrderSplitterTest {

    private final OrderSplitter splitter = new OrderSplitter();

    @DisplayName("Separates delivery items from pickup items")
    @Description("""
        Stock is held constant: every product is in stock at W1. Shipments are compared as a set,
        so their order is not part of the rule; the number of shipments is checked as well.
        """)
    @TableTest("""
        Scenario                     | Order Items                                                                 | Stock                                 | Shipments?
        Delivery and pickup          | [[product: book], [product: mug, fulfillment: PICKUP]]                      | [W1: [book: IN_STOCK, mug: IN_STOCK]] | {[products: {book}], [type: PICKUP, products: {mug}]}
        Only pickup items            | [[product: book, fulfillment: PICKUP], [product: mug, fulfillment: PICKUP]] | [W1: [book: IN_STOCK, mug: IN_STOCK]] | {[type: PICKUP, products: {book, mug}]}
        Only delivery to one address | [[product: book], [product: mug]]                                           | [W1: [book: IN_STOCK, mug: IN_STOCK]] | {[products: {book, mug}]}
        """)
    void separatesDeliveryFromPickup(Order order, WarehouseInventory stock, Set<ShipmentSpec> shipments) {
        assertShipments(shipments, splitter.splitOrder(order, stock));
    }

    @DisplayName("Separates deliveries to different addresses")
    @Description("""
        Stock is held constant: every product is in stock at W1.
        """)
    @TableTest("""
        Scenario        | Order Items                                                                                       | Stock                                                | Shipments?
        Two addresses   | [[product: book, address: Home], [product: mug, address: Office]]                                 | [W1: [book: IN_STOCK, mug: IN_STOCK]]                | {[address: Home, products: {book}], [address: Office, products: {mug}]}
        Same address    | [[product: book, address: Office], [product: mug, address: Office]]                               | [W1: [book: IN_STOCK, mug: IN_STOCK]]                | {[address: Office, products: {book, mug}]}
        Three addresses | [[product: book, address: Home], [product: mug, address: Office], [product: pen, address: Depot]] | [W1: [book: IN_STOCK, mug: IN_STOCK, pen: IN_STOCK]] | {[address: Home, products: {book}], [address: Office, products: {mug}], [address: Depot, products: {pen}]}
        """)
    void separatesDeliveriesByAddress(Order order, WarehouseInventory stock, Set<ShipmentSpec> shipments) {
        assertShipments(shipments, splitter.splitOrder(order, stock));
    }

    @DisplayName("Ships in-stock items immediately without waiting for unavailable ones")
    @Description("""
        Assumption: backordered and pre-ordered items both ship when available, and items waiting
        at the same warehouse share one WHEN_AVAILABLE shipment.
        """)
    @TableTest("""
        Scenario                           | Order Items                        | Stock                                       | Shipments?
        All in stock                       | [[product: book], [product: mug]]  | [W1: [book: IN_STOCK, mug: IN_STOCK]]       | {[products: {book, mug}]}
        Backordered item with one in stock | [[product: book], [product: mug]]  | [W1: [book: IN_STOCK, mug: BACKORDERED]]    | {[products: {book}], [availability: WHEN_AVAILABLE, products: {mug}]}
        Pre-ordered item with one in stock | [[product: book], [product: game]] | [W1: [book: IN_STOCK, game: PRE_ORDERED]]   | {[products: {book}], [availability: WHEN_AVAILABLE, products: {game}]}
        Backordered and pre-ordered items  | [[product: mug], [product: game]]  | [W1: [mug: BACKORDERED, game: PRE_ORDERED]] | {[availability: WHEN_AVAILABLE, products: {mug, game}]}
        """)
    void shipsInStockItemsImmediately(Order order, WarehouseInventory stock, Set<ShipmentSpec> shipments) {
        assertShipments(shipments, splitter.splitOrder(order, stock));
    }

    @DisplayName("Covers the order from the fewest warehouses")
    @Description("""
        All items are in stock and go to one address. Open question: which warehouse ships an item
        that several of the chosen warehouses stock is not specified, so rows avoid that overlap.
        """)
    @TableTest("""
        Scenario                                   | Order Items                                                                          | Stock                                                                                                                                                | Shipments?
        One warehouse stocks everything            | [[product: a], [product: b], [product: c]]                                           | [W1: [a: IN_STOCK, b: IN_STOCK, c: IN_STOCK], W2: [a: IN_STOCK]]                                                                                     | {[warehouse: W1, products: {a, b, c}]}
        Item stocked only elsewhere                | [[product: a], [product: b]]                                                         | [W1: [a: IN_STOCK], W2: [b: IN_STOCK]]                                                                                                               | {[warehouse: W1, products: {a}], [warehouse: W2, products: {b}]}
        Largest warehouse is not part of best pair | [[product: a], [product: b], [product: c], [product: d], [product: e], [product: f]] | [W1: [a: IN_STOCK, b: IN_STOCK, d: IN_STOCK, e: IN_STOCK], W2: [a: IN_STOCK, b: IN_STOCK, c: IN_STOCK], W3: [d: IN_STOCK, e: IN_STOCK, f: IN_STOCK]] | {[warehouse: W2, products: {a, b, c}], [warehouse: W3, products: {d, e, f}]}
        """)
    void minimisesShipmentCount(Order order, WarehouseInventory stock, Set<ShipmentSpec> shipments) {
        assertShipments(shipments, splitter.splitOrder(order, stock));
    }

    @DisplayName("Keeps companion products together when the shipment count allows")
    @Description("""
        camera-body and lens are companions in every row. Assumption: minimising the shipment count
        takes precedence; companions are only kept together among the covers with the fewest shipments
        (open question: should a companion pair ever justify an extra shipment?).
        """)
    @TableTest("""
        Scenario                                  | Order Items                                                  | Stock                                                                                        | Shipments?
        Both stocked at one warehouse             | [[product: camera-body], [product: lens]]                    | [W1: [camera-body: IN_STOCK, lens: IN_STOCK]]                                                | {[warehouse: W1, products: {camera-body, lens}]}
        Same count either way, pair can be united | [[product: camera-body], [product: lens], [product: tripod]] | [W1: [camera-body: IN_STOCK, tripod: IN_STOCK], W2: [camera-body: IN_STOCK, lens: IN_STOCK]] | {[warehouse: W2, products: {camera-body, lens}], [warehouse: W1, products: {tripod}]}
        Stocked at different warehouses           | [[product: camera-body], [product: lens]]                    | [W1: [camera-body: IN_STOCK], W2: [lens: IN_STOCK]]                                          | {[warehouse: W1, products: {camera-body}], [warehouse: W2, products: {lens}]}
        """)
    void shipsCompanionsFromTheSameWarehouse(Order order, WarehouseInventory stock, Set<ShipmentSpec> shipments) {
        assertShipments(shipments, splitter.splitOrder(order, stock));
    }

    private static void assertShipments(Set<ShipmentSpec> expected, List<Shipment> actual) {
        Set<ShipmentSpec> actualSpecs = actual.stream().map(ShipmentSpec::of).collect(Collectors.toSet());
        assertEquals(expected, actualSpecs);
        assertEquals(expected.size(), actual.size());
    }

    // ---- converters: one per target type ----

    @TypeConverter
    public static Order parseOrder(List<Map<String, String>> items) {
        List<OrderItem> orderItems = items.stream().map(OrderSplitterTest::toItem).toList();
        return new Order(orderItems, List.of(List.of("camera-body", "lens")));
    }

    @TypeConverter
    public static WarehouseInventory parseInventory(Map<String, Map<String, String>> stock) {
        WarehouseInventory inventory = new WarehouseInventory();
        stock.forEach((warehouse, products) -> products.forEach(
                (product, status) -> inventory.addStock(warehouse, product, StockStatus.valueOf(status))));
        inventory.addCompanionGroup(Set.of("camera-body", "lens"));
        return inventory;
    }

    @TypeConverter
    public static ShipmentSpec parseShipment(Map<String, Object> fields) {
        FulfillmentType type = FulfillmentType.valueOf((String) fields.getOrDefault("type", "DELIVERY"));
        String address = type == FulfillmentType.PICKUP ? null : (String) fields.getOrDefault("address", "Home");
        return new ShipmentSpec(
                type,
                address,
                (String) fields.getOrDefault("warehouse", "W1"),
                Availability.valueOf((String) fields.getOrDefault("availability", "IMMEDIATE")),
                new HashSet<>((Collection<String>) fields.get("products")));
    }

    private static OrderItem toItem(Map<String, String> fields) {
        FulfillmentType type = FulfillmentType.valueOf(fields.getOrDefault("fulfillment", "DELIVERY"));
        String address = type == FulfillmentType.PICKUP ? null : fields.getOrDefault("address", "Home");
        return new OrderItem(fields.get("product"), 1, type, address);
    }

    /** What a reader sees of a shipment; the address is that of its items. */
    public record ShipmentSpec(
            FulfillmentType type, String address, String warehouse, Availability availability, Set<String> products) {

        static ShipmentSpec of(Shipment shipment) {
            return new ShipmentSpec(
                    shipment.getFulfillmentType(),
                    shipment.getItems().isEmpty() ? null : shipment.getItems().get(0).getDeliveryAddress(),
                    shipment.getWarehouseId(),
                    shipment.getAvailability(),
                    new HashSet<>(shipment.productIds()));
        }
    }
}
