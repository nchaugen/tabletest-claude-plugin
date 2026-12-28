I wrote the tests in `Tests/HotelBookingTests/CancellationFeeTests.swift`. They compile and all 7 cases fail against the stub with `NotImplemented`, as intended. I left the stub unimplemented and added no dependencies. The package already uses Swift Testing, so each test is a plain `@Test(arguments:)` with labelled tuples.

**Tests**
- **Fee by tier:** one test with six rows, each pairing the days before check-in and the booking value with the expected fee. Every boundary is checked from both sides:

  | Days before check-in | Booking value | Expected fee |
  |---|---|---|
  | 30 | 400 | 0 |
  | 29 | 400 | 200 |
  | 7 | 200 | 100 |
  | 6 | 200 | 160 |
  | 1 | 300 | 240 |
  | 0 | 300 | 300 |

- **Started stay:** a separate test that uses `#expect(throws: CancellationError.stayAlreadyStarted)` with `daysBeforeCheckIn: -1`. It sits apart from the fee table because the fee tiers still make sense without it. One row is enough, since going further past the boundary adds nothing.

**Assumptions**
- Amounts are whole euros, and I chose booking values so every fee comes out exact. Rounding for values that don't divide evenly (for example 50% of 1 €) isn't specified here, so you may want to decide that rule and add rows for it.
- `daysBeforeCheckIn` is whole days remaining, 0 is the check-in day, and a negative number means the stay has started. This is how the stub's doc comment defines it.
- A zero booking value and larger positive day counts aren't covered. They don't add a case beyond the boundaries above.

I also deleted the empty `Tests/HotelBookingTests/.gitkeep`, since the directory now has a real file.