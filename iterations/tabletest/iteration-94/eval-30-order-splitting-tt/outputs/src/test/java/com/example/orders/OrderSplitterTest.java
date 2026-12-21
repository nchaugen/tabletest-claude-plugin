package com.example.orders;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import org.junit.jupiter.api.DisplayName;
import org.tabletest.junit.Description;
import org.tabletest.junit.TableTest;
import org.tabletest.junit.TypeConverter;

/**
 * Specifies how {@link OrderSplitter} divides an order into shipments.
 *
 * <p>Fixed for every table: each item has quantity 1; the only companion pair is camera + lens
 * (registered on both the order and the inventory); the order of shipments, and of products within
 * a shipment, is not part of the behaviour.
 */
public class OrderSplitterTest {

    private final OrderSplitter splitter = new OrderSplitter();

    @DisplayName("Separates items by fulfillment type and delivery address")
    @Description("""
        One warehouse stocks every product, so only fulfillment type and address can split the
        order. Pickup items have no delivery address.
        """)
    @TableTest("""
        Scenario                     | Items                                                                                                           | Stock                                                    | Shipments?
        Same address                 | [[product: shirt, address: 12 Elm St], [product: hat, address: 12 Elm St]]                                      | [north: [shirt: IN_STOCK, hat: IN_STOCK]]                | {{shirt, hat}}
        Different addresses          | [[product: shirt, address: 12 Elm St], [product: hat, address: 7 Oak Ave]]                                      | [north: [shirt: IN_STOCK, hat: IN_STOCK]]                | {{shirt}, {hat}}
        Delivery and pickup          | [[product: shirt, address: 12 Elm St], [product: hat, fulfillment: PICKUP]]                                     | [north: [shirt: IN_STOCK, hat: IN_STOCK]]                | {{shirt}, {hat}}
        Pickups only                 | [[product: shirt, fulfillment: PICKUP], [product: hat, fulfillment: PICKUP]]                                    | [north: [shirt: IN_STOCK, hat: IN_STOCK]]                | {{shirt, hat}}
        Pickup beside shared address | [[product: shirt, address: 12 Elm St], [product: hat, address: 12 Elm St], [product: mug, fulfillment: PICKUP]] | [north: [shirt: IN_STOCK, hat: IN_STOCK, mug: IN_STOCK]] | {{shirt, hat}, {mug}}
        """)
    void separatesItemsByFulfillmentTypeAndAddress(Order order, WarehouseInventory stock, Set<Set<String>> shipments) {
        assertEquals(shipments, productGroups(splitter.splitOrder(order, stock), s -> true));
    }

    @DisplayName("Ships in-stock items immediately and the rest when available")
    @Description("""
        One warehouse holds every product in the status shown. Assumption: items that are not in
        stock, backordered or pre-ordered, share one deferred shipment from the same warehouse.
        """)
    @TableTest("""
        Scenario                    | Items                                              | Stock                                                          | Ship Now?      | Ship When Available?
        All items in stock          | [[product: shirt], [product: hat]]                 | [north: [shirt: IN_STOCK, hat: IN_STOCK]]                      | {{shirt, hat}} | {}
        One item backordered        | [[product: shirt], [product: hat]]                 | [north: [shirt: IN_STOCK, hat: BACKORDERED]]                   | {{shirt}}      | {{hat}}
        One item pre-ordered        | [[product: shirt], [product: hat]]                 | [north: [shirt: IN_STOCK, hat: PRE_ORDERED]]                   | {{shirt}}      | {{hat}}
        Backordered and pre-ordered | [[product: shirt], [product: hat], [product: mug]] | [north: [shirt: IN_STOCK, hat: BACKORDERED, mug: PRE_ORDERED]] | {{shirt}}      | {{hat, mug}}
        No item in stock            | [[product: hat], [product: mug]]                   | [north: [hat: BACKORDERED, mug: PRE_ORDERED]]                  | {}             | {{hat, mug}}
        """)
    void shipsInStockItemsWithoutWaitingForTheRest(
            Order order, WarehouseInventory stock, Set<Set<String>> shipNow, Set<Set<String>> shipWhenAvailable) {
        List<Shipment> shipments = splitter.splitOrder(order, stock);
        assertEquals(shipNow, productGroups(shipments, Shipment::immediate));
        assertEquals(shipWhenAvailable, productGroups(shipments, s -> !s.immediate()));
    }

