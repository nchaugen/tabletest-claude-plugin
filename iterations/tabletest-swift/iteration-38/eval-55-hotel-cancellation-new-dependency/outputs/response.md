I wrote the tests in `Tests/HotelBookingTests/CancellationFeeTests.swift`. They compile (`swift build --build-tests` succeeds) and fail as intended: all 11 cases fail with `NotImplemented`, because the stub is untouched.

**Tests**

There are two `@TableTest` tables, because the fee tiers and the rejection are separate rules.

- **`chargesCancellationFeeByDaysBeforeCheckIn`** has one row per tier. Each tier's row lists its first and last day, so every boundary is covered from both sides: 29|30, 6|7 and 0|1. The tiers are 0%, 50%, 80% and 100%, with booking values 450, 300, 250 and 180 (€). The table has `Days Before Check-in` and `Booking Value (€)` as inputs and `Fee (€)?` as the expected result.
- **`rejectsCancellationOnceTheStayHasStarted`** pairs day 0, which is accepted, with day -1, which throws `stayAlreadyStarted`. The expected `Rejected?` cell is blank when nothing is thrown. Booking value is varied with `{0, 450}` to show it doesn't affect whether cancellation is allowed.

**Changes outside the test file**

- **`Package.swift`:** I added TableTest (`from: "0.5.0"`) as a dependency of the test target only. Shipped code does not depend on it, and the tools version is unchanged. Xcode asks once to trust the `TableTestMacros` macro (**Trust & Enable**). `xcodebuild` on CI needs `-skipMacroValidation`.
- **`CancellationPolicy.swift`:** I added `Codable` to `CancellationError`, so a table cell can read `stayAlreadyStarted`. The synthesized conformance adds no behaviour, and the `cancellationFee` stub is untouched.

**Assumptions**

- `daysBeforeCheckIn` counts whole days, and negative means the stay has started, as the stub's doc comment says.
- The spec doesn't say how to round fractional fees, so the booking values give exact euro fees. Rounding is not covered.
- "30 or more" has no upper end, so 365 stands in for far ahead.
- The tier isn't visible outside the function, so the tier and the amount are checked together. The doc comment says so.