import TableTest
import Testing
@testable import Campsite

struct PitchTests {

    @TableTest("Charges a night by shelter and season", table: """
        Scenario                | Shelter | Season | Price (NOK)?
        Tent out of season      | tent    | low    | 180
        Tent in the holidays    | tent    | high   | 260
        Caravan out of season   | caravan | low    | 320
        Caravan in the holidays | caravan | high   | 450
        """)
    func chargesANightByShelterAndSeason(shelter: Shelter, season: Season, price: Int) {
        #expect(Pitch.pricePerNight(with: shelter, in: season) == price)
    }

    /// The longest stay is the same for a tent and a caravan, so the booking is tested without a shelter.
    @TableTest("Refuses a booking longer than the longest stay of the season", table: """
        Scenario                               | Season | Nights | Longest Stay (Policy) | Accepted?
        At the limit in the holidays           | high   | 14     | 14                    | true
        A night past the limit in the holidays | high   | 15     | 14                    | false
        At the limit out of season             | low    | 28     | 28                    | true
        A night past the limit out of season   | low    | 29     | 28                    | false
        """)
    func refusesABookingLongerThanTheLongestStay(season: Season, nights: Int, longestStay: Int, accepted: Bool) {
        #expect(Pitch.longestStay(in: season) == longestStay)
        #expect(Pitch.accepts(nights: nights, in: season) == accepted)
    }
}
