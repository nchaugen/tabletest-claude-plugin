import Testing
import HotelBooking

// Assumptions (the rules leave these open):
// - `daysBeforeCheckIn` is whole days; a negative value means the stay has started.
// - Fees are whole euros. Booking values are chosen so every percentage is exact,
//   because rounding for non-exact amounts is unspecified.
// - The percentage charged is not observable on its own, so the tier and the
//   arithmetic are verified together through `Fee?`.

/// One scenario row; `description` is the name shown in the test report.
struct FeeCase: CustomTestStringConvertible, Sendable {
    let description: String
    let daysBeforeCheckIn: Int
    let bookingValue: Int
    let fee: Int

    init(_ description: String, _ daysBeforeCheckIn: Int, _ bookingValue: Int, fee: Int) {
        self.description = description
        self.daysBeforeCheckIn = daysBeforeCheckIn
        self.bookingValue = bookingValue
        self.fee = fee
    }

    var testDescription: String { description }
}

@Suite("Cancellation fee")
struct CancellationFeeTests {

    @Test("Charges a share of the booking value by days before check-in", arguments: [
        FeeCase("first day of the free window",          30, 200, fee: 0),
        FeeCase("last day before the free window",       29, 200, fee: 100),
        FeeCase("last day of the half-price window",      7, 200, fee: 100),
        FeeCase("first day of the 80% window",            6, 200, fee: 160),
        FeeCase("last day of the 80% window",             1, 200, fee: 160),
        FeeCase("check-in day",                           0, 200, fee: 200),
        FeeCase("half-price window, different booking",  15, 350, fee: 175),
        FeeCase("80% window, different booking",          3, 350, fee: 280),
    ])
    func chargesFeeByDaysBeforeCheckIn(row: FeeCase) throws {
        let fee = try cancellationFee(bookingValue: row.bookingValue,
                                      daysBeforeCheckIn: row.daysBeforeCheckIn)
        #expect(fee == row.fee)
    }

    // The stay having started is the only rejection; the booking value is ignored.
    @Test("Rejects cancellation once the stay has started", arguments: [
        (daysBeforeCheckIn: -1, bookingValue: 0),
        (daysBeforeCheckIn: -1, bookingValue: 200),
        (daysBeforeCheckIn: -1, bookingValue: 1_000),
    ])
    func rejectsCancellationAfterStayStarted(daysBeforeCheckIn: Int, bookingValue: Int) {
        #expect(throws: CancellationError.stayAlreadyStarted) {
            try cancellationFee(bookingValue: bookingValue, daysBeforeCheckIn: daysBeforeCheckIn)
        }
    }
}
