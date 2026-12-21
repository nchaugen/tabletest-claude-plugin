I converted the five pricing tests into one `@TableTest` in `Tests/BowlingTests/LanePriceTests.swift`. `swift build --build-tests` and `swift test` both pass.

**The table.** It has six rows. The columns are Lane, Hours, Member and `Price (EUR)?`. The function builds the `Booking` from the first three and compares the price.

**The rejection test.** I kept `bookingNeedsAtLeastOneHour` as a plain `@Test`. It is a single rejected case. If you removed it from the table, the pricing rows would still state the rule on their own, so it is a separate concern.

**Change to the app code.** I added `CaseIterable` to `Lane` in `Sources/Bowling`. The table cells read the lane as `standard`, `deluxe` or `kids`. The conformance is synthesised and adds no behaviour.

**Cases:** the old tests had five pricing cases and the table has six.
- **Kept:** the standard, deluxe, kids and member cases are unchanged.
- **Added:** a standard-lane row at 3 hours (the last charged hour). The old suite never pinned down where the free hours start.
- **Replaced:** the standard 5-hour case became a 4-hour row. The 4-hour row is the first free hour, and the 5-hour case was further past the same boundary and added nothing the 4-hour row doesn't already show. Both give 90.

If you'd rather keep the 5-hour case, it's one more row.