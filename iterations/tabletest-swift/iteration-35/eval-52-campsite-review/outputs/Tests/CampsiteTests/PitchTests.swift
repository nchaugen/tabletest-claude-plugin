import TableTest
import Testing
@testable import Campsite

struct PitchTests {

    @TableTest("Charges a night by the shelter and the season", table: """
        Scenario                | Shelter | Season | Price (NOK)?
        Tent out of season      | tent    | low    | 180
        Tent in the holidays    | tent    | high   | 260
        Caravan out of season   | caravan | low    | 320
        Caravan in the holidays | caravan | high   | 450
        """)
    func chargesANightByTheShelterAndTheSeason(shelter: Shelter, season: Season, price: Int) {
        #expect(Pitch.pricePerNight(with: shelter, in: season) == price)
    }

    /// A booking is for at least one night; the lower end is not covered here.
    @TableTest("Refuses a booking that is too long", table: """
        Scenario                      | Season | Nights | Longest Stay (Policy) | Accepted?
        Longest stay in the holidays  | high   | 14     | 14                    | true
        A night over in the holidays  | high   | 15     | 14                    | false
        Longest stay out of season    | low    | 28     | 28                    | true
        A night over out of season    | low    | 29     | 28                    | false
        """)
    func refusesABookingThatIsTooLong(season: Season, nights: Int, longestStay: Int, accepted: Bool) {
        #expect(Pitch.longestStay(in: season) == longestStay)
        #expect(Pitch.accepts(nights: nights, in: season) == accepted)
    }
}
