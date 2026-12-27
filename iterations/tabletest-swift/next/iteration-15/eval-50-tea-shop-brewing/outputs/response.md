I wrote the tests in `Tests/TeaShopTests/BrewingTests.swift`. `swift test` passes: one table, 10 cases, no failures. The formatter only realigned the columns.

**The table** is titled "Sets the water temperature and brewing time for a pot of tea". Each row is one pot, and the columns are:
- **Inputs:** `Leaf` and `Strong Pot`.
- **Expected results:** `Water Temperature (°C)?` and `Brewing Time (minutes)?`.

| Scenario | Leaf | Strong Pot | °C | Minutes |
|---|---|---|---|---|
| Bitter-prone sencha, either strength | sencha | false or true | 75 | 1 |
| Bitter-prone gyokuro, either strength | gyokuro | false or true | 60 | 2 |
| Black tea, standard pot | darjeeling | false | 90 | 3 |
| Black tea, extended pot | darjeeling | true | 90 | 5 |
| Long-steeping leaf, standard pot | pu-erh or rooibos | false | 100 | 5 |
| Long-steeping leaf, extended pot | pu-erh or rooibos | true | 100 | 7 |

**Choices I made**
- **One table, not two.** The temperature, the time and the strong-pot rule all describe one decision, so they share a table.
- **Grouped rows.** For sencha and gyokuro, a strong pot gives the same result as a normal one, so each uses one row covering both strengths. That row also states the bitterness exception, and a wrong result for either strength would fail it. Pu-erh and rooibos brew identically, so they share a row per strength.
- **Leaf names in the cells.** The stock database keys (`TEA_GREEN_SENCHA` and so on) are the raw values of `Leaf`. I added one empty line to the test file, `extension Leaf: TableValueDecodable {}`, so the cells show `sencha` and `puerh` instead. I changed no app code.
- **Doc comment.** It holds only what the rows can't show: the bitterness reason and what the grouped rows mean. The report index shows the title.

**Not tested:** calling `brew(for:)` without `strong:`, which should behave like a normal pot. The table always passes `strong` explicitly, and I judged the default too small for its own table.