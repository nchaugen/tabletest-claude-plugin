import Foundation
import TableTest
import Testing
@testable import Bowling

struct LanePriceTests {

    /// A guest books one lane at the desk. Hours after the third are free, and a member pays
    /// 80 % of the price.
    @TableTest("""
        Scenario              | Lane     | Hours  | Member | Price (EUR)?
        Standard hourly rate  | standard | 2      | false  | 60
        Deluxe hourly rate    | deluxe   | 2      | false  | 90
        Kids hourly rate      | kids     | 1      | false  | 20
        Last charged hour     | standard | 3      | false  | 90
        Hours after the third | standard | {4, 5} | false  | 90
        Member on a lane      | deluxe   | 2      | true   | 72
        """)
    func pricesABookingFromLaneHoursAndMembership(lane: Lane, hours: Int, member: Bool, price: Decimal) throws {
        let booking = Booking(lane: lane, hours: hours, isMember: member)

        #expect(try LanePrice.euros(for: booking) == price)
    }

    /// Whatever the lane and the membership, only the hours decide whether a booking is accepted.
    @TableTest("""
        Scenario               | Lane                     | Hours | Member        | Rejected?
        Shortest valid booking | {standard, deluxe, kids} | 1     | {true, false} |
        Booking without hours  | {standard, deluxe, kids} | 0     | {true, false} | noHours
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
