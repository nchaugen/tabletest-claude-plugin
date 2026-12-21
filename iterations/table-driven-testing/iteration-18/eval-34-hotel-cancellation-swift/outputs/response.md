I wrote the tests in `Tests/HotelBookingTests/CancellationFeeTests.swift`. They compile, and all 8 cases fail against the stub with `NotImplemented`, as you wanted. I left the stub unchanged.

**Fee test** (`chargesFeeByDaysBeforeCheckIn`): one table with six rows, each a labelled `FeeCase` struct. The booking value is 200 in every row.

| Days before check-in | Fee |
|---|---|
| 30 | 0 |
| 29 | 100 |
| 7 | 100 |
| 6 | 160 |
| 1 | 160 |
| 0 | 200 |

The rows sit on both sides of each tier boundary: 30/29, 7/6 and 1/0. I added no rows further inside a tier, since they wouldn't test anything new.

**Rejection test** (`rejectsCancellationAfterCheckIn`): a separate test that uses `#expect(throws: CancellationError.stayAlreadyStarted)`. It has two rows at -1 days, with booking values 200 and 5000, to show the booking value doesn't change the outcome.

**Assumptions**
- `daysBeforeCheckIn` is a whole number of days, 0 means the day of check-in, and anything negative means the stay has started. This follows the stub's doc comment.
- Fees are whole euros. I used 200 so every percentage comes out exact, so rounding is not specified by these tests. If you want a rounding rule, say what it should be and I'll add rows for it.

The package builds with Swift tools 6.0, and I changed `FeeCase` from `private` to internal because Swift Testing's `@Test` method needs to see it.