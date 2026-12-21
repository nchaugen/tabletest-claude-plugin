The tests are written in `Tests/HotelBookingTests/CancellationFeeTests.swift`. They compile, and all 9 cases fail on the stub (`NotImplemented()` or a wrong-error mismatch), as you expected. I ran `swift build --build-tests` and `swift test`.

The package already depends on TableTest, so I used `@TableTest` tables, which run as Swift Testing tests.

**Fee ladder** (`chargesCancellationFeeByDaysBeforeCheckIn`) has one row per tier. Each tier's value set uses its first and last days, so both sides of every boundary are covered (30 and 29, 7 and 6, 1 and 0). Each row has a different booking value.

| Tier | Days before check-in | Booking value (€) | Fee (€) |
|---|---|---|---|
| A month or more ahead | 30, 365 | 480 | 0 |
| A week to under a month ahead | 7, 29 | 300 | 150 |
| Within the final week | 1, 6 | 250 | 200 |
| On the day of check-in | 0 | 120 | 120 |

**Rejection** (`rejectsCancellationOnceTheStayHasStarted`) is its own table, because the ladder still makes sense without it. One row uses -1 days with booking values 0 and 480, and expects `stayAlreadyStarted`.

**Changes to existing code:** I added `Codable` to `CancellationError` in `Sources/HotelBooking/CancellationPolicy.swift`. TableTest needs it to read the expected error from a table cell. `cancellationFee` is still unimplemented.

**Assumptions** (also in the doc comments):
- A negative `daysBeforeCheckIn` means the stay has started, as the stub's doc comment says.
- Fees are whole euros. I chose booking values that divide exactly (for example 300 × 50% = 150), so rounding for fractional fees is unspecified and untested. You may want to decide that rule before implementing.