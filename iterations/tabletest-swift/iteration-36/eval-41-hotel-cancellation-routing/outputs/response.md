I wrote the tests in `Tests/HotelBookingTests/CancellationFeeTests.swift`. The package builds and all 10 test cases fail, because the stub throws `NotImplemented`. The stub itself is unchanged.

There are two `@TableTest` tables, because the fee rule and the rejection rule are separate. The package already depends on tabletest-swift, so I used `@TableTest` rather than plain `@Test(arguments:)`.

**Fee table** ("Charges a share of the booking value that grows as check-in nears"):

| Scenario | Booking Value (€) | Days Before Check-In | Fee (€)? |
|---|---|---|---|
| Far ahead of check-in | 200 | 30 | 0 |
| A week or more ahead | 200 | {29, 7} | 100 |
| Inside the final week | 200 | {6, 1} | 160 |
| Arrival day | 200 | 0 | 200 |

- The value sets use each band's first and last day, so every boundary is tested from both sides (30/29, 7/6, 1/0) with 6 cases in 4 rows.
- The 30-day row has no upper edge because that band is open-ended.

**Rejection table** ("Rejects cancellation once the stay has started"):

| Scenario | Booking Value (€) | Days Before Check-In | Rejected? |
|---|---|---|---|
| Arrival day | {100, 200} | 0 | (blank) |
| Day after check-in | {100, 200} | -1 | stayAlreadyStarted |

- It pairs the last allowed day with the first rejected day, so the boundary sits in one table.
- Booking value varies across both rows, so a case could show that it matters.

**Change outside the test file:** I added `CaseIterable` to `CancellationError`. That lets a table cell read `stayAlreadyStarted` directly, with no conversion code in the tests. It adds no behaviour.

**Assumptions:**
- A negative `daysBeforeCheckIn` means the stay has started, as the stub's doc comment says.
- The spec gives no rounding rule, so I used booking values where 50% and 80% come out as whole euros. Rounding is noted as open in the doc comment.