import TableTest
import Testing
@testable import Campsite

struct PitchTests {

    @TableTest("Charges a night by the shelter and the season", table: """
        Scenario                | Camping With | Season | Price (NOK)?
        Tent out of season      | tent         | low    | 180
        Tent in the holidays    | tent         | high   | 260
        Caravan out of season   | caravan      | low    | 320
        Caravan in the holidays | caravan      | high   | 450
        """)
    func chargesANightByTheShelterAndTheSeason(shelter: Shelter, season: Season, price: Int) {
        #expect(Pitch.pricePerNight(with: shelter, in: season) == price)
    }

    @TableTest("Refuses a booking that is longer than the longest stay of the season", table: """
        Scenario                        | Season | Longest Stay (nights) | Nights | Accepted?
        Longest stay in the high season | high   | 14                    | 14     | true
        A night longer                  | high   | 14                    | 15     | false
        Longest stay in the low season  | low    | 28                    | 28     | true
        A night longer                  | low    | 28                    | 29     | false
        """)
    func refusesABookingThatIsTooLong(season: Season, longestStay: Int, nights: Int, accepted: Bool) {
        #expect(Pitch.longestStay(in: season) == longestStay)
        #expect(Pitch.accepts(nights: nights, in: season) == accepted)
    }
}
