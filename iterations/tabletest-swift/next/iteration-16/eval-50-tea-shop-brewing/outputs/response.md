I wrote the tests in `Tests/TeaShopTests/BrewingTests.swift`. They build and pass: 2 tables, 10 cases. The formatter only aligned the table columns. The file on disk matches what I wrote.

**Table 1: "Brews a normal pot at the leafs own recipe"**
- It has one row per leaf, checking temperature and time.
- It calls `brew(for:)` without `strong`, so it also covers the default being a normal pot.

**Table 2: "Brews a strong pot two minutes longer unless the leaf turns bitter"**
- Darjeeling gets 2 more minutes at the same temperature.
- Pu-erh and rooibos are one row with the leaf as a value set, because they give the same result. That runs as two cases.
- Sencha and gyokuro each have their own row showing that a strong pot brews like a normal one.

**Choices and assumptions**
- **Leaf names:** `Leaf`'s raw values are stock database keys, so I added an empty `extension Leaf: TableValueDecodable {}` in the test file. The tables then use plain names like `sencha` and `puerh`, not `TEA_GREEN_SENCHA`.
- **Output columns:** `Brew` is read as two output columns, `Temperature (°C)?` and `Time (minutes)?`. That keeps the tables readable for someone who doesn't read Swift.
- **Scenario names:** I named rows by tea type, such as "Black tea" and "Herbal infusion", not by leaf. The leaf name would only repeat the input column.
- **Not tested:** The default `strong` value is only covered by the normal-pot table. I didn't add a separate row for `strong: false`, since it takes the same path.