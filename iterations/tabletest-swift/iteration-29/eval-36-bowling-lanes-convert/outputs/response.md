I replaced the six tests in `LanePriceTests.swift` with two `@TableTest` functions. `swift build --build-tests` and `swift test` both pass (7 + 2 cases).

**Pricing** (`Prices a lane booking by lane, hours and membership`) has these columns: Lane, Hours, Member, Price (EUR)?. The lane rate, the three-hour cap and the member discount all feed one price, so they share one table. The seven rows are:
- standard lane at 1, 2, 3 and 4 hours;
- deluxe at 2 hours;
- kids at 1 hour;
- a member on deluxe at 2 hours.

**Rejection** (`Rejects a booking without hours`) is its own table, with 1 hour accepted beside 0 hours rejected. The `Rejected?` column holds the error, so the assertion has no branch. It uses an `errorThrown` helper at the bottom of the struct. The helper catches the error and returns it, and the table compares it with the expected case.

**Change outside the tests:** I added `CaseIterable` to `Lane` and `BookingError` in `Sources/Bowling/LanePrice.swift`. That lets the cells read `deluxe` and `noHours` directly. It adds no behaviour, and no decoding code went into the app.

**Case count:** The old tests had six cases and the tables have nine.
- **Three more standard-lane hour rows:** the old tests only covered 2 hours and 5 hours on standard. I added 1 hour, 3 hours and 4 hours so the table shows 30, 60 and 90 for the first three hours and the cap at the fourth.
- **5-hour case replaced:** the 4-hour row straddles the cap and covers the same rule, so I did not keep a separate 5-hour row.
- **Two obligations merged:** the old 2-hour standard test is now the 2-hour row.
- **New accepted row:** the "Shortest booking" row (1 hour, accepted) is the accepted side of the rejection boundary.

**Assumptions:**
- **Held-constant values:** the three-hour cap is not an input or constant in the app, so it can't be a column. I stated it and the 80 % member rate in the doc comment, and the hours and member columns straddle both.
- **Lane in the rejection table:** the rejection table fixes the lane at `standard`.