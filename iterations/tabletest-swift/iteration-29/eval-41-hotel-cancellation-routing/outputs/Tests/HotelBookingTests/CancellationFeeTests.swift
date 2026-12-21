import TableTest
import Testing
@testable import HotelBooking

struct CancellationFeeTests {
    /// Booking value is in whole euros and every value here divides evenly, so rounding is not
    /// specified (open question: how a fee such as 50% of 99 should round).
    /// The percentage and the fee are not separately observable, so the tier and the
    /// arithmetic are verified together; a function returning the percentage would allow two tables.
    /// Edge days of each tier appear as value sets, so every boundary is straddled:
    /// 30|29, 7|6 and 1|0.
    @TableTest("""
        Scenario          | Days Before Check-in | Booking Value (EUR) | Fee (EUR)?
        Early window      | 30                   | 200                 | 0
        Mid window        | {7, 29}              | 200                 | 100
        Final-week window | {1, 6}               | 200                 | 160
        Check-in day      | 0                    | 200                 | 200
        """)
    func chargesACancellationFeeByDaysBeforeCheckIn(daysBeforeCheckIn: Int, bookingValue: Int, fee: Int) throws {
        #expect(try cancellationFee(bookingValue: bookingValue, daysBeforeCheckIn: daysBeforeCheckIn) == fee)
    }

    /// A negative number of days means the stay has already started. Which booking value the guest
    /// paid does not matter, so it varies.
    @TableTest("""
        Scenario                  | Days Before Check-in | Booking Value (EUR) | Rejected?
        Cancelled on check-in day | 0                    | {50, 200}           |
        Cancelled after check-in  | -1                   | {50, 200}           | stayAlreadyStarted
        """)
    func rejectsCancellationOnceTheStayHasStarted(daysBeforeCheckIn: Int, bookingValue: Int, rejected: CancellationError?) throws {
        #expect(try errorThrown(as: CancellationError.self) {
            _ = try cancellationFee(bookingValue: bookingValue, daysBeforeCheckIn: daysBeforeCheckIn)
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
