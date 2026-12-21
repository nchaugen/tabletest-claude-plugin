I converted the spec to TableTest. `gradle test` passes: 31 cases, 0 failures.

**Files changed**
- I added `src/test/kotlin/com/example/ShippingCostCalculatorTest.kt` and deleted the Spock spec. I used Kotlin because your main code is Kotlin.
- In `build.gradle.kts` I removed the `groovy` plugin, the Groovy dependency and Spock. I added `org.tabletest:tabletest-junit:1.2.3`.

**The one 17-row table is now three tables, one rule each**
1. **Price by zone and weight band.** It takes the first eight rows and adds a `Zone` column. Carrier is now `{DHL, UPS, FEDEX}` on every row, which replaces the three "same rate" rows and states that carrier never changes the price.
2. **Larger of actual and volume-based weight.** This is the dimensional-weight override row plus an "actual weight is larger" row, so the two sides are shown together.
3. **Surcharges.** It covers fragile, insured, fragile and insured, hazmat and oversize. The `Options` column is a map such as `[fragile: true, insuredValue: 200]`, and a converter builds `PackageOptions` from it. Zone is a converter too (`EU standard`), so the test bodies don't build any objects.

**Assumptions to check**
- I compare costs with `compareTo`. The calculator strips trailing zeros, so `5.00` and `5` are the same price. Spock's `==` did the same.
- Tables 2 and 3 are held at DHL, and table 3 at EU standard and 3.0 kg. The `@Description` of each says so.
- The "same rate" rows are covered by table 1, so I dropped them. The "EU standard, second band" row is also the base case for the other tables.

**Gaps I left alone**
- No weight-band boundaries (1, 5 and 15 kg).
- No oversize boundary at 100 cm.
- No insurance premium above the 3.00 minimum. The 500 case sits exactly at the minimum.

I didn't add rows for these because you asked for a conversion. They are easy to add as rows if you want them.