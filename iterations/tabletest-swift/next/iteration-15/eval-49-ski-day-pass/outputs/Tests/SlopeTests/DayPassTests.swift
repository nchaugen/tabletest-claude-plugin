import TableTest
import Testing
@testable import Slope

struct DayPassTests {
    /// One age ladder with five tiers. A value set on a tier row holds the tier's first and last
    /// age, so the boundaries between neighbouring tiers are straddled by the rows around them.
    /// Prices are in kroner.
    ///
    /// Known fault, SKI-212: a skier of 67 is priced as an adult. The row for age 67 states the
    /// price the rules give and carries `@known-issue`; remove the marker when the fix is in.
    @TableTest("""
        Scenario                  | Age       | Day Pass Price?
        Below school age          | {0, 6}    | 0
        School-age child          | {7, 15}   | 250
        Youth                     | {16, 19}  | 380
        Adult                     | {20, 66}  | 520
        // @known-issue: SKI-212, a skier of 67 pays the adult price of 520
        First senior age          | 67        | 380
        Senior past the first age | {68, 100} | 380
        """)
    func pricesADayPassByAgeOfSkier(age: Int, dayPassPrice: Int) {
        #expect(DayPass.price(for: Skier(age: age)) == dayPassPrice)
    }
}
