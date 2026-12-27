I added a table for `Entry.price(age:hour:)` to `PoolTests`, and `swift test` passes. The new table runs 16 cases and the existing lane table runs 6.

The table is titled "Sets the entry price from the age and the hour". It has four rows, each with value sets for age and hour:

| Scenario | Age (years) | Hour of Day | Entry Price (kr)? |
|---|---|---|---|
| Child before the evening | {0, 15} | {0, 18} | 40 |
| Child in the evening | {0, 15} | {19, 23} | 20 |
| Adult before the evening | {16, 99} | {0, 18} | 90 |
| Adult in the evening | {16, 99} | {19, 23} | 70 |

- **Boundaries:** The value sets end at the boundary values, so each limit is tested on both sides. Ages 15 and 16 straddle the child limit, and hours 18 and 19 straddle the evening limit.
- **One table:** I kept age and hour in one table because they combine into one price. The child-in-the-evening row shows both effects at once.
- **Limits not shown as columns:** `Entry` doesn't expose the 16-year and 19 o'clock limits as constants. A column for them would have nothing to check against, so the doc comment states them and the rows show them. If you make them public constants, they can become checked columns.
- **Suite comment moved:** The suite comment "Fixture: a pool with 8 lanes…" was only true for the lane table. I moved it onto that table's function so the exported report doesn't show it above the price table.

I assumed hours run from 0 to 23, as the `Entry` doc comment says, and that 99 is a reasonable upper adult age.