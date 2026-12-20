I wrote the order-splitting tests, and they compile and run. All 16 rows fail with `UnsupportedOperationException: Order splitting logic not implemented yet`, which is what you'd expect from the stub. Every table parses and converts, so the only failure left is the missing logic.

I didn't implement the splitter. The only other change is that I added `org.tabletest:tabletest-junit:1.2.3` to `build.gradle`. The tests are in `src/test/java/com/example/orders/OrderSplitterTest.java`.

**Tables** (one per rule):
- **Fulfillment type:** separates delivery items from pickup items (3 rows).
- **Delivery address:** separates deliveries to different addresses (3 rows).
- **Availability:** in-stock items ship immediately, and backordered or pre-ordered items ship as `WHEN_AVAILABLE` (4 rows).
- **Warehouse minimisation:** covers the order from the fewest warehouses (3 rows). One row is a trap where picking the largest warehouse first gives 3 shipments but the best pair gives 2.
- **Companions:** keeps `camera-body` and `lens` together when the shipment count allows (3 rows).

Each table's expected shipments are a set of warehouse, availability, address and products, and the test also checks the shipment count. Shipment order is therefore not part of the rule.

**Assumptions** (also noted in the `@Description` of the affected tables):
- **Minimising vs companions:** minimising the shipment count takes precedence. Companions are kept together only among covers with the fewest shipments.
- **Backordered and pre-ordered items:** both ship as `WHEN_AVAILABLE`, and items waiting at the same warehouse share one shipment.
- **Overlapping stock:** it's unspecified which warehouse ships an item that several chosen warehouses stock, so the rows avoid that overlap.
- **Companion groups:** the fixture registers `camera-body` and `lens` as companions on both `Order` and `WarehouseInventory`, since the API exposes both.
- **Cell defaults:** an item with no fulfillment given is `DELIVERY`, no address means `Home`, pickup items have no address, quantity is 1, and a shipment defaults to warehouse `W1`.
- **Each rule's scope:** the splitting rules are exercised in separate tables, and I didn't add a table combining them.

I didn't run `format-table.sh`, so the table columns aren't aligned. The post-write formatting hook did reformat the file.