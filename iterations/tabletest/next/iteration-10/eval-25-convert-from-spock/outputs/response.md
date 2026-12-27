I converted the Spock spec to TableTest, and all 76 generated cases pass in `gradle test`.

The new file is `src/test/kotlin/com/example/ShippingCostCalculatorTest.kt`. I wrote it in Kotlin because the code under test is Kotlin. I deleted the old Groovy spec.

In `build.gradle.kts` I removed the `groovy` plugin, Groovy and Spock, and added `org.tabletest:tabletest-junit:1.3.0`.

I split the single table into four, one rule each. The expected values are the same ones the code produces.
- **Weight tiers:** each zone gets one row per tier, and the tier boundaries are pinned once, in EU standard. The carrier is a `{DHL, UPS, FEDEX}` set on every row, which replaces your three "same rate" rows.
- **Dimensional weight:** it has its own table, with the 5000 divisor shown as a column.
- **Oversize fee:** it has its own table, with the 100 cm limit shown as a column.
- **Package options:** fragile, insured and hazmat sit in one table. A `PackageOptions` map column (`[fragile: true, insuredValue: 200]`) and a `@TypeConverter` replace the setter code in the test body.

**Behaviour changes**
- **New rows:** I added boundary rows (1.0/1.01, 5.0/5.01, 15.0/15.01 kg, an oversize limit of 100 vs 101, insured value 500 vs 501). I also added a non-hazmat handling row and a fragile-plus-hazmat row (17.825).
- **Dropped rows:** your `insured surcharge` and `same rate` rows aren't separate rows any more. The 500 insured value is now in the options table, and the carrier is a value set.

**Assumptions**
- **Zone cell:** a zone is written as `EU standard` and a converter turns it into a `ShippingZone`.
- **Cost comparison:** costs are compared with `compareTo`, as Spock's `==` did. The calculator strips trailing zeros, so `assertEquals` on `BigDecimal` would fail on `5.00` vs `5`. The descriptions mention this.
- **Unused parameters:** the divisor and oversize-limit columns are hardcoded in the calculator. They are method parameters that the test doesn't pass on.