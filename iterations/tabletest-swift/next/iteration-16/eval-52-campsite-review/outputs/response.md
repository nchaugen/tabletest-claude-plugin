I revised both tables in `Tests/CampsiteTests/PitchTests.swift`. The build passes and all 8 cases pass.

**Price table** (now titled "Charges a night by the shelter and the season"):
- It has a new `Shelter` column, so the table shows tent and caravan in both seasons.
- The four rows give 180, 260, 320 and 450 NOK. They match `Pitch.swift`.

**Booking-length table** ("Refuses a booking that is too long"):
- A new `Longest Stay (Policy)` column shows the limit the booking is checked against: 14 nights in the high season and 28 in the low season.
- It has a `Season` column and a straddling pair for each season: 14 accepted and 15 refused, then 28 accepted and 29 refused.
- The test now checks the column against `Pitch.longestStay(in:)`. If the limit changes in the code, the table fails.
- The old test only used `.high`, so the low season was never tested.

**One change outside the test file:** I added `CaseIterable` to `Shelter` in `Sources/Campsite/Pitch.swift`. TableTest needs it to read `tent` and `caravan` from a cell. It adds no behaviour. If you want `Pitch.swift` left untouched, I would have to build the shelter from a test-local enum instead.

**Assumptions:**
- Season names are "out of season" for low and "in the holidays" for high, as in the old table.
- The lower limit (at least one night) isn't in the table. The product owner's question was about "too long", so I left it out and noted this in the doc comment. A separate table could cover it if she wants it.