I wrote `src/test/java/com/example/bikeshare/TripFeeTest.java`. The build passes today with 18 test cases, and it fails once BIKE-417 is fixed.

I checked the failing case by temporarily applying the one-character fix (`minutes <= 30`). The build failed in the BIKE-417 test, and the message says to delete that test and move 30 into the free table. I then restored `TripFee`, so it is unchanged, and the build is green again.

The tests are four `@TableTest` tables:
- **Free trips:** 0 and 29 minutes cost 0.
- **Hourly ladder:** one row per started hour, 1 to 6. The edges are 31/60, 61/120, 121/180, 181/240, 241/300 and 301/360, costing 25, 50, 75, 100, 125 and 150. Minute 31 is the first value past the free limit.
- **Cap:** 361 and 420 minutes (the 7th hour, 175 uncapped) and a 1440-minute trip all cost 150. The 360-minute edge in the ladder sits right below the cap, so the pair straddles it.
- **BIKE-417 tripwire:** 30 minutes is asserted to cost 25, the faulty value. Its `@Description` and failure message spell out what to do when it fails.

Decisions and assumptions:
- **Tripwire shape:** I pinned today's wrong value instead of using `@Disabled`, because a disabled test never tells you when the fix lands. While the bug exists, the tests record 25 as the current behaviour, not as correct.
- **30 minutes in the free table:** I left 30 out of the free-trip table, since the rules say it belongs there. After the fix, delete the tripwire method and change that table's value set from `{0, 29}` to `{0, 30}`.
- **Threshold columns:** `Free Limit (minutes)` and `Fee Cap (kroner)` are columns that `forMinutes` doesn't take. They show the thresholds the rows straddle, and the rows fail if the code's constants differ.
- **Negative minutes:** I didn't test them, because the JavaDoc doesn't say what they should do.