I wrote the tests in `Tests/HotelBookingTests/CancellationFeeTests.swift`. They compile, and all 11 cases fail against the stub with `NotImplemented()`, as expected. I didn't change the stub, and I added no dependencies.

The package doesn't use TableTest, so I used plain Swift Testing `@Test(arguments:)` tables. Each row is a small struct carrying a scenario name, so the report shows which case failed.

**Fee ladder (8 rows, one test).** The columns are days before check-in, booking value and the expected fee.
- It covers both sides of every boundary: 30/29, 7/6 and 1/0.
- Two more rows use a booking value of 350 (fees 175 and 280), so the fee can't be a fixed amount.

**Rejection (3 cases, separate test).** It uses `#expect(throws: CancellationError.stayAlreadyStarted)` at `daysBeforeCheckIn: -1`. The booking values 0, 200 and 1000 show the error doesn't depend on the booking value.

**Assumptions**
- `daysBeforeCheckIn` is whole days, and a negative value means the stay has started. This matches the stub's doc comment.
- Fees are whole euros. I picked booking values where 50% and 80% come out exact, because the rules don't say how to round otherwise.
- The percentage and the fee are checked together, because `cancellationFee` only returns the fee.