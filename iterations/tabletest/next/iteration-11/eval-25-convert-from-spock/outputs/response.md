I converted the Spock spec to TableTest. All 17 cases pass, the same count as the 17 Spock rows, and the original spec passed before I started.

**Language choice:** TableTest is a JUnit library, so the test is now Kotlin, matching your main code. It lives at `src/test/kotlin/com/example/ShippingCostCalculatorTest.kt`, and I deleted `ShippingCostCalculatorSpec.groovy`.

**Build changes in `build.gradle.kts`:**
- I added `org.tabletest:tabletest-junit:1.3.0`.
- I removed the `groovy` plugin, the Groovy dependency and Spock, since nothing else used them.

**Table design:** the 17 rows now sit in three tables, one per rule:
1. **`ratesAShipmentByZoneAndBillableWeight`** has 9 rows covering the base rate by zone, weight and dimensions, including the "dimensions outweigh the contents" row.
2. **`addsPackageSurchargesToTheBaseRate`** has 5 rows: fragile, insured, fragile and insured, hazmat, and oversize.
3. **`chargesTheSameCostForEveryCarrier`** is one row with `{DHL, UPS, FEDEX}`. It replaces your three "same rate" rows, and it only passes if all three carriers give the same cost.

Other conversion details:
- **Converters:** the zone is one cell (`EU standard`) and the package options are a map cell (`[fragile: true, insuredValue: 200]`, with `[:]` for none). Both are built by `@TypeConverter` functions, so the test bodies no longer construct objects.
- **Cost comparison:** costs are compared with `compareTo`. Spock's `==` on `BigDecimal` already worked this way. The calculator strips trailing zeros, so `20.00` comes back as `2E+1`, and a plain `assertEquals` would fail on it.
- **Assumption:** the tables hold some values fixed in the test body and say so in `@Description`. Carrier is DHL outside the carrier table, and the surcharge table uses an EU standard 3.0 kg parcel. I chose this over a constant carrier column in every table.
- **Carrier values:** your original rows used UPS and FEDEX in a few places, and those rows now use DHL.

**Coverage gaps left as they were:** I kept your rows rather than adding new ones.
- No row sits on a weight-band boundary, such as 1.0 or 5.0 kg.
- The rate ladders for EU express, US standard and US express are only partly covered.
- Nothing exercises the 100 cm oversize threshold exactly.
- The insurance premium is only ever the 3.00 minimum. Nothing covers the 0.6% rate above it.

I can add rows for these if you want.