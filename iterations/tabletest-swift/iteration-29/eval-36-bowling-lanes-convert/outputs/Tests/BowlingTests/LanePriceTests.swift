import Foundation
import TableTest
import Testing
@testable import Bowling

struct LanePriceTests {

    /// Hours after the third are not charged, and a member pays 80 % of the price.
    @TableTest("Prices a lane booking by lane, hours and membership", table: """
        Scenario                    | Lane     | Hours | Member | Price (EUR)?
        First hour on a standard    | standard | 1     | false  | 30
        Second hour on a standard   | standard | 2     | false  | 60
        Third hour on a standard    | standard | 3     | false  | 90
        Fourth hour on a standard   | standard | 4     | false  | 90
        Deluxe lane                 | deluxe   | 2     | false  | 90
        Kids lane                   | kids     | 1     | false  | 20
        Member on a deluxe lane     | deluxe   | 2     | true   | 72
        """)
    func pricesALaneBooking(lane: Lane, hours: Int, isMember: Bool, price: Decimal) throws {
        #expect(try LanePrice.euros(for: Booking(lane: lane, hours: hours, isMember: isMember)) == price)
    }

    @TableTest("Rejects a booking without hours", table: """
        Scenario                | Hours | Rejected?
        Shortest booking        | 1     |
        Booking with no hours   | 0     | noHours
        """)
    func rejectsABookingWithoutHours(hours: Int, rejected: BookingError?) throws {
        #expect(try errorThrown(as: BookingError.self) {
            _ = try LanePrice.euros(for: Booking(lane: .standard, hours: hours))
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