    @DisplayName("Covers the order from the fewest warehouses")
    @Description("""
        Every listed product is in stock. Open question: the winner when two combinations need the
        same number of shipments is unspecified, so every row has a unique minimal combination.
        """)
    @TableTest("""
        Scenario                           | Items                                                                                                | Stock                                                                                                                                                                                   | Shipments?
        One warehouse stocks everything    | [[product: shirt], [product: hat], [product: mug]]                                                   | [north: [shirt: IN_STOCK, hat: IN_STOCK, mug: IN_STOCK], south: [shirt: IN_STOCK]]                                                                                                      | [north: {shirt, hat, mug}]
        No warehouse stocks everything     | [[product: shirt], [product: hat], [product: mug]]                                                   | [north: [shirt: IN_STOCK, hat: IN_STOCK], south: [mug: IN_STOCK]]                                                                                                                       | [north: {shirt, hat}, south: {mug}]
        Largest warehouse not in best pair | [[product: shirt], [product: hat], [product: scarf], [product: mug], [product: cup], [product: bag]] | [central: [shirt: IN_STOCK, hat: IN_STOCK, mug: IN_STOCK, cup: IN_STOCK], west: [shirt: IN_STOCK, hat: IN_STOCK, scarf: IN_STOCK], east: [mug: IN_STOCK, cup: IN_STOCK, bag: IN_STOCK]] | [west: {shirt, hat, scarf}, east: {mug, cup, bag}]
        """)
    void coversTheOrderInFewestShipments(Order order, WarehouseInventory stock, Map<String, Set<String>> shipments) {
        assertEquals(shipments, productsByWarehouse(splitter.splitOrder(order, stock)));
    }

    @DisplayName("Ships companion products from the same warehouse when one stocks both")
    @Description("""
        Camera and lens are companions. Open question: whether companions stay together even when
        that costs an extra shipment; these rows only cover equal shipment counts.
        """)
    @TableTest("""
        Scenario                   | Items                                                   | Stock                                                                                    | Shipments?
        Companions split would tie | [[product: camera], [product: lens], [product: tripod]] | [north: [camera: IN_STOCK, tripod: IN_STOCK], south: [camera: IN_STOCK, lens: IN_STOCK]] | [south: {camera, lens}, north: {tripod}]
        No warehouse stocks both   | [[product: camera], [product: lens]]                    | [north: [camera: IN_STOCK], south: [lens: IN_STOCK]]                                     | [north: {camera}, south: {lens}]
        """)
    void shipsCompanionProductsFromTheSameWarehouse(Order order, WarehouseInventory stock, Map<String, Set<String>> shipments) {
        assertEquals(shipments, productsByWarehouse(splitter.splitOrder(order, stock)));
    }

    @TypeConverter
    public static Order parseOrder(List<Map<String, String>> items) {
        return new Order(items.stream().map(OrderSplitterTest::toItem).toList(), List.of(List.of("camera", "lens")));
    }

    @TypeConverter
    public static WarehouseInventory parseInventory(Map<String, Map<String, String>> stock) {
        WarehouseInventory inventory = new WarehouseInventory();
        stock.forEach((warehouse, products) ->
                products.forEach((product, status) ->
                        inventory.addStock(warehouse, product, StockStatus.valueOf(status))));
        inventory.addCompanionGroup(Set.of("camera", "lens"));
        return inventory;
    }

    private static OrderItem toItem(Map<String, String> fields) {
        FulfillmentType type = FulfillmentType.valueOf(fields.getOrDefault("fulfillment", "DELIVERY"));
        String address = fields.getOrDefault("address", type == FulfillmentType.DELIVERY ? "1 Main St" : null);
        return new OrderItem(fields.get("product"), 1, type, address);
    }

    private static Set<Set<String>> productGroups(List<Shipment> shipments, Predicate<Shipment> filter) {
        return shipments.stream()
                .filter(filter)
                .map(s -> (Set<String>) new HashSet<>(s.productIds()))
                .collect(Collectors.toSet());
    }

    private static Map<String, Set<String>> productsByWarehouse(List<Shipment> shipments) {
        Map<String, Set<String>> result = new LinkedHashMap<>();
        shipments.forEach(s -> result.put(s.getWarehouseId(), new HashSet<>(s.productIds())));
        return result;
    }
}
