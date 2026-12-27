I wrote the tests in `Tests/SlopeTests/DayPassTests.swift` and left `DayPass` unchanged. `swift test` passes with one known issue.

**What the tests cover**
- **Main table:** "Prices a day pass by the age of the skier" has one row per age band. Each row's value set lists the band's first and last age, so every boundary is checked from both sides, except the senior one below.
  - Under 7: ages 0 and 6 pay 0.
  - Child: 7 and 15 pay 250.
  - Youth: 16 and 19 pay 380.
  - Adult: 20 and 66 pay 520.
  - Senior: 68 and 100 pay 380.
- **Age 67:** a separate table, "Prices a day pass at the senior price from age 67", expects the correct price of 380 inside `withKnownIssue("SKI-212: …")`. Today it records the known issue (520 against 380), so the run stays green.

**How you'll hear when SKI-212 is fixed:** once 67 prices correctly, `withKnownIssue` records nothing. Swift Testing then fails that test with "Known issue was not recorded". The fix is to remove the wrapper and add 67 to the senior value set, as the doc comment says.

**Assumptions**
- The rules are read as written in the doc comment: a skier of 67 or older pays 380, with no upper age limit. Age 100 stands in for "very old".
- Negative ages aren't covered, because the doc comment doesn't define them.
- Age 67 is left out of the main table so that table stays green. Its senior row starts at 68.