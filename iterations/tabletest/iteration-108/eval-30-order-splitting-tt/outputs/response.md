I wrote four TableTests for the splitter in `src/test/java/com/example/orders/OrderSplitterTest.java`. They compile and run, and all 17 cases fail with the stub's `UnsupportedOperationException`. They fail because the splitting isn't implemented yet, not because of any conversion or parsing error. I didn't touch `OrderSplitter`. The only other change is adding `org.tabletest:tabletest-junit:1.3.0` to `build.gradle`.

**The four tables**
- **Fulfillment type and address:** 5 rows. A delivery and a pickup at the same address still split.
- **Availability:** 6 rows. In-stock items ship immediately, and backordered or pre-ordered items go in a later shipment.
- **Fewest warehouses:** 3 rows. The hardest row is a bait warehouse that looks best but isn't in the optimal covering. Each row has exactly one best covering, so the expected warehouse assignment isn't ambiguous.
- **Companions (camera + lens):** 3 rows. They cover a tie broken in favour of the pair, no warehouse holding both, and keeping the pair together costing an extra shipment.

**Test notation**
- Items are written as `kettle x1 delivery to Oslo` or `tent x1 pickup at Oslo`.
- Stock is written as `[W1: [kettle: IN_STOCK, ...]]`.
- Two converters turn those into `OrderItem` and `WarehouseInventory`.
- Shipments are compared as sets, so shipment order isn't part of the rules.

**Assumptions** (also in each table's `@Description`)
- **Companion priority:** fewest shipments outranks keeping companions together, because the rule says "when possible". One companion row asserts this, so if you disagree, change that row.
- **Companion declaration:** the camera and lens pair is declared on both `Order` and `WarehouseInventory`, since the API has both places for it.
- **Pickup address:** a pickup's address only matters in that it differs from delivery; that is covered by the row where a pickup at the delivery address still splits.
- **Left out:** pickups at different places, a backordered item mixed with a pre-ordered one, and in-stock at one warehouse versus backordered at another. The spec doesn't say what should happen, so no row asserts it. They're listed as open questions in the descriptions.
- **Helper wiring:** the tables hold the fixed parts of each setup out of the rows and declare them in the descriptions. These are one unit of each product, one delivery address, and one warehouse for the grouping table. A small helper builds those.