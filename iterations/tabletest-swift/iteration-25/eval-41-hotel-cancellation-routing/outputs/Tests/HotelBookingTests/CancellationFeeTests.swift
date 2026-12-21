import TableTest
import Testing
@testable import HotelBooking

struct CancellationFeeTests {
    /// The fee is a share of the booking value that depends on how many whole days
    /// remain before check-in: 0% from 30 days, 50% for 7 to 29, 80% for 1 to 6 and
    /// 100% on the day of check-in. A negative number of days means the stay has
    /// started, which is rejected (see the next test).
    ///
    /// Assumptions: amounts are whole euros, and the booking values are chosen so that
    /// every share is a whole number of euros. Rounding of other values is unspecified.
    /// Days are whole days, so each tier is pinned by its first and last day. A value
    /// set spans each bounded tier and carries both of its edges.
    @TableTest("""
        Scenario                              | Days Before Check-in | Booking Value (EUR) | Fee (EUR)?
        Month or more of notice               | 30                   | 400                 | 0
        Between a week and a month of notice  | {7, 29}              | 300                 | 150
        Under a week of notice                | {1, 6}               | 250                 | 200
        Day of check-in                       | 0                    | 180                 | 180
        """)
    func chargesTheCancellationFeeByNotice(daysBeforeCheckIn: Int, bookingValue: Int, fee: Int) throws {
        #expect(try cancellationFee(bookingValue: bookingValue, daysBeforeCheckIn: daysBeforeCheckIn) == fee)
    }

    /// The rejection is a separate rule from the fee ladder: one day after check-in is
    /// the first day the stay has started, and further past it rejects for no new reason.
    @Test("Rejects a cancellation once the stay has started")
    func rejectsCancellationOnceTheStayHasStarted() {
        #expect(throws: CancellationError.stayAlreadyStarted) {
            try cancellationFee(bookingValue: 200, daysBeforeCheckIn: -1)
        }
    }
}
