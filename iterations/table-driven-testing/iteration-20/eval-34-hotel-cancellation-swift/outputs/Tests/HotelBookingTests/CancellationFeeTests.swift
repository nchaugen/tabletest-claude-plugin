import Testing
@testable import HotelBooking

// Assumptions:
// - Amounts are whole euros; booking values below are chosen so every fee is exact,
//   so rounding is deliberately not specified here.
// - `daysBeforeCheckIn` is the number of whole days left; 0 is the day of check-in
//   and a negative number means the stay has started (see the stub's doc comment).
// - The tiers are one ladder, so each boundary is straddled once, in the pair of rows around it.

@Suite("Cancellation fee")
struct CancellationFeeTests {

    @Test("Charges a share of the booking value by days before check-in", arguments: [
        (scenario: "30 days is the first free day",   daysBeforeCheckIn: 30, bookingValue: 400, fee: 0),
        (scenario: "29 days is the last half-fee day", daysBeforeCheckIn: 29, bookingValue: 400, fee: 200),
        (scenario: "7 days is the first half-fee day", daysBeforeCheckIn: 7,  bookingValue: 200, fee: 100),
        (scenario: "6 days is the last 80% day",       daysBeforeCheckIn: 6,  bookingValue: 200, fee: 160),
        (scenario: "1 day is the first 80% day",       daysBeforeCheckIn: 1,  bookingValue: 300, fee: 240),
        (scenario: "check-in day itself",              daysBeforeCheckIn: 0,  bookingValue: 300, fee: 300),
    ])
    func chargesShareOfBookingValue(scenario: String, daysBeforeCheckIn: Int, bookingValue: Int, fee: Int) throws {
        #expect(try cancellationFee(bookingValue: bookingValue, daysBeforeCheckIn: daysBeforeCheckIn) == fee)
    }

    @Test("Rejects cancellation once the stay has started", arguments: [
        (scenario: "one day after check-in", daysBeforeCheckIn: -1, bookingValue: 300),
    ])
    func rejectsStartedStay(scenario: String, daysBeforeCheckIn: Int, bookingValue: Int) {
        #expect(throws: CancellationError.stayAlreadyStarted) {
            try cancellationFee(bookingValue: bookingValue, daysBeforeCheckIn: daysBeforeCheckIn)
        }
    }
}
