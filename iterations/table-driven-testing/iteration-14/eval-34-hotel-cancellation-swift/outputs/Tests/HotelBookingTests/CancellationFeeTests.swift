import Testing
@testable import HotelBooking

// Assumptions:
// - `daysBeforeCheckIn` is whole days; 0 is the day of check-in, negative means the stay has started.
// - Booking values are chosen so every percentage is a whole euro amount; rounding is not specified.
// - The fee ladder and the rejection of started stays are separate rules, so they are separate tests.

@Test("Charges a share of the booking value by days before check-in", arguments: [
    (scenario: "first day of the free window",    bookingValue: 200, daysBeforeCheckIn: 30, fee: 0),
    (scenario: "last day before the free window", bookingValue: 200, daysBeforeCheckIn: 29, fee: 100),
    (scenario: "first day of the half-fee window",bookingValue: 150, daysBeforeCheckIn: 7,  fee: 75),
    (scenario: "last day before the half-fee window", bookingValue: 200, daysBeforeCheckIn: 6, fee: 160),
    (scenario: "last day before check-in",        bookingValue: 150, daysBeforeCheckIn: 1,  fee: 120),
    (scenario: "day of check-in",                 bookingValue: 200, daysBeforeCheckIn: 0,  fee: 200),
])
func chargesShareOfBookingValue(scenario: String, bookingValue: Int, daysBeforeCheckIn: Int, fee: Int) throws {
    #expect(try cancellationFee(bookingValue: bookingValue, daysBeforeCheckIn: daysBeforeCheckIn) == fee)
}

@Test("Rejects cancellation once the stay has started", arguments: [
    (scenario: "day after check-in", bookingValue: 200, daysBeforeCheckIn: -1),
])
func rejectsCancellationOfStartedStay(scenario: String, bookingValue: Int, daysBeforeCheckIn: Int) {
    #expect(throws: CancellationError.stayAlreadyStarted) {
        try cancellationFee(bookingValue: bookingValue, daysBeforeCheckIn: daysBeforeCheckIn)
    }
}
