import Foundation
import TableTest
import Testing
@testable import Bowling

struct LanePriceTests {

    @TableTest("Prices a booking by lane, hours and membership", table: """
        Scenario                    | Lane     | Hours  | Member | Price (€)?
        Everyday lane               | standard | 2      | false  | 60
        Premium lane                | deluxe   | 2      | false  | 90
        Children's lane             | kids     | 1      | false  | 20
        Last charged hour           | standard | 3      | false  | 90
        Hours beyond the third      | standard | {4, 5} | false  | 90
        Member on a premium lane    | deluxe   | 2      | true   | 72
        """)
    func pricesABooking(lane: Lane, hours: Int, member: Bool, price: Decimal) throws {
        let booking = Booking(lane: lane, hours: hours, isMember: member)

        #expect(try LanePrice.euros(for: booking) == price)
    }

    @TableTest("Rejects a booking without hours", table: """
        Scenario                 | Hours | Rejected?
        Shortest bookable stay   | 1     |
        Booking with no hours    | 0     | noHours
        """)
    func rejectsABookingWithoutHours(hours: Int, rejected: BookingError?) throws {
        let booking = Booking(lane: .standard, hours: hours)

        #expect(try errorThrown(as: BookingError.self) { _ = try LanePrice.euros(for: booking) } == rejected)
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
