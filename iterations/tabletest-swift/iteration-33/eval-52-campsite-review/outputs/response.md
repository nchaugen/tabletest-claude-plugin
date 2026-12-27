I revised both tables in `Tests/CampsiteTests/PitchTests.swift`, and the tests pass (8 cases).

**Price table.** It is now "Charges a night by shelter and season", with a `Shelter` column and a `Season` column. It has a row for every combination:

| Shelter | Season | Price (NOK) |
|---|---|---|
| tent | low | 180 |
| tent | high | 260 |
| caravan | low | 320 |
| caravan | high | 450 |

**Booking-limit table.** It is now "Refuses a booking longer than the longest stay of the season". It has a `Season` column and a `Longest Stay (Nights, Policy)` column, so the limit is visible. The test also checks that column against `Pitch.longestStay(in:)`, so the table fails if the limit changes. Each season has a pair of rows on either side of its limit:

| Season | Accepted | Refused |
|---|---|---|
| high | 14 nights | 15 nights |
| low | 28 nights | 29 nights |

**Change outside the tests.** I added `CaseIterable` to `Shelter` in `Sources/Campsite/Pitch.swift`. The table can't read `tent` and `caravan` from a cell without it. It adds no behaviour. If you want `Pitch.swift` left untouched, say so and I'll switch to a test-only conversion.

**Assumptions:**
- Each of the four price rows has its own scenario name, such as "Caravan parked in the holidays". "Holidays" means the high season and "out of season" means the low season.
- I did not add a table for the other half of `accepts`, which refuses a booking of fewer than one night. Nothing tests it now, and it would be a small table of its own if you want it.