I wrote two table-driven tests for `cancellationFee` in `Tests/HotelBookingTests/CancellationFeeTests.swift`. The package builds, and all 10 test cases fail with `NotImplemented`, as expected against the stub.

The project already uses TableTest, so I used `@TableTest` tables rather than plain `@Test(arguments:)`.

**Fee by days before check-in** (6 cases):

| Scenario | Days before check-in | Fee on a 200 EUR booking |
|---|---|---|
| Early window | 30 | 0 |
| Mid window | 7 and 29 | 100 |
| Final-week window | 1 and 6 | 160 |
| Check-in day | 0 | 200 |

The first and last day of each tier are in the table, so every boundary is checked from both sides: 30 against 29, 7 against 6, and 1 against 0.

**Rejection once the stay has started** (4 cases): day 0 doesn't throw, and day -1 throws `stayAlreadyStarted`. It's a separate table because the fee table still makes sense without the rejection row. The booking value is varied (50 and 200) to show it doesn't affect the outcome.

**Assumptions and changes**
- **Rounding:** the brief doesn't say how a fee like 50% of 99 should round. I used values that divide evenly and noted the open question in the doc comment.
- **Fee and percentage:** the percentage isn't observable on its own, so the tier and the arithmetic are checked together. That's noted in the doc comment too.
- **One change outside the tests:** I added `Codable` to `CancellationError` so a table cell can read `stayAlreadyStarted`. The `cancellationFee` stub is still unimplemented.