I converted the six tests into two `@TableTest`s in `Tests/BowlingTests/LanePriceTests.swift`. `swift test` passes with 9 cases: 7 in the pricing table and 2 in the rejection table.

**The tables**
- **"Prices a booking by lane, hours and membership":** The columns are lane, hours, member and price. Lane, hours and membership all feed one price, so they stay in one table. The rows are:
  - the three lane rates, from the old lane tests;
  - the last charged hour;
  - hours beyond the third, as `{4, 5}`;
  - a member on a deluxe lane.
- **"Rejects a booking without hours":** This is a separate table, because the rejection is its own rule. Last accepted is 1 hour, first rejected is 0. The expected error is a `Rejected?` column that is blank when the booking is accepted. The test's `errorThrown` helper returns the thrown error, so there's no `#expect(throws:)` branching.

**Case count: 6 became 9**
- Three cases are new: 3 hours, 4 hours, and a valid 1-hour booking.
- The 3-hour and 4-hour cases straddle the "after the third hour is free" boundary.
- The 1-hour booking sits beside the 0-hour rejection.
- The old 5-hour case is kept in the `{4, 5}` value set.

**Changes outside the test file**
- `Lane` now conforms to `CaseIterable`, so cells read `standard`, `deluxe` and `kids`.
- `BookingError` now conforms to `Codable`, so the `Rejected?` cell reads `noHours`.
- Both are synthesised, so they add no behaviour.
- I raised TableTest in `Package.swift` from `0.3.0` to `0.5.0`, the version the skill's guidance needs.

**Assumptions**
- The hourly rates, the free-after-3-hours limit and the 80% factor are private to the app, so they aren't columns. Lane and hours stand in for them.
- The rejection table holds lane at `standard` and member at `false`, since neither affects it.