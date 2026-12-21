I converted the six tests in `Tests/BowlingTests/LanePriceTests.swift` into two `@TableTest`s. `swift build --build-tests` and `swift test` pass: 7 cases for the pricing table and 18 for the rejection table.

**Tables**
- **`Prices a booking by lane, paid hours and membership`** replaces the five pricing tests. It has Lane, Hours and Member columns and a `Price?` column of `Decimal`. All five original pricing cases are rows.
  - The "free hours" case (5 hours) is now `Hours = {4, 5}`, because both give 90.
  - I added a "Last paid hour" row (3 hours, 90). It sits next to the 4-hour case, so the boundary is covered from both sides.
- **`Rejects a booking without hours`** replaces `bookingNeedsAtLeastOneHour`.
  - A `Rejected?` column holds the `BookingError`. It is blank for the accepted 1-hour row and `noHours` for the rejected rows.
  - The body uses a small `errorThrown` helper, so no row branches.

**Changes to your code**
- In `Sources/Bowling/LanePrice.swift` I added `CaseIterable` to `Lane` and `Codable` to `BookingError`. Cells need these to read the enum values, and nothing else changed.

**Assumptions**
- The pricing table's doc comment states the "hours after the third are free" and "members pay 80 %" rules instead of making them columns. The code has no constants for them to check against, so a column would have gone unread.
- The 1-hour and the 0-hour rows are crossed with all three lanes and both membership values. That is why the rejection table has 18 cases: the old test had one.
- The old tests had 6 cases and the tables have 25. The 18 are that crossing. The seventh pricing case is the added boundary row. The 5-hour case now runs as part of `{4, 5}`, and I added a `-1` hours case. The old tests never covered the negative-hours case, but the code rejects it.
- Scenario names say which case a row is, not what it returns.
- The formatter realigned the table columns.