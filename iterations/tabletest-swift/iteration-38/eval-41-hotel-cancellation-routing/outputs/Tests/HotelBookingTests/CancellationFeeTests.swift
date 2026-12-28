import TableTest
import Testing
@testable import HotelBooking

struct CancellationFeeTests {
    /// Booking values are whole euros. Days before check-in are whole days.
    @TableTest("Charges a share of the booking value by days before check-in", table: """
        Scenario                         | Booking Value (€) | Days Before Check-in | Fee (€)?
        A month or more before check-in  | 200               | 30                   | 0
        Last days of the month-to-week   | 200               | {7, 29}              | 100
        Last days before the final week  | 200               | {1, 6}               | 160
        Day of check-in                  | 200               | 0                    | 200
        """)
    func chargesAShareOfTheBookingValue(bookingValue: Int, daysBeforeCheckIn: Int, fee: Int) throws {
        #expect(try cancellationFee(bookingValue: bookingValue, daysBeforeCheckIn: daysBeforeCheckIn) == fee)
    }

    /// A negative number of days before check-in means the stay has already started.
    @TableTest("Rejects a cancellation once the stay has started", table: """
        Scenario                     | Booking Value (€) | Days Before Check-in | Rejected?
        Day of check-in              | 200               | 0                    |
        Day after check-in           | 200               | -1                   | stayAlreadyStarted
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
