I replaced the six tests in `Tests/BowlingTests/LanePriceTests.swift` with two `@TableTest`s. `swift build --build-tests` and `swift test` pass: 19 cases across the two tables, all green.

**Pricing table (`pricesABookingFromLaneHoursAndMembership`).** It has the columns Lane, Hours, Member and `Price (EUR)?`. Its rows are:
- the three hourly rates (standard, deluxe, kids);
- the last charged hour (3 hours);
- hours after the third, as the value set `{4, 5}`;
- a member on a deluxe lane.

The old `isMember` default is now an explicit Member column. The 3-hour and 4-hour rows straddle the free-hours boundary. The old 5-hour test is now one member of `{4, 5}`.

**Rejection table (`rejectsABookingWithoutHours`).** I made this its own table because a rejection is a separate rule. It has a 1-hour accepted row beside the 0-hour row that throws `noHours`. A small `errorThrown` helper at the bottom of the type turns the thrown error into the `Rejected?` value, so the test body has no branches. Lane and Member vary as value sets, because only the hours decide whether a booking is accepted.

**Source changes.** I added `CaseIterable` to `Lane` and `BookingError` in `Sources/Bowling/LanePrice.swift`. That lets cells like `deluxe` and `noHours` convert without any test-side conversion code. It adds no behaviour.

**Case count.** There were 6 cases before and 19 now:
- Pricing has 7 cases: the original five, plus the new 3-hour boundary row and the 4-hour member of the value set.
- Rejection has 12 cases, from crossing 3 lanes with 2 membership values on each of its 2 rows. This is new coverage.

The free-after-3-hours limit and the 80 % member rate are not columns. They're private to `LanePrice` and not exposed as constants, so a column could not be checked against the app. The rows show them, and the doc comment states them.