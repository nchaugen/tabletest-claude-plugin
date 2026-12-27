import TableTest
import Testing
@testable import HotelBooking

struct CancellationFeeTests {
    /// Days Before Check-In is a whole-day count, so each tier's edges are the first and last
    /// whole day of that tier; the bands are 30 or more, 7 to 29, 1 to 6, and 0.
    ///
    /// Assumption: the specification gives no rounding rule, so booking values are chosen
    /// for which 50% and 80% are whole euros. Rounding is left open until it is specified.
    @TableTest("Charges a share of the booking value that grows as check-in nears", table: """
        Scenario                | Booking Value (€) | Days Before Check-In | Fee (€)?
        Far ahead of check-in   | 200               | 30                   | 0
        A week or more ahead    | 200               | {29, 7}              | 100
        Inside the final week   | 200               | {6, 1}               | 160
        Arrival day             | 200               | 0                    | 200
        """)
    func chargesAShareOfTheBookingValue(bookingValue: Int, daysBeforeCheckIn: Int, fee: Int) throws {
        #expect(try cancellationFee(bookingValue: bookingValue, daysBeforeCheckIn: daysBeforeCheckIn) == fee)
    }

    /// A negative Days Before Check-In means the stay has already started.
    /// The booking value does not decide whether cancellation is allowed, so it varies.
    @TableTest("Rejects cancellation once the stay has started", table: """
        Scenario                | Booking Value (€) | Days Before Check-In | Rejected?
        Arrival day             | {100, 200}        | 0                    |
        Day after check-in      | {100, 200}        | -1                   | stayAlreadyStarted
        """)
    func rejectsCancellationOnceTheStayHasStarted(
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
