I revised both tables in `Tests/CampsiteTests/PitchTests.swift`, and the tests pass: 4 cases in the price table and 6 in the booking-length table.

**Price table** ("Charges a night by shelter and season")
- It now has a `Shelter` column, so it covers every shelter and season combination, caravans included. That gives 4 rows instead of 2.
- Prices are 180 and 260 for a tent, 320 and 450 for a caravan, in kroner per night.

**Booking-length table** ("Refuses a booking longer than the longest stay of the season")
- It now has a `Season` column and a `Longest Stay (Nights, Policy)` column, so the limit shows in the table: 14 nights in the high season and 28 in the low season.
- Each season has a row at its limit and one just past it.
- The test checks the limit column against `Pitch.longestStay(in:)`, so the table fails if the limit changes in the code.

**Assumptions and changes**
- I added `CaseIterable` to the `Shelter` enum in `Sources/Campsite/Pitch.swift`. The table can't read `tent` or `caravan` without it. It changes no behaviour. If you want that file left untouched, say so and I'll look for another way.
- I added a one-line `extension Shelter: TableValueDecodable {}` in the test file.
- I added two rows you didn't ask for, the bottom edge of the rule: 0 nights is refused and 1 night is accepted. They use the high season only, because the code applies that limit the same way in both seasons.