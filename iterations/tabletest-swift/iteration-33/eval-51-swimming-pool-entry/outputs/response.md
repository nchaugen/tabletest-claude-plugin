I added the entry-price table to `PoolTests` in `Tests/PoolTests/PoolTests.swift`, and the build and `swift test` pass. The change you saw on disk is the table formatter re-aligning my columns.

The table, `pricesTheEntryByAgeAndHour`, is titled "Prices the entry by the age of the guest and the hour of the day". Its four rows run as 12 test cases:

| Scenario | Age | Hour | Entry Price (kr)? |
|---|---|---|---|
| Child in daytime | {0, 15} | {0, 18} | 40 |
| Child in evening | {0, 15} | {19, 23} | 20 |
| Adult in daytime | 16 | {0, 18} | 90 |
| Adult in evening | 16 | {19, 23} | 70 |

- **One table:** the age tier and the evening reduction add up to a single price, so I kept them together. The four rows show the two combining.
- **Boundaries:** the edges of the value sets (15 and 16 for age, 18 and 19 for the hour) put each limit on both sides. The scenario names describe the situation, not the price.
- **Adult age:** I used only 16, because adults have no upper age edge.
- **Doc comment for the pool manager:** it states the 16-year and 19 o'clock limits, the 20 kr reduction and the 0–23 hour range.

I did not add "limit" columns for 16 and 19. `Entry.price` takes no limit parameter and the code exposes no constants, so a column would never be read by the test and a wrong value in it would not fail. If you expose the limits as constants, I can turn them into columns that the test checks.