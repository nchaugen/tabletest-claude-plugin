import Foundation
import TableTest
import Testing
@testable import Bowling

struct LanePriceTests {

    /// Prices are in euros. A booking without membership pays the full price.
    @TableTest("""
        Scenario                 | Lane     | Hours | Member | Price (EUR)?
        Standard hourly rate     | standard | 2     | false  | 60
        Deluxe hourly rate       | deluxe   | 2     | false  | 90
        Kids hourly rate         | kids     | 1     | false  | 20
        Last charged hour        | standard | 3     | false  | 90
        First free hour          | standard | 4     | false  | 90
        Member on a deluxe lane  | deluxe   | 2     | true   | 72
        """)
    func pricesABookingByLaneHoursAndMembership(lane: Lane, hours: Int, isMember: Bool, price: Decimal) throws {
        let booking = Booking(lane: lane, hours: hours, isMember: isMember)

        #expect(try LanePrice.euros(for: booking) == price)
    }

    // One rejected case, and a rejection is a separate concern from pricing: a plain test.
    @Test func bookingNeedsAtLeastOneHour() {
        let booking = Booking(lane: .standard, hours: 0)

        #expect(throws: BookingError.noHours) {
            try LanePrice.euros(for: booking)
        }
    }
}
