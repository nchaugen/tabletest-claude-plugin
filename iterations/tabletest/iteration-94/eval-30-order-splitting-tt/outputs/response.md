I wrote four TableTests for the order splitter, and all 15 generated cases compile, parse and convert. They all fail with `UnsupportedOperationException` from the stub, which is the state you want before implementing. I didn't implement any splitting logic. The tests are in `src/test/java/com/example/orders/OrderSplitterTest.java`, and I added `org.tabletest:tabletest-junit:1.2.3` to `build.gradle`. I did not run the formatter's alignment pass on the file (its first run targeted a file that did not exist yet), so the table columns are only aligned by hand.

| Test | Rule |
|---|---|
| `separatesItemsByFulfillmentTypeAndAddress` | Delivery and pickup split, different addresses split, and pickups or a shared address stay together. |
| `shipsInStockItemsWithoutWaitingForTheRest` | In-stock items go out now. Backordered and pre-ordered items go in a deferred shipment. |
| `coversTheOrderInFewestShipments` | One warehouse, two warehouses, and a case where the biggest warehouse is not part of the best pair, which catches a greedy implementation. |
| `shipsCompanionProductsFromTheSameWarehouse` | A camera and lens go together when one warehouse stocks both. Otherwise they split. |

Tests 3 and 4 compare shipments by warehouse (as a map), so they pin which warehouse ships what.

Assumptions you should check:
- **Fixed values:** quantity is always 1, and camera + lens is the only companion pair. The converters register that pair on both the `Order` and the `WarehouseInventory`, because the API stores companion groups in both places.
- **Ordering:** the order of shipments, and of products within one, is not part of the behaviour.
- **Deferred shipments:** backordered and pre-ordered items from the same warehouse share one deferred shipment.
- **Ties:** when two warehouse combinations need the same number of shipments, the winner is unspecified, so every row has a single best answer. It's listed as an open question in the table's description.
- **Companions versus count:** the rows only cover cases where keeping companions together costs no extra shipment. Whether to pay an extra shipment for it is also listed as an open question.

I did not test mixed stock statuses across several warehouses, such as a backordered item at the warehouse that would otherwise ship everything. I also did not test how fulfillment type or address splits interact with warehouse choice.