package com.example.orders;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.junit.jupiter.api.DisplayName;
import org.tabletest.junit.Description;
import org.tabletest.junit.TableTest;
import org.tabletest.junit.TypeConverter;

public class OrderSplitterTest {

    private final OrderSplitter splitter = new OrderSplitter();

    @DisplayName("Separates items by fulfillment type and delivery address")
    @Description("""
            Cells read "<product> x<quantity> delivery to <address>" or "<product> x<quantity> pickup [at <place>]".
            Every product is in stock at a single warehouse, so only the grouping is in question.
            Shipments are compared as a set of product sets: shipment order is not part of the rule.
            Open: whether pickups at different places share a shipment is not specified, so no row covers it.
            """)
    @TableTest("""
        Scenario                        | Items                                                                                                                  | Shipments?
        Same address                    | [kettle x1 delivery to Oslo, toaster x2 delivery to Oslo]                                                              | {{kettle, toaster}}
        Delivery beside pickup          | [kettle x1 delivery to Oslo, tent x1 pickup]                                                                           | {{kettle}, {tent}}
        Pickup at the delivery address  | [kettle x1 delivery to Oslo, tent x1 pickup at Oslo]                                                                   | {{kettle}, {tent}}
        Two delivery addresses          | [kettle x1 delivery to Oslo, toaster x1 delivery to Bergen]                                                            | {{kettle}, {toaster}}
        Interleaved types and addresses | [kettle x1 delivery to Oslo, toaster x1 delivery to Bergen, tent x1 pickup, mixer x1 delivery to Oslo, lamp x1 pickup] | {{kettle, mixer}, {toaster}, {tent, lamp}}
        """)
    void separatesItemsByFulfillmentTypeAndAddress(List<OrderItem> items, Set<Set<String>> shipments) {
        assertEquals(shipments, productGroups(splitter.splitOrder(new Order(items), stockedAtW1(items))));
    }

    @DisplayName("Ships in-stock items immediately and the rest when available")
    @Description("""
            One warehouse, one delivery address, one unit of each product.
            Open: whether a backordered and a pre-ordered item share a "when available" shipment is not
            specified, so no row combines them.
            """)
    @TableTest("""
        Scenario                        | Products                 | Stock                                                              | Immediate Shipments? | Later Shipments?
        Everything in stock             | [kettle, toaster]        | [W1: [kettle: IN_STOCK, toaster: IN_STOCK]]                        | {{kettle, toaster}}  | {}
        Backordered beside in stock     | [kettle, toaster]        | [W1: [kettle: IN_STOCK, toaster: BACKORDERED]]                     | {{kettle}}           | {{toaster}}
        Pre-ordered beside in stock     | [kettle, toaster]        | [W1: [kettle: IN_STOCK, toaster: PRE_ORDERED]]                     | {{kettle}}           | {{toaster}}
        Only a backordered item         | [toaster]                | [W1: [toaster: BACKORDERED]]                                       | {}                   | {{toaster}}
        Only a pre-ordered item         | [toaster]                | [W1: [toaster: PRE_ORDERED]]                                       | {}                   | {{toaster}}
        Two backordered beside in stock | [kettle, toaster, mixer] | [W1: [kettle: IN_STOCK, toaster: BACKORDERED, mixer: BACKORDERED]] | {{kettle}}           | {{toaster, mixer}}
        """)
    void shipsInStockItemsWithoutWaitingForTheRest(
            List<String> products, WarehouseInventory stock, Set<Set<String>> immediate, Set<Set<String>> later) {
        List<Shipment> shipments = splitter.splitOrder(deliveryOrder(products), stock);
        assertEquals(immediate, productGroups(shipments.stream().filter(Shipment::immediate).toList()));
        assertEquals(later, productGroups(shipments.stream().filter(s -> !s.immediate()).toList()));
    }

    @DisplayName("Covers an order from the fewest warehouses")
    @Description("""
            Everything is in stock, one delivery address, one unit of each product. Each row has exactly one
            covering with the fewest shipments, so the expected warehouse assignment is unambiguous.
            Open: how in-stock at one warehouse weighs against backordered at another is not specified.
            """)
    @TableTest("""
        Scenario                                      | Products                                        | Stock                                                                                                                                                                                                | Shipments By Warehouse?
        One warehouse holds everything                | [kettle, toaster, mixer]                        | [W1: [kettle: IN_STOCK, toaster: IN_STOCK, mixer: IN_STOCK], W2: [kettle: IN_STOCK, toaster: IN_STOCK]]                                                                                              | [W1: {kettle, toaster, mixer}]
        Each product at one warehouse only            | [kettle, mixer]                                 | [W1: [kettle: IN_STOCK], W2: [mixer: IN_STOCK]]                                                                                                                                                      | [W1: {kettle}, W2: {mixer}]
        Largest warehouse is not in the best covering | [kettle, toaster, blender, mixer, grill, whisk] | [W1: [kettle: IN_STOCK, toaster: IN_STOCK, blender: IN_STOCK], W2: [mixer: IN_STOCK, grill: IN_STOCK, whisk: IN_STOCK], W3: [kettle: IN_STOCK, toaster: IN_STOCK, mixer: IN_STOCK, grill: IN_STOCK]] | [W1: {kettle, toaster, blender}, W2: {mixer, grill, whisk}]
        """)
    void coversTheOrderInFewestShipments(
            List<String> products, WarehouseInventory stock, Map<String, Set<String>> shipmentsByWarehouse) {
        assertEquals(shipmentsByWarehouse, productsByWarehouse(splitter.splitOrder(deliveryOrder(products), stock)));
    }

    @DisplayName("Ships companion products from one warehouse when it costs no extra shipment")
    @Description("""
            Camera and lens are the companion pair, declared on both the order and the inventory.
            Everything is in stock, one delivery address, one unit of each product.
            Assumption: minimising the shipment count outranks keeping companions together ("when possible").
            """)
    @TableTest("""
        Scenario                              | Products                    | Stock                                                                                                                   | Shipments By Warehouse?
        Tie broken in favour of the pair      | [camera, lens, bag]         | [W1: [camera: IN_STOCK, bag: IN_STOCK], W2: [lens: IN_STOCK], W3: [camera: IN_STOCK, lens: IN_STOCK]]                   | [W1: {bag}, W3: {camera, lens}]
        No warehouse holds both               | [camera, lens]              | [W1: [camera: IN_STOCK], W2: [lens: IN_STOCK]]                                                                          | [W1: {camera}, W2: {lens}]
        Keeping the pair would add a shipment | [camera, lens, bag, tripod] | [W1: [camera: IN_STOCK, bag: IN_STOCK], W2: [lens: IN_STOCK, tripod: IN_STOCK], W3: [camera: IN_STOCK, lens: IN_STOCK]] | [W1: {camera, bag}, W2: {lens, tripod}]
        """)
    void keepsCompanionProductsTogetherWhenPossible(
            List<String> products, WarehouseInventory stock, Map<String, Set<String>> shipmentsByWarehouse) {
        stock.addCompanionGroup(Set.of("camera", "lens"));
        Order order = new Order(deliveryOrder(products).getItems(), List.of(List.of("camera", "lens")));
        assertEquals(shipmentsByWarehouse, productsByWarehouse(splitter.splitOrder(order, stock)));
    }

    @TypeConverter
    public static OrderItem parseOrderItem(String text) {
        Matcher m = ITEM.matcher(text.trim());
        if (!m.matches()) {
            throw new IllegalArgumentException("Unrecognised item: " + text);
        }
        boolean delivery = m.group(3).equals("delivery to");
        String place = m.group(4).isBlank() ? null : m.group(4).trim();
        return new OrderItem(m.group(1), Integer.parseInt(m.group(2)),
                delivery ? FulfillmentType.DELIVERY : FulfillmentType.PICKUP, place);
    }

    @TypeConverter
    public static WarehouseInventory parseInventory(Map<String, Map<String, String>> stockByWarehouse) {
        WarehouseInventory inventory = new WarehouseInventory();
        stockByWarehouse.forEach((warehouse, stock) ->
                stock.forEach((product, status) -> inventory.addStock(warehouse, product, StockStatus.valueOf(status))));
        return inventory;
    }

    private static final Pattern ITEM = Pattern.compile("(\\S+) x(\\d+) (delivery to|pickup at|pickup)\\s*(.*)");

    private static Order deliveryOrder(List<String> products) {
        return new Order(products.stream()
                .map(p -> new OrderItem(p, 1, FulfillmentType.DELIVERY, "Oslo"))
                .toList());
    }

    private static WarehouseInventory stockedAtW1(List<OrderItem> items) {
        WarehouseInventory inventory = new WarehouseInventory();
        items.forEach(i -> inventory.addStock("W1", i.productId(), StockStatus.IN_STOCK));
        return inventory;
    }

    private static Set<Set<String>> productGroups(List<Shipment> shipments) {
        Set<Set<String>> groups = new HashSet<>();
        shipments.forEach(s -> groups.add(new HashSet<>(s.productIds())));
        return groups;
    }

    private static Map<String, Set<String>> productsByWarehouse(List<Shipment> shipments) {
        Map<String, Set<String>> byWarehouse = new HashMap<>();
        shipments.forEach(s ->
                byWarehouse.computeIfAbsent(s.getWarehouseId(), w -> new HashSet<>()).addAll(s.productIds()));
        return byWarehouse;
    }
}
