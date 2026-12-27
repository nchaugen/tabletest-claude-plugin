I wrote the tests in `Tests/SlopeTests/DayPassTests.swift`. They pass today and will fail once SKI-212 is fixed. I did not change `DayPass`.

`swift test` passes: 11 cases, with 1 known issue recorded. I also checked the fix signal on a scratch copy in `/tmp`, where I changed the boundary to `..<67`. The 67 test then failed with "Known issue was not recorded".

**What the tests cover**
- **`pricesADayPassByAge`:** a table with one row per tier. Each row gives the first and last age of the tier as a value set, so every boundary is tested from both sides: 6/7, 15/16, 19/20 and 66/67.

  | Tier | Ages tested | Price (kr) |
  |---|---|---|
  | Below school age | 0, 6 | 0 |
  | School-age child | 7, 15 | 250 |
  | Youth | 16, 19 | 380 |
  | Adult | 20, 66 | 520 |
  | Senior | 68, 100 | 380 |

- **`pricesASkierOf67AsASenior`:** a one-row table for the known fault, with the expectation from the doc comment (380) wrapped in `withKnownIssue("SKI-212: …")`. Today it records the issue (520 against 380), so the run stays green. Once the fix is in, no issue is recorded and Swift Testing fails the test. The doc comment says what to do then: delete `withKnownIssue` and move age 67 into the main table's senior row.

**Assumptions**
- Ages are whole years. The "from 67" and "from 20" boundaries in the doc comment are read as inclusive.
- The senior row tests 68 and 100 rather than 67. The 67 row is held out in the known-issue test so the main table stays green.
- The prices and boundaries are literals in `DayPass`, not constants, so there are no threshold columns.