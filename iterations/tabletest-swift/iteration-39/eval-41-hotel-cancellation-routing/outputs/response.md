I wrote two table-driven tests for `cancellationFee` in `Tests/HotelBookingTests/CancellationFeeTests.swift`. They compile and all 10 cases fail with `NotImplemented()`, as expected. The stub is untouched.

**Fee table.** "Charges a share of the booking value by days before check-in" has four rows. Value sets turn the rows into 6 cases:

| Scenario | Value (€) | Days before check-in | Fee (€) |
|---|---|---|---|
| A month or more ahead | 300 | 30 | 0 |
| Between a week and a month away | 300 | {7, 29} | 150 |
| Within the final week | 250 | {1, 6} | 200 |
| Day of check-in | 250 | 0 | 250 |

The cases at 30, 29, 7, 6, 1 and 0 days cover every tier and both sides of each boundary.

**Rejection table.** "Rejects a cancellation once the stay has started" has two rows. At 0 days nothing is rejected, and at -1 day `stayAlreadyStarted` is thrown. Each row also varies the booking value, which shows the rejection doesn't depend on it. This table gives 4 cases.

**Changes beyond the tests**
- **`Codable`:** I added `Codable` to `CancellationError` in `Sources/HotelBooking/CancellationPolicy.swift`. A table cell can only read the error if the enum is `Codable`. The change adds no behaviour.
- **Dependency:** `Package.swift` already had TableTest, so I didn't change it. Its constraint is `from: "0.3.0"`, while the skill's guidance assumes 0.5.0 or later. The tables built and ran fine on whatever version resolved, so I left it.

**Assumptions**
- Booking values are whole euros, picked so every fee is a whole number. The rules don't say how to round, so I didn't test it.
- A negative `daysBeforeCheckIn` means the stay has started, as the stub's doc comment says.
- The 50%, 80% and full-value percentages appear only through the expected fees. The tables have no percentage column.