import TableTest
import Testing
@testable import HotelBooking

/// Booking values are whole euros, chosen so that every fee is a whole number of euros.
/// Rounding of fees on other booking values is not specified here.
struct CancellationFeeTests {
    /// The fee grows as check-in comes closer: free from 30 days out, then 50%, 80%
    /// and the full booking value on the day of check-in.
    @TableTest("""
        Scenario                         | Booking Value (EUR) | Days Before Check-in | Fee (EUR)?
        Well ahead of check-in           | 200                 | {30, 90}             | 0
        Month ahead, early in 50% tier   | 200                 | 29                   | 100
        Week ahead, late in 50% tier     | 200                 | 7                    | 100
        Within a week, early in 80% tier | 200                 | 6                    | 160
        Day before, late in 80% tier     | 200                 | 1                    | 160
        Day of check-in                  | 200                 | 0                    | 200
        """)
    func chargesMoreTheCloserCheckInIs(bookingValue: Int, daysBeforeCheckIn: Int, fee: Int) throws {
        #expect(try cancellationFee(bookingValue: bookingValue, daysBeforeCheckIn: daysBeforeCheckIn) == fee)
    }

    /// A negative number of days means the stay has already started.
    @TableTest("""
        Scenario                 | Booking Value (EUR) | Days Before Check-in | Rejected?
        Day of check-in          | {100, 500}          | 0                    |
        Day after check-in       | {100, 500}          | -1                   | stayAlreadyStarted
        """)
    func rejectsCancellingOnceTheStayHasStarted(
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
