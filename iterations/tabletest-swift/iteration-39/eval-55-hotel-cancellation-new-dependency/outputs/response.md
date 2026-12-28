I wrote the tests in `Tests/HotelBookingTests/CancellationFeeTests.swift`. They compile, and they fail against the unimplemented stub. All 11 cases fail with `NotImplemented()`, as intended. The stub is untouched.

**Tables**
- **`chargesMoreTheCloserCheckInIs`** covers the fee ladder, with the columns Booking Value, Days Before Check-in and `Fee (EUR)?`. It has one row per tier. Each of the 30/29, 7/6 and 1/0 boundaries is tested from both sides. The free tier uses the value set `{30, 90}`.
- **`rejectsCancellingOnceTheStayHasStarted`** pairs day 0, which is accepted, with day −1, which throws `stayAlreadyStarted`. The two rows form one boundary, so they share a table. Booking value is `{100, 500}` here, which checks that the rejection doesn't depend on it.

**Changes beyond the tests**
- **New dependency:** I added TableTest (`tabletest-swift`, `from: "0.5.0"`) to `Package.swift`, on the `HotelBookingTests` target only. The shipped `HotelBooking` target doesn't depend on it.
  - Xcode asks once to trust the `TableTestMacros` macro (**Trust & Enable**).
  - `xcodebuild` on a CI machine needs `-skipMacroValidation`.
- **`CancellationError` conformance:** I added `CaseIterable` to the enum. That's what lets a table cell read `stayAlreadyStarted`.

**Assumptions**
- Day 30 and later is free, and any negative `daysBeforeCheckIn` means the stay has started.
- Booking values are whole euros, and the rows only use values that give whole-euro fees. The brief doesn't say how to round, so rounding isn't tested.
- Fees are expected as whole numbers of euros, matching the stub's `Int` return type.