import TableTest
import Testing
@testable import Campsite

struct PitchTests {

    @TableTest("Charges a night by shelter and season", table: """
        Scenario                       | Shelter | Season | Price (NOK)?
        Tent pitched out of season     | tent    | low    | 180
        Tent pitched in the holidays   | tent    | high   | 260
        Caravan parked out of season   | caravan | low    | 320
        Caravan parked in the holidays | caravan | high   | 450
        """)
    func chargesANightByShelterAndSeason(shelter: Shelter, season: Season, price: Int) {
        #expect(Pitch.pricePerNight(with: shelter, in: season) == price)
    }

    /// The limit differs by season, so each season has its own pair of rows around it.
    @TableTest("Refuses a booking longer than the longest stay of the season", table: """
        Scenario                     | Season | Nights | Longest Stay (Nights, Policy) | Accepted?
        Longest stay in the holidays | high   | 14     | 14                            | true
        A night over in the holidays | high   | 15     | 14                            | false
        Longest stay out of season   | low    | 28     | 28                            | true
        A night over out of season   | low    | 29     | 28                            | false
        """)
    func refusesABookingLongerThanTheLongestStay(season: Season, nights: Int, longestStay: Int, accepted: Bool) {
        #expect(Pitch.longestStay(in: season) == longestStay)
        #expect(Pitch.accepts(nights: nights, in: season) == accepted)
    }
}
