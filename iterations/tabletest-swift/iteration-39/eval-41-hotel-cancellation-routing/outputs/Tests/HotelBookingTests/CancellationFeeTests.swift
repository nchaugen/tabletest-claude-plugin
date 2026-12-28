import TableTest
import Testing
@testable import HotelBooking

struct CancellationFeeTests {
    /// Booking values are in euros, chosen so every fee is a whole number of euros.
    /// Rounding of fees that are not whole euros is not specified and not tested.
    @TableTest("Charges a share of the booking value by days before check-in", table: """
        Scenario                        | Booking Value (EUR) | Days Before Check-In | Fee (EUR)?
        A month or more ahead           | 300                 | 30                   | 0
        Between a week and a month away | 300                 | {7, 29}              | 150
        Within the final week           | 250                 | {1, 6}               | 200
        Day of check-in                 | 250                 | 0                    | 250
        """)
    func chargesBookingShareByDaysBeforeCheckIn(bookingValue: Int, daysBeforeCheckIn: Int, fee: Int) throws {
        #expect(try cancellationFee(bookingValue: bookingValue, daysBeforeCheckIn: daysBeforeCheckIn) == fee)
    }

    /// A negative number of days before check-in means the stay has already started.
    /// Assumption: the booking value does not influence the rejection, so it varies.
    @TableTest("Rejects a cancellation once the stay has started", table: """
        Scenario                 | Booking Value (EUR) | Days Before Check-In | Rejected?
        Arrival day              | {100, 250}          | 0                    |
        Day after check-in       | {100, 250}          | -1                   | stayAlreadyStarted
        """)
    func rejectsACancellationOnceTheStayHasStarted(
        bookingValue: Int, daysBeforeCheckIn: Int, rejected: CancellationError?
    ) throws {
        #expect(
            try errorThrown(as: CancellationError.self) {
                _ = try cancellationFee(bookingValue: bookingValue, daysBeforeCheckIn: daysBeforeCheckIn)
            } == rejected
        )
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
