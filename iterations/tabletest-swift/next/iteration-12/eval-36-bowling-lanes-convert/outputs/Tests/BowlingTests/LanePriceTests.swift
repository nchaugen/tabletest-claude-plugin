import Foundation
import TableTest
import Testing
@testable import Bowling

struct LanePriceTests {

    /// Held fixed by the rule: the hours after the third are free, and a member pays 80 % of the
    /// price. Prices are in euros.
    @TableTest("Prices a booking by lane, paid hours and membership", table: """
        Scenario                  | Lane     | Hours  | Member | Price?
        Standard, within paid     | standard | 2      | false  | 60
        Deluxe, within paid       | deluxe   | 2      | false  | 90
        Kids, single hour         | kids     | 1      | false  | 20
        Last paid hour            | standard | 3      | false  | 90
        Past the paid hours       | standard | {4, 5} | false  | 90
        Deluxe booked by a member | deluxe   | 2      | true   | 72
        """)
    func pricesABooking(lane: Lane, hours: Int, member: Bool, price: Decimal) throws {
        let booking = Booking(lane: lane, hours: hours, isMember: member)

        #expect(try LanePrice.euros(for: booking) == price)
    }

    @TableTest("Rejects a booking without hours", table: """
        Scenario           | Lane                     | Hours   | Member        | Rejected?
        One hour is enough | {standard, deluxe, kids} | 1       | {true, false} |
        No hours at all    | {standard, deluxe, kids} | {0, -1} | {true, false} | noHours
        """)
    func rejectsABookingWithoutHours(lane: Lane, hours: Int, member: Bool, rejected: BookingError?) throws {
        let booking = Booking(lane: lane, hours: hours, isMember: member)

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
