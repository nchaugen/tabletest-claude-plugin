I wrote two table-driven tests in `Tests/HotelBookingTests/CancellationFeeTests.swift`. They compile (`swift build --build-tests` passes) and fail as expected, because `cancellationFee` still throws `NotImplemented`. The stub's logic is untouched.

**What the tests cover**
- **`chargesAShareOfTheBookingValue`** has four rows, with a booking value of €200 held in a column. The `{7, 29}` and `{1, 6}` rows run each tier's first and last day, so every boundary is tested from both sides. That gives six cases.

  | Days before check-in | Fee (€) |
  |---|---|
  | 30 | 0 |
  | 7 and 29 | 100 |
  | 1 and 6 | 160 |
  | 0 | 200 |

- **`rejectsACancellationOnceTheStayHasStarted`** has two rows. Day 0 is accepted with no error, and day -1 must throw `stayAlreadyStarted`. The error is an expectation column, and no row branches in the test body.

**Assumptions**
- A negative `daysBeforeCheckIn` means the stay has started. This follows the stub's doc comment.
- Fees are whole euros, so €200 gives exact results at 50% and 80%. How to round fees on other booking values isn't specified, so I left rounding out of these tests.
- I tested only one value past each boundary and none further out, such as 90 days or -30 days, since extra rows past the same boundary add nothing.

**Changes outside the test file**
- I added `CaseIterable` to `CancellationError` in `CancellationPolicy.swift`. It lets a table cell read the case name `stayAlreadyStarted`. It adds no behaviour.
- `Package.swift` already had TableTest on the test target, so I didn't change it. It pins `from: "0.3.0"`, and the skill's guidance assumes at least 0.5.0. SwiftPM resolves any later 0.x release, and the build worked.
- Xcode asks once to trust the `TableTestMacros` macro (**Trust & Enable**). `xcodebuild` on CI needs `-skipMacroValidation`.

**Test run:** all 8 cases fail with `NotImplemented`, as expected. They include the two day-0 rows, which fail because the stub throws instead of returning a fee or no error.