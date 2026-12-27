import TableTest
import Testing
@testable import Campsite

struct PitchTests {

    @TableTest("Charges a night by the season", table: """
        Scenario        | Season | Price (NOK)?
        Out of season   | low    | 180
        In the holidays | high   | 260
        """)
    func chargesANightByTheSeason(season: Season, price: Int) {
        #expect(Pitch.pricePerNight(with: .tent, in: season) == price)
    }

    @TableTest("Refuses a booking that is too long", table: """
        Scenario       | Nights | Accepted?
        Longest stay   | 14     | true
        A night longer | 15     | false
        """)
    func refusesABookingThatIsTooLong(nights: Int, accepted: Bool) {
        #expect(Pitch.accepts(nights: nights, in: .high) == accepted)
    }
}
