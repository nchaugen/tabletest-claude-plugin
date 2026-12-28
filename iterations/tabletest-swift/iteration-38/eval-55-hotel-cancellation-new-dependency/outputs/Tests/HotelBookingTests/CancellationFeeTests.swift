import TableTest
import Testing
@testable import HotelBooking

struct CancellationFeeTests {
    /// Booking values are whole euros, chosen so that every fee is an exact number of euros;
    /// rounding of fractional fees is not specified here.
    /// The days column counts whole days from the cancellation to check-in.
    /// The fee tier is not observable on its own, so the tier and the amount are verified together.
    /// Each day range is given by its first and last day, so every tier boundary is straddled:
    /// 29|30, 6|7 and 0|1. The free tier has no upper end, so 365 stands in for "far ahead".
    @TableTest("""
        Scenario                         | Days Before Check-in | Booking Value (€) | Fee (€)?
        A month or more ahead            | {30, 365}            | 450               | 0
        Between a week and a month ahead | {7, 29}              | 300               | 150
        In the final week                | {1, 6}               | 250               | 200
        On the day of check-in           | 0                    | 180               | 180
        """)
    func chargesCancellationFeeByDaysBeforeCheckIn(daysBeforeCheckIn: Int, bookingValue: Int, fee: Int) throws {
        #expect(try cancellationFee(bookingValue: bookingValue, daysBeforeCheckIn: daysBeforeCheckIn) == fee)
    }

    /// A stay that has started has a negative number of days before check-in.
    /// The booking value does not affect whether cancellation is allowed, so it varies.
    @TableTest("""
        Scenario               | Days Before Check-in | Booking Value (€) | Rejected?
        On the day of check-in | 0                    | {0, 450}          |
        The day after check-in | -1                   | {0, 450}          | stayAlreadyStarted
        """)
    func rejectsCancellationOnceTheStayHasStarted(
        daysBeforeCheckIn: Int, bookingValue: Int, rejected: CancellationError?
    ) throws {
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
