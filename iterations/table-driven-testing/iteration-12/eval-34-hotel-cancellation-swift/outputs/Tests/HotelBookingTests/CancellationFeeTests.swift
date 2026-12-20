import Testing
@testable import HotelBooking

// Assumptions:
// - `daysBeforeCheckIn` is whole days; 0 is the day of check-in, negative means the stay has started.
// - Booking values are whole euros chosen so every percentage is exact; rounding is not specified.
// - Fee tiers are decided by days alone, so the booking value is a column but held at 200 euros.

@Test("Charges a cancellation fee by days before check-in", arguments: [
    (scenario: "first day of the free window",   bookingValue: 200, daysBeforeCheckIn: 30, fee: 0),
    (scenario: "last day before the free window", bookingValue: 200, daysBeforeCheckIn: 29, fee: 100),
    (scenario: "last day of the half-fee window", bookingValue: 200, daysBeforeCheckIn: 7,  fee: 100),
    (scenario: "first day of the 80% window",     bookingValue: 200, daysBeforeCheckIn: 6,  fee: 160),
    (scenario: "last day of the 80% window",      bookingValue: 200, daysBeforeCheckIn: 1,  fee: 160),
    (scenario: "day of check-in",                 bookingValue: 200, daysBeforeCheckIn: 0,  fee: 200),
])
func cancellationFeeByDaysBeforeCheckIn(
    scenario: String, bookingValue: Int, daysBeforeCheckIn: Int, fee: Int
) throws {
    #expect(try cancellationFee(bookingValue: bookingValue, daysBeforeCheckIn: daysBeforeCheckIn) == fee)
}

@Test("Rejects cancellation once the stay has started")
func rejectsCancellationAfterCheckIn() {
    #expect(throws: CancellationError.stayAlreadyStarted) {
        try cancellationFee(bookingValue: 200, daysBeforeCheckIn: -1)
    }
}
