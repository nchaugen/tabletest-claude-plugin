import TableTest
import Testing
@testable import HotelBooking

struct CancellationFeeTests {
    /// Assumptions: booking values are whole euros, and the fee is returned in whole euros.
    /// The rules do not say how to round, so every booking value here divides evenly
    /// (50% and 80% give whole euros) and rounding is left unspecified.
    /// The booking value differs per tier so a flat fee cannot pass.
    /// Each range tier's row carries both of its edges as a value set: 30 is the first day of
    /// the free tier, 7 and 29 are the edges of the half-price tier, 1 and 6 of the 80% tier.
    @TableTest("Charges a share of the booking value by days before check-in", table: """
        Scenario                    | Booking Value (EUR) | Days Before Check-In | Fee (EUR)?
        A month or more ahead       | 500                 | {30, 365}            | 0
        Between a week and a month  | 300                 | {7, 29}              | 150
        Within the final week       | 250                 | {1, 6}               | 200
        Day of check-in             | 180                 | 0                    | 180
        """)
    func chargesAShareOfTheBookingValue(bookingValue: Int, daysBeforeCheckIn: Int, fee: Int) throws {
        #expect(try cancellationFee(bookingValue: bookingValue, daysBeforeCheckIn: daysBeforeCheckIn) == fee)
    }

    /// A negative number of days before check-in means the stay has started.
    /// The booking value is held at 200; the rule does not read it.
    @TableTest("Rejects cancellation once the stay has started", table: """
        Scenario                 | Days Before Check-In | Rejected?
        Day of check-in          | 0                    |
        Day after check-in       | -1                   | stayAlreadyStarted
        """)
    func rejectsCancellationOnceTheStayHasStarted(daysBeforeCheckIn: Int, rejected: CancellationError?) throws {
        #expect(try errorThrown(as: CancellationError.self) {
            _ = try cancellationFee(bookingValue: 200, daysBeforeCheckIn: daysBeforeCheckIn)
        } == rejected)
    }

    private func errorThrown<E: Error>(as type: E.Type, by action: () throws -> Void) throws -> E? {
        do {
            try action()
            return nil
        } catch let error as E {
            return error
        }
    }
}
