import TableTest
import Testing
@testable import Campsite

extension Shelter: TableValueDecodable {}

struct PitchTests {

    /// Prices are in kroner for one night.
    @TableTest("Charges a night by shelter and season", table: """
        Scenario                | Shelter | Season | Price (NOK)?
        Tent out of season      | tent    | low    | 180
        Tent in the holidays    | tent    | high   | 260
        Caravan out of season   | caravan | low    | 320
        Caravan in the holidays | caravan | high   | 450
        """)
    func chargesANightByTheSeason(shelter: Shelter, season: Season, price: Int) {
        #expect(Pitch.pricePerNight(with: shelter, in: season) == price)
    }

    /// A booking needs at least one night. The longest stay depends on the season, and a booking of
    /// that many nights is still accepted. The lower limit is the same in both seasons, so it is shown
    /// in the high season only.
    @TableTest("Refuses a booking longer than the longest stay of the season", table: """
        Scenario                      | Season | Longest Stay (Nights, Policy) | Nights | Accepted?
        Before the first night        | high   | 14                            | 0      | false
        First night                   | high   | 14                            | 1      | true
        At the high season limit      | high   | 14                            | 14     | true
        Past the high season limit    | high   | 14                            | 15     | false
        At the low season limit       | low    | 28                            | 28     | true
        Past the low season limit     | low    | 28                            | 29     | false
        """)
    func refusesABookingThatIsTooLong(season: Season, longestStay: Int, nights: Int, accepted: Bool) {
        #expect(Pitch.longestStay(in: season) == longestStay)
        #expect(Pitch.accepts(nights: nights, in: season) == accepted)
    }
}
