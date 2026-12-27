I wrote `src/test/java/com/example/bikeshare/TripFeeTest.java`. `gradle test` passes with 17 cases and 0 failures, and `TripFee` is untouched.

**What it tests**
- **Hourly charge:** one `@TableTest` covers the free period and each started hour up to 5 hours. Each tier row uses a value set whose members are the tier's first and last minutes, so every boundary is hit from both sides (29 and 31 around the free period, 60 and 61, and so on).
- **Cap:** a second `@TableTest` covers the 150 kr cap. It has rows for 300 minutes (125 kr), 301 and 360 (150 kr, where the cap is reached), and 361 (150 kr, where the uncapped 175 kr is cut down).
- **Thresholds as columns:** the free limit, hourly rate and cap are columns, so a reader can see them in the rows.

**BIKE-417 handling**
- The 30-minute row is left out of the correct-behaviour tables, because it would fail today.
- A separate `@Test`, `chargesAFullHourAtTheFreeLimitUntilBike417IsFixed`, asserts today's 25 kr for 30 minutes. The build stays green now.
- Once the fix lands, that test fails. Its message says BIKE-417 appears fixed and tells you to delete the test and add 30 to the free-period row with a fee of 0.

**Assumptions**
- Negative minutes aren't covered by the JavaDoc, so I didn't test them. The table's `@Description` says so.
- 0 minutes is treated as free.