I wrote the tests in `Tests/TeaShopTests/BrewingTests.swift`. `swift test` builds them and all 10 cases pass. The formatter only re-aligned the table columns.

There is one table, "Brews a pot at the leaf's own temperature and time, longer when strong". It has two result columns, water temperature (°C) and brewing time (minutes). The rows are:

| Scenario | Leaf | Strong pot | Result |
|---|---|---|---|
| Delicate green tea | Sencha | false and true | 75 °C, 1 min |
| Shaded green tea | Gyokuro | false and true | 60 °C, 2 min |
| Black tea in an ordinary pot | Darjeeling | false | 90 °C, 3 min |
| Black tea in a strong pot | Darjeeling | true | 90 °C, 5 min |
| Dark and herbal teas, ordinary pot | Pu-erh and Rooibos | false | 100 °C, 5 min |
| Dark and herbal teas, strong pot | Pu-erh and Rooibos | true | 100 °C, 7 min |

- **Value sets:** A `{…}` cell runs the row once for each value. Sencha and gyokuro run for both strengths and must give the same brew, which checks the rule that a strong pot of them brews as a normal pot. Pu-erh and rooibos share a brew, so they share rows, and each still runs as its own case.
- **Leaf names for the owner:** The leaf's raw values are stock-database keys such as `TEA_GREEN_SENCHA`. So I added a small conversion in the test file that lets the table say "Sencha" and "Pu-erh". It finds the leaf by its case name from `Leaf.allCases`, ignoring case and hyphens. A new leaf would then work in the table without changing the conversion.
- **No app changes:** `Brewing.swift` is untouched.

Assumptions and gaps:
- I did not test the default `strong: false`, because the table always passes `strong` explicitly. I left it out rather than add a plain `@Test` the report wouldn't show.
- The file changed on disk after I wrote it, and I took that as the current state. The change is only the formatter's re-alignment.