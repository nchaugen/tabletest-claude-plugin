I wrote five TableTests in `src/test/java/com/example/orders/OrderSplitterTest.java`, with 14 rows in total. All 14 fail on the stub's `UnsupportedOperationException`, as expected before implementation. The tables compile, every cell converts, and the formatter reports them aligned. I did not implement the splitter. I added `org.tabletest:tabletest-junit:1.3.0` to `build.gradle`. The new test class is the only other file I changed.

| Test | Rows | What it covers |
|---|---|---|
| `separatesDeliveryFromPickup` | 3 | Delivery and pickup split apart. Same-address delivery and all-pickup each give one shipment. |
| `separatesDeliveriesByAddress` | 2 | Different addresses split. Items sharing an address group together. |
| `shipsInStockItemsImmediately` | 4 | In-stock items ship `IMMEDIATE` and aren't held back. Backordered and pre-ordered items ship `WHEN_AVAILABLE`. |
| `coversOrderFromFewestWarehouses` | 3 | One warehouse covers everything. No single warehouse covers it. A greedy trap: the biggest warehouse (W1) isn't part of the best pair (W2 and W3). |
| `keepsCompanionsTogether` | 2 | Companions go together when the shipment count is the same either way. They are split when no warehouse stocks both. |

Each shipment is checked on warehouse, fulfillment type, address, availability and products.

Assumptions, which are also recorded in the `@Description` and Javadoc:
- **Companions:** the tests set companion groups on the `Order` and copy them onto the `WarehouseInventory` before splitting, because the stubs expose both. The splitter may read either.
- **Priority:** fewest shipments beats keeping companions together. Companions are split only when no covering of the same size keeps them together.
- **Grouping:** backordered and pre-ordered items from the same warehouse to the same address share one `WHEN_AVAILABLE` shipment. This is flagged as an open question.
- **Quantity:** every item has quantity 1, so quantity isn't exercised.
- **Ordering:** shipments and the products inside them are compared as unordered, so order isn't part of the rules.
- **Combinations:** each table varies one rule. There is no table that combines rules, for example address splits together with warehouse splits.