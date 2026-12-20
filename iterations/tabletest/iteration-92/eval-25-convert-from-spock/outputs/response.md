I converted the spec to TableTest, but I couldn't run the tests. `gradle test --offline` failed because the Kotlin Gradle plugin isn't cached and I didn't try the network. The table formatter parsed the file without errors. I checked every expected cost by hand against `ShippingCostCalculator.kt`, so please run `gradle test` before relying on it.

**What changed**
- **New test:** `src/test/kotlin/com/example/ShippingCostCalculatorTest.kt`. Your main code is Kotlin, so I wrote it in Kotlin.
- **Deleted:** `ShippingCostCalculatorSpec.groovy`.
- **`build.gradle.kts`:** I removed the `groovy` plugin and the Groovy and Spock dependencies. I added `org.tabletest:tabletest-junit:1.2.3`, the version the skill documents. I didn't check that it's the latest.

**Three tables instead of one**

The old table mixed three concerns, so I split it:
1. **Rate by zone and weight tier:** 16 rows, one per tier in each region/speed combination. EU standard shows both sides of the 1, 5 and 15 kg limits. The other zones get one row per tier, since the limits are shared.
2. **Larger of actual and dimensional weight:** 4 rows, including a pair that straddles a tier limit. The 5000 divisor is a column.
3. **Surcharges:** 12 rows covering oversize (limit 100, a column), hazmat, fragile and insurance. The last three rows show that the fragile uplift applies to the oversize and hazmat fees but not to the insurance premium.

**Other decisions**
- **Zone and options:** `ShippingZone` and `PackageOptions` are built by `@TypeConverter` functions from map cells like `[region: EU, speed: standard]` and `[fragile: true, insuredValue: 200]`. Blank options are written `[:]`.
- **Carrier:** the calculator ignores it. The old three "same rate" rows are now `{DHL, UPS, FEDEX}` in the Carrier column of the rate table, which checks every carrier on every row.
- **Cost comparison:** the calculator strips trailing zeros, so 20.00 comes back as `2E+1`. The test compares with `compareTo` instead of `equals`.
- **Unused parameters:** the dimensional divisor and oversize limit columns are unused test parameters. They exist so the thresholds appear in the table.

**Rows I added beyond the original**
- **Rate tiers:** boundary values (1.01, 5.0, 5.01, 15.0, 15.01) and the tiers the original skipped.
- **Dimensional weight:** the straddling pair.
- **Oversize:** the exactly-100 cm case, and each side in turn being the oversize one.
- **Handling:** a non-hazmat handling row.
- **Insurance:** 501 and 1000 around the break-even.
- **Fragile combinations:** fragile with hazmat and fragile with oversize.

I derived those expected values from the code, not from a spec, so check them against your business rules. If you want a strict one-to-one conversion, delete those rows.

I didn't cover the `IllegalArgumentException` for an unknown region/speed, because the original spec didn't test it.