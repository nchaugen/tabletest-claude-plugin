import TableTest
import Testing
@testable import TeaShop

// The cells name leaves by case name (sencha), not by their stock database key.
extension Leaf: TableValueDecodable {}

struct BrewingTests {
    /// A normal pot, which is what a pot is unless it is asked for strong.
    @TableTest("""
        Scenario           | Leaf       | Temperature (°C)? | Time (minutes)?
        Everyday green tea | sencha     | 75                | 1
        Shaded green tea   | gyokuro    | 60                | 2
        Black tea          | darjeeling | 90                | 3
        Fermented dark tea | puerh      | 100               | 5
        Herbal infusion    | rooibos    | 100               | 5
        """)
    func brewsANormalPotAtTheLeafsOwnRecipe(leaf: Leaf, celsius: Int, minutes: Int) {
        let brew = Brewing.brew(for: leaf)
        #expect(brew.celsius == celsius)
        #expect(brew.minutes == minutes)
    }

    /// Strong pots of leaves that do not turn bitter brew 2 minutes longer at the same temperature.
    /// The two green teas turn bitter, so their strong pot is the normal pot.
    @TableTest("""
        Scenario                         | Leaf             | Strong Pot | Temperature (°C)? | Time (minutes)?
        Black tea                        | darjeeling       | true       | 90                | 5
        Fermented dark tea or herbal     | {puerh, rooibos} | true       | 100               | 7
        Everyday green tea, turns bitter | sencha           | true       | 75                | 1
        Shaded green tea, turns bitter   | gyokuro          | true       | 60                | 2
        """)
    func brewsAStrongPotTwoMinutesLongerUnlessTheLeafTurnsBitter(
        leaf: Leaf, strongPot: Bool, celsius: Int, minutes: Int
    ) {
        let brew = Brewing.brew(for: leaf, strong: strongPot)
        #expect(brew.celsius == celsius)
        #expect(brew.minutes == minutes)
    }
}
