I wrote the table-driven tests in `Tests/HotelBookingTests/CancellationFeeTests.swift`. They compile, and all 9 cases fail with `NotImplemented`, which is the expected state before the fee logic exists. The project already depends on TableTest, so I used `@TableTest` rather than plain `@Test(arguments:)`.

**The two tables**
- **Fee tiers** ("Charges a share of the booking value by days before check-in"): one row per tier, with the first and last day of each range as a value set.

  | Scenario | Booking value (EUR) | Days before check-in | Fee (EUR) |
  |---|---|---|---|
  | A month or more ahead | 500 | 30, 365 | 0 |
  | Between a week and a month | 300 | 7, 29 | 150 |
  | Within the final week | 250 | 1, 6 | 200 |
  | Day of check-in | 180 | 0 | 180 |

- **Rejection** ("Rejects cancellation once the stay has started"): day 0 is accepted and day -1 throws `stayAlreadyStarted`. I kept it in its own table because the fee table still states the tiers without it. It compares the thrown error as a value, so there's no branching in the test body.

**Changes to the source**
I added `Codable` to `CancellationError` so a table cell can read `stayAlreadyStarted`. The `cancellationFee` stub is untouched.

**Assumptions**
- A negative `daysBeforeCheckIn` means the stay has started, as the stub's doc comment says.
- Rounding isn't specified, so every booking value divides evenly at 50% and 80%. The tests don't pin rounding down.
- The booking value differs per tier, so a flat fee can't pass. The side effect is that the fee changes at each boundary partly because the booking value changes too.
- The rejection table fixes the booking value at 200, since that rule doesn't read it. This is noted in its doc comment.