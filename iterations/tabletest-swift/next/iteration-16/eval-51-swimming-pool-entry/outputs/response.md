I added the `Entry.price(age:hour:)` table to `PoolTests` as an extension in `Tests/PoolTests/PoolTests.swift`, and the build and all tests pass.

The table has four rows. Value sets expand them to 16 cases, using the edge values of each tier (0 and 15, 16 and 99, 0 and 18, 19 and 23). That puts both sides of the age-16 and hour-19 boundaries in the report.

| Scenario | Age | Hour | Price (kr)? |
|---|---|---|---|
| Child before the evening | {0, 15} | {0, 18} | 40 |
| Child in the evening | {0, 15} | {19, 23} | 20 |
| Older guest before evening | {16, 99} | {0, 18} | 90 |
| Older guest in the evening | {16, 99} | {19, 23} | 70 |

I made two choices you didn't specify:
- **Thresholds:** I didn't add columns for the age limit (16) or the evening hour (19). `Entry` doesn't expose them as constants, so a column would be one the test body can't check. The boundaries show in the rows instead.
- **Suite doc comment:** The `PoolTests` doc comment ("a pool with 8 lanes…") is shown above every table in the report, and it doesn't apply to the price table. I moved it onto the lane table, so it no longer appears above the price table.

I assumed 99 is a fine upper edge for the adult age tier, since the rule has no maximum age.