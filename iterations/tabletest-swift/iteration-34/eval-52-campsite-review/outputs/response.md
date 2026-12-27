I revised both tables in `Tests/CampsiteTests/PitchTests.swift`. The build passes and all 8 cases pass.

**Price table**, now titled "Charges a night by shelter and season":
- It has a `Shelter` column, with one row for each shelter and season combination: tent 180 and 260, caravan 320 and 450.
- The test passes the shelter through to `Pitch.pricePerNight`. Before, it hard-coded `.tent`.

**Booking table**, now titled "Refuses a booking longer than the longest stay of the season":
- It has a `Season` column and a `Longest Stay (Policy)` column, so the limit is on the page: 14 nights in the high season and 28 in the low season.
- Each season has a row at its limit and a row one night past it.
- The test first checks the limit column against `Pitch.longestStay(in:)`. If the code's limit changes, the table fails.
- A comment on the table says a tent and a caravan share the same limit, so the booking table has no shelter column.

I made one change outside the tests. The skill's guidance is to add `CaseIterable` to an app type that appears in a table cell. I added it to `Shelter` in `Pitch.swift`, so a cell can read `tent` or `caravan`. It adds no behaviour. If you'd rather not touch the source file, the alternative is a conversion written by hand in the tests.

The table still doesn't cover the lower bound, which is `nights >= 1` (0 nights is refused). That is a separate rule from "too long", and nobody raised it, so I left it out. It would be a small table of its own if the product owner wants it.