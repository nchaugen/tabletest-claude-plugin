import Testing
@testable import HotelBooking

// Assumptions (the spec leaves these open):
// - `daysBeforeCheckIn` counts whole days; 0 is the day of check-in, negative means the stay has started.
// - Fees are whole euros. Booking values are chosen so every percentage is exact,
//   so rounding behaviour is deliberately not specified here.
// - Tier boundaries are pinned at 30/29, 7/6 and 1/0 days; the fee is read from the booking value only.

struct FeeCase: CustomTestStringConvertible, Sendable {
    let scenario: String
    let bookingValue: Int
    let daysBeforeCheckIn: Int
    let fee: Int

    var testDescription: String { scenario }
}

@Suite("Cancellation fee")
struct CancellationFeeTests {
    @Test("Charges a fee by days before check-in", arguments: [
        FeeCase(scenario: "first day of the free window",        bookingValue: 200, daysBeforeCheckIn: 30, fee: 0),
        FeeCase(scenario: "day before the free window",          bookingValue: 200, daysBeforeCheckIn: 29, fee: 100),
        FeeCase(scenario: "first day of the one-week window",    bookingValue: 200, daysBeforeCheckIn: 7,  fee: 100),
        FeeCase(scenario: "day before the one-week window",      bookingValue: 200, daysBeforeCheckIn: 6,  fee: 160),
        FeeCase(scenario: "last day before check-in",            bookingValue: 200, daysBeforeCheckIn: 1,  fee: 160),
        FeeCase(scenario: "day of check-in",                     bookingValue: 200, daysBeforeCheckIn: 0,  fee: 200),
    ])
    func chargesFeeByDaysBeforeCheckIn(_ c: FeeCase) throws {
        #expect(try cancellationFee(bookingValue: c.bookingValue, daysBeforeCheckIn: c.daysBeforeCheckIn) == c.fee)
    }

    @Test("Rejects cancellation once the stay has started", arguments: [
        (scenario: "day after check-in, small booking", bookingValue: 200, daysBeforeCheckIn: -1),
        (scenario: "day after check-in, large booking", bookingValue: 5000, daysBeforeCheckIn: -1),
    ])
    func rejectsCancellationAfterCheckIn(scenario: String, bookingValue: Int, daysBeforeCheckIn: Int) {
        #expect(throws: CancellationError.stayAlreadyStarted) {
            try cancellationFee(bookingValue: bookingValue, daysBeforeCheckIn: daysBeforeCheckIn)
        }
    }
}
