import TableTest
import Testing
@testable import HotelBooking

struct CancellationFeeTests {
    /// Fee ladder by days remaining before check-in, as a share of the booking value.
    ///
    /// Assumptions:
    /// - Amounts are whole euros. Booking values are chosen so every fee is exact;
    ///   rounding of fractional euros is not specified and not tested.
    /// - A tier is expressed by its first and last day, so each tier boundary is
    ///   straddled by the neighbouring rows (30|29, 7|6, 1|0).
    /// - The booking value does not move the tier, so each row uses a different one.
    @TableTest("""
        Scenario                      | Days Before Check-In | Booking Value (€) | Fee (€)?
        A month or more ahead         | {30, 365}            | 480               | 0
        A week to under a month ahead | {7, 29}              | 300               | 150
        Within the final week         | {1, 6}               | 250               | 200
        On the day of check-in        | 0                    | 120               | 120
        """)
    func chargesCancellationFeeByDaysBeforeCheckIn(daysBeforeCheckIn: Int, bookingValue: Int, fee: Int) throws {
        #expect(try cancellationFee(bookingValue: bookingValue, daysBeforeCheckIn: daysBeforeCheckIn) == fee)
    }

    /// The stay has started when the check-in day is already behind us (negative days).
    /// The booking value does not matter, including a booking worth nothing.
    @TableTest("""
        Scenario                 | Days Before Check-In | Booking Value (€) | Rejected?
        The day after check-in   | -1                   | {0, 480}          | stayAlreadyStarted
        """)
    func rejectsCancellationOnceTheStayHasStarted(daysBeforeCheckIn: Int, bookingValue: Int, rejected: CancellationError) {
        #expect(throws: rejected) {
            try cancellationFee(bookingValue: bookingValue, daysBeforeCheckIn: daysBeforeCheckIn)
        }
    }
}
