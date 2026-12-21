I wrote the tests in `Tests/HotelBookingTests/CancellationFeeTests.swift`. They compile, and all 7 cases fail against the unimplemented stub (6 fee cases and 1 rejection case). The fee cases fail with `NotImplemented`. The rejection case fails because `NotImplemented` is thrown instead of `stayAlreadyStarted`. I left the stub untouched and deleted the empty `.gitkeep` from the test folder.

**Fee test** (`chargesShareOfBookingValue`) has one row per tier. Each tier boundary is covered from both sides, using `bookingValue` and `daysBeforeCheckIn` as inputs and `fee` as the expected value:

| Days before check-in | Booking value | Expected fee |
|---|---|---|
| 30 | 200 | 0 |
| 29 | 200 | 100 |
| 7 | 150 | 75 |
| 6 | 200 | 160 |
| 1 | 150 | 120 |
| 0 | 200 | 200 |

**Rejection test** (`rejectsCancellationOfStartedStay`) checks that -1 days (the stay has started) throws `CancellationError.stayAlreadyStarted`. It is a separate test from the fees, because the fee ladder still makes sense without the rejection case. It has one row; a value further past -1 would add nothing.

**Assumptions**
- `daysBeforeCheckIn` is in whole days, 0 means the day of check-in, and negative means the stay has started. This matches the stub's doc comment.
- The rules don't say how to round, so I picked booking values that give whole-euro fees (for example 150 × 50% = 75).