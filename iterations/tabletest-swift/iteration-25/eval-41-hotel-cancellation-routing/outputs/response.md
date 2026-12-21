I wrote the tests in `Tests/HotelBookingTests/CancellationFeeTests.swift`. They compile, and they fail against the unimplemented stub, as intended. I used TableTest `@TableTest` tables rather than plain `@Test(arguments:)`, since the package already depends on tabletest-swift. I left `cancellationFee` untouched.

`swift test` runs 7 cases and all 7 fail, each with `NotImplemented()`.

**Fee by notice** (`chargesTheCancellationFeeByNotice`): one table with 6 cases from 4 rows. Each of the three bounded tiers uses a value set that covers both of its edge days.

| Scenario | Days before check-in | Booking value | Fee |
|---|---|---|---|
| Month or more of notice | 30 | 400 | 0 |
| Between a week and a month of notice | {7, 29} | 300 | 150 |
| Under a week of notice | {1, 6} | 250 | 200 |
| Day of check-in | 0 | 180 | 180 |

- **Boundaries:** 30 and 29 straddle the free/50% boundary, 7 and 6 the 50%/80% boundary, and 1 and 0 the 80%/full boundary.
- **Booking value:** it is a column that differs per row, so the table shows the fee is a share of the value and not a flat amount.

**Rejection** (`rejectsCancellationOnceTheStayHasStarted`): a separate plain `@Test` that expects `CancellationError.stayAlreadyStarted` for `daysBeforeCheckIn: -1`. It is not in the fee table because that table still states the fee tiers without it. I didn't add a case further past -1, since it would reject for no new reason.

**Assumptions** (also in the doc comments):
- **Days:** `daysBeforeCheckIn` is whole days, and a negative value means the stay has started. That is how the stub's doc comment defines it.
- **Rounding:** the spec doesn't say how to round fees in whole euros. I used booking values where every share is a whole number, so the tests don't fix a rounding rule. Add rows once you decide one, for example an odd value at 50%.