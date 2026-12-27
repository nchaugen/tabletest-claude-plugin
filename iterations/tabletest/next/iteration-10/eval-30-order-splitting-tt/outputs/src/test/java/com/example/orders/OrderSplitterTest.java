package com.example.orders;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.DisplayName;
import org.tabletest.junit.Description;
import org.tabletest.junit.TableTest;
import org.tabletest.junit.TypeConverter;

/**
 * Specification of order splitting.
 *
 * <p>Notation shared by all tables. Order: {@code [items: [<product> <FULFILLMENT> <address>, ...],
 * companions: [[<product>, ...]]]}; a PICKUP item has no address and every item has quantity 1. Stock:
 * {@code [<warehouse>: [<product>: <STATUS>]]}. Companion groups are declared on the Order and mirrored onto
 * the WarehouseInventory before splitting, so the splitter may read either. Shipments are compared as an
 * unordered collection, and so are the products inside a shipment: ordering is not part of the rules.
 */
public class OrderSplitterTest {

    @DisplayName("Separates delivery items from pickup items")
    @TableTest("""
        Scenario                   | Order                                                         | Stock                                    | Shipments?
        Delivery and pickup mixed  | [items: [shirt DELIVERY 1 Main St, mug PICKUP]]               | [W1: [shirt: IN_STOCK, mug: IN_STOCK]]   | [[warehouse: W1, fulfillment: DELIVERY, address: 1 Main St, availability: IMMEDIATE, products: [shirt]], [warehouse: W1, fulfillment: PICKUP, availability: IMMEDIATE, products: [mug]]]
        Delivery only, one address | [items: [shirt DELIVERY 1 Main St, scarf DELIVERY 1 Main St]] | [W1: [shirt: IN_STOCK, scarf: IN_STOCK]] | [[warehouse: W1, fulfillment: DELIVERY, address: 1 Main St, availability: IMMEDIATE, products: [shirt, scarf]]]
        Pickup only                | [items: [mug PICKUP, hat PICKUP]]                             | [W1: [mug: IN_STOCK, hat: IN_STOCK]]     | [[warehouse: W1, fulfillment: PICKUP, availability: IMMEDIATE, products: [mug, hat]]]
        """)
    void separatesDeliveryFromPickup(Order order, WarehouseInventory stock, List<ShipmentView> shipments) {
        assertShipments(shipments, split(order, stock));
    }

    @DisplayName("Separates delivery items bound for different addresses")
    @TableTest("""
        Scenario                    | Order                                                                                 | Stock                                                   | Shipments?
        Two addresses               | [items: [shirt DELIVERY 1 Main St, scarf DELIVERY 9 Oak Ave]]                         | [W1: [shirt: IN_STOCK, scarf: IN_STOCK]]                | [[warehouse: W1, fulfillment: DELIVERY, address: 1 Main St, availability: IMMEDIATE, products: [shirt]], [warehouse: W1, fulfillment: DELIVERY, address: 9 Oak Ave, availability: IMMEDIATE, products: [scarf]]]
        Two items share one address | [items: [shirt DELIVERY 1 Main St, scarf DELIVERY 9 Oak Ave, hat DELIVERY 1 Main St]] | [W1: [shirt: IN_STOCK, scarf: IN_STOCK, hat: IN_STOCK]] | [[warehouse: W1, fulfillment: DELIVERY, address: 1 Main St, availability: IMMEDIATE, products: [shirt, hat]], [warehouse: W1, fulfillment: DELIVERY, address: 9 Oak Ave, availability: IMMEDIATE, products: [scarf]]]
        """)
    void separatesDeliveriesByAddress(Order order, WarehouseInventory stock, List<ShipmentView> shipments) {
        assertShipments(shipments, split(order, stock));
    }

    @DisplayName("Ships in-stock items immediately without waiting for unavailable ones")
    @Description("""
        Open question: backordered and pre-ordered items from the same warehouse to the same destination
        are assumed to share one WHEN_AVAILABLE shipment.
        """)
    @TableTest("""
        Scenario                     | Order                                                       | Stock                                        | Shipments?
        Everything in stock          | [items: [shirt DELIVERY 1 Main St, mug DELIVERY 1 Main St]] | [W1: [shirt: IN_STOCK, mug: IN_STOCK]]       | [[warehouse: W1, fulfillment: DELIVERY, address: 1 Main St, availability: IMMEDIATE, products: [shirt, mug]]]
        In stock with a backordered  | [items: [shirt DELIVERY 1 Main St, mug DELIVERY 1 Main St]] | [W1: [shirt: IN_STOCK, mug: BACKORDERED]]    | [[warehouse: W1, fulfillment: DELIVERY, address: 1 Main St, availability: IMMEDIATE, products: [shirt]], [warehouse: W1, fulfillment: DELIVERY, address: 1 Main St, availability: WHEN_AVAILABLE, products: [mug]]]
        In stock with a pre-ordered  | [items: [shirt DELIVERY 1 Main St, mug DELIVERY 1 Main St]] | [W1: [shirt: IN_STOCK, mug: PRE_ORDERED]]    | [[warehouse: W1, fulfillment: DELIVERY, address: 1 Main St, availability: IMMEDIATE, products: [shirt]], [warehouse: W1, fulfillment: DELIVERY, address: 1 Main St, availability: WHEN_AVAILABLE, products: [mug]]]
        Backordered with pre-ordered | [items: [shirt DELIVERY 1 Main St, mug DELIVERY 1 Main St]] | [W1: [shirt: BACKORDERED, mug: PRE_ORDERED]] | [[warehouse: W1, fulfillment: DELIVERY, address: 1 Main St, availability: WHEN_AVAILABLE, products: [shirt, mug]]]
        """)
    void shipsInStockItemsImmediately(Order order, WarehouseInventory stock, List<ShipmentView> shipments) {
        assertShipments(shipments, split(order, stock));
    }

    @DisplayName("Covers the order from the fewest warehouses")
    @Description("""
        Every item is in stock and goes to one address, so only warehouse choice varies. Each row has a
        single smallest covering combination of warehouses.
        """)
    @TableTest("""
        Scenario                                  | Order                                                                                                                                                            | Stock                                                                                                                                                                               | Shipments?
        One warehouse covers all, another partly  | [items: [shirt DELIVERY 1 Main St, mug DELIVERY 1 Main St]]                                                                                                      | [W1: [shirt: IN_STOCK, mug: IN_STOCK], W2: [mug: IN_STOCK]]                                                                                                                         | [[warehouse: W1, fulfillment: DELIVERY, address: 1 Main St, availability: IMMEDIATE, products: [shirt, mug]]]
        No warehouse covers all                   | [items: [shirt DELIVERY 1 Main St, mug DELIVERY 1 Main St, scarf DELIVERY 1 Main St]]                                                                            | [W1: [shirt: IN_STOCK, mug: IN_STOCK], W2: [scarf: IN_STOCK], W3: [shirt: IN_STOCK]]                                                                                                | [[warehouse: W1, fulfillment: DELIVERY, address: 1 Main St, availability: IMMEDIATE, products: [shirt, mug]], [warehouse: W2, fulfillment: DELIVERY, address: 1 Main St, availability: IMMEDIATE, products: [scarf]]]
        Largest warehouse is not in the best pair | [items: [shirt DELIVERY 1 Main St, mug DELIVERY 1 Main St, scarf DELIVERY 1 Main St, hat DELIVERY 1 Main St, socks DELIVERY 1 Main St, belt DELIVERY 1 Main St]] | [W1: [shirt: IN_STOCK, mug: IN_STOCK, scarf: IN_STOCK, hat: IN_STOCK], W2: [shirt: IN_STOCK, scarf: IN_STOCK, socks: IN_STOCK], W3: [mug: IN_STOCK, hat: IN_STOCK, belt: IN_STOCK]] | [[warehouse: W2, fulfillment: DELIVERY, address: 1 Main St, availability: IMMEDIATE, products: [shirt, scarf, socks]], [warehouse: W3, fulfillment: DELIVERY, address: 1 Main St, availability: IMMEDIATE, products: [mug, hat, belt]]]
        """)
    void coversOrderFromFewestWarehouses(Order order, WarehouseInventory stock, List<ShipmentView> shipments) {
        assertShipments(shipments, split(order, stock));
    }

    @DisplayName("Keeps companion products together when the shipment count allows")
    @Description("""
        Assumption: the fewest shipments take priority over keeping companions together; companions are
        split only when no covering of the same size keeps them in one warehouse.
        """)
    @TableTest("""
        Scenario                            | Order                                                                                                              | Stock                                                                          | Shipments?
        Same count either way               | [items: [body DELIVERY 1 Main St, lens DELIVERY 1 Main St, tripod DELIVERY 1 Main St], companions: [[body, lens]]] | [W1: [body: IN_STOCK, lens: IN_STOCK], W2: [tripod: IN_STOCK, body: IN_STOCK]] | [[warehouse: W1, fulfillment: DELIVERY, address: 1 Main St, availability: IMMEDIATE, products: [body, lens]], [warehouse: W2, fulfillment: DELIVERY, address: 1 Main St, availability: IMMEDIATE, products: [tripod]]]
        No warehouse stocks both companions | [items: [body DELIVERY 1 Main St, lens DELIVERY 1 Main St], companions: [[body, lens]]]                            | [W1: [body: IN_STOCK], W2: [lens: IN_STOCK]]                                   | [[warehouse: W1, fulfillment: DELIVERY, address: 1 Main St, availability: IMMEDIATE, products: [body]], [warehouse: W2, fulfillment: DELIVERY, address: 1 Main St, availability: IMMEDIATE, products: [lens]]]
        """)
    void keepsCompanionsTogether(Order order, WarehouseInventory stock, List<ShipmentView> shipments) {
        assertShipments(shipments, split(order, stock));
    }

    // --- helpers ---------------------------------------------------------------------------------

    private static List<ShipmentView> split(Order order, WarehouseInventory stock) {
        order.getCompanionGroups().forEach(group -> stock.addCompanionGroup(new HashSet<>(group)));
        return new OrderSplitter().splitOrder(order, stock).stream().map(ShipmentView::of).toList();
    }

    private static void assertShipments(List<ShipmentView> expected, List<ShipmentView> actual) {
        assertEquals(sorted(expected), sorted(actual));
    }

    private static List<ShipmentView> sorted(List<ShipmentView> views) {
        return views.stream().sorted(Comparator.comparing(ShipmentView::toString)).toList();
    }

    public record ShipmentView(String warehouse, FulfillmentType fulfillment, String address,
                               Availability availability, List<String> products) {
        static ShipmentView of(Shipment shipment) {
            String address = shipment.getItems().isEmpty() ? null : shipment.getItems().get(0).getDeliveryAddress();
            return new ShipmentView(shipment.getWarehouseId(), shipment.getFulfillmentType(), address,
                    shipment.getAvailability(), shipment.productIds().stream().sorted().toList());
        }
    }

    @TypeConverter
    public static ShipmentView parseShipment(Map<String, Object> fields) {
        List<String> products = ((List<?>) fields.get("products")).stream().map(Object::toString).sorted().toList();
        return new ShipmentView((String) fields.get("warehouse"),
                FulfillmentType.valueOf((String) fields.get("fulfillment")),
                (String) fields.get("address"),
                Availability.valueOf((String) fields.get("availability")),
                products);
    }

    @TypeConverter
    public static Order parseOrder(Map<String, Object> fields) {
        List<OrderItem> items = new ArrayList<>();
        for (Object entry : (List<?>) fields.get("items")) {
            String[] parts = entry.toString().split(" ", 3);
            items.add(new OrderItem(parts[0], 1, FulfillmentType.valueOf(parts[1]), parts.length > 2 ? parts[2] : null));
        }
        List<List<String>> companions = new ArrayList<>();
        for (Object group : (List<?>) fields.getOrDefault("companions", List.of())) {
            companions.add(((List<?>) group).stream().map(Object::toString).toList());
        }
        return new Order(items, companions);
    }

    @TypeConverter
    public static WarehouseInventory parseStock(Map<String, Map<String, String>> stock) {
        WarehouseInventory inventory = new WarehouseInventory();
        stock.forEach((warehouse, products) -> products.forEach(
                (product, status) -> inventory.addStock(warehouse, product, StockStatus.valueOf(status))));
        return inventory;
    }
}
