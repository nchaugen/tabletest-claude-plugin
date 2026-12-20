I wrote the tests in `Tests/HotelBookingTests/CancellationFeeTests.swift`. They compile, and they fail against the unimplemented stub, as intended. All 6 fee rows and the rejection test fail with `NotImplemented`. I left the stub untouched.

**Fee table.** One test, `@Test(arguments:)`, with one labelled-tuple row per case and a scenario name on each row. The body is a single `#expect`.

| Days before check-in | Fee on a 200 booking |
|---|---|
| 30 | 0 |
| 29 | 100 |
| 7 | 100 |
| 6 | 160 |
| 1 | 160 |
| 0 | 200 |

The rows sit on both sides of every boundary (30/29, 7/6, 1/0). I left out further-in-range cases such as 45 days, because they test nothing the boundary rows don't.

**Rejection.** `daysBeforeCheckIn: -1` must throw `CancellationError.stayAlreadyStarted`. I kept it in its own test with `#expect(throws:)`. The fee ladder still makes sense without it, and a branching body would break the table-driven rule. One case is enough, since -5 would fail for the same reason.

**Assumptions** (also noted in the test file):
- `daysBeforeCheckIn` is whole days: 0 is check-in day and negative means the stay has started. This matches the stub's doc comment.
- The brief doesn't say how to round, so every booking value is a whole number of euros where the percentages come out exact. If you want a rounding rule, add rows for it once you've decided.
- Booking value is a column but stays at 200 in every row, because the tiers depend only on the days.