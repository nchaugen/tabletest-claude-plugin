I added one table-driven test in `Tests/SlopeTests/DayPassTests.swift` and left `DayPass` unchanged. `swift test` passes: 11 cases ran, 10 passed, and age 67 is recorded as a known issue.

**Table design.** One `@TableTest`, `pricesADayPassByAgeOfSkier`, covers the whole age ladder with the columns `Scenario | Age | Day Pass Price?`. Each tier row uses a value set made of the tier's first and last age, so every tier boundary is checked from both sides:

| Tier | Ages tested | Price (kr) |
|---|---|---|
| Below school age | 0, 6 | 0 |
| School-age child | 7, 15 | 250 |
| Youth | 16, 19 | 380 |
| Adult | 20, 66 | 520 |
| First senior age | 67 | 380 |
| Senior past the first age | 68, 100 | 380 |

**Known fault.** The age 67 row states the correct price, 380. The line `// @known-issue: SKI-212, a skier of 67 pays the adult price of 520` sits directly above it. Today the run is green, and the results show the known issue with the SKI-212 reason, where the code gives 520 instead of 380. Once the fix lands, that row passes, which makes the run fail and ask for the marker to be removed. That is how the team finds out the fix is in. Age 67 has its own row because a known-issue row must fail in every value it holds, and 68 and 100 already pass.

**Assumptions**
- Ages are whole non-negative numbers. Negative ages are not in the doc comment's rules, so I did not test them.
- 100 stands in for "any older senior"; the rules set no upper age.
- Prices are in kroner, as the doc comment says.

I ran the table formatter, which realigned the columns.