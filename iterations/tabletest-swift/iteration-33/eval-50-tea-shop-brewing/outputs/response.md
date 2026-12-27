I wrote the tests in `Tests/TeaShopTests/BrewingTests.swift`, and `swift test` passes: 2 tests, 11 cases. The formatter only realigned the table columns.

**Table 1, "Brews a leaf at its temperature and time"** (10 cases). The columns are Leaf, Strong Pot, Water Temperature (°C)? and Brewing Time (minutes)?.
- Sencha and gyokuro each have one row with `Strong Pot` set to `{false, true}`. A strong pot gives the same result for them, and the row would fail if it didn't.
- Darjeeling has a normal row and a strong row, which shows the extra 2 minutes.
- Pu-erh and rooibos share rows, with `Leaf` set to `{pu-erh, rooibos}`, because they brew identically. Each leaf still runs as its own case.
- Every leaf runs at both strengths.

**Table 2, "Brews a normal pot when strength is not given"** (1 row). It checks the `strong: false` default, and I used darjeeling because a strong darjeeling would brew longer.

**Assumptions**
- **Leaf names:** `Leaf`'s raw values are stock-database keys such as `TEA_GREEN_SENCHA`, which the owner wouldn't want to read. I added a small `TableTextDecodable` conformance at the top of the test file, so the cells read `sencha`, `pu-erh` and so on. It finds the leaf by looking through the app's own `Leaf.allCases`, so a new leaf needs no change to the conversion. A leaf added to the app does need a row in the table, though. This conversion lives only in the test target and doesn't touch `Brewing.swift`.
- **Temperature and time:** these are two separate result columns because `Brew` isn't `Codable`. I didn't add that to the app.
- **Doc comments:** the doc comment above each test is where the rules are written for the shop owner. The table-1 comment states the strong-pot rule, including that water temperature never depends on strength.