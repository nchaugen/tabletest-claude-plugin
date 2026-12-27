import TableTest
import Testing
@testable import TeaShop

/// The shop owner reads leaf names as they are said in the shop ("sencha", "pu-erh"), not as the
/// stock database keys them (`TEA_GREEN_SENCHA`). The cell is found through the app's own leaves,
/// so a leaf added to the app needs no change here.
extension Leaf: TableTextDecodable {
    public init?(tableText: String) {
        let word = tableText.lowercased().replacing("-", with: "")
        guard let leaf = Leaf.allCases.first(where: { "\($0)" == word }) else { return nil }
        self = leaf
    }
}

struct BrewingTests {

    /// Every leaf is brewed at its own water temperature and time. A strong pot brews 2 minutes
    /// longer, except sencha and gyokuro, which turn bitter and so brew as a normal pot.
    /// The water temperature never depends on the strength of the pot.
    @TableTest("""
        Scenario                                | Leaf              | Strong Pot    | Water Temperature (°C)? | Brewing Time (minutes)?
        Sencha turns bitter when strong         | sencha            | {false, true} | 75                      | 1
        Gyokuro turns bitter when strong        | gyokuro           | {false, true} | 60                      | 2
        Black tea, normal pot                   | darjeeling        | false         | 90                      | 3
        Black tea, strong pot                   | darjeeling        | true          | 90                      | 5
        Dark tea or herbal infusion, normal pot | {pu-erh, rooibos} | false         | 100                     | 5
        Dark tea or herbal infusion, strong pot | {pu-erh, rooibos} | true          | 100                     | 7
        """)
    func brewsALeafAtItsTemperatureAndTime(leaf: Leaf, strongPot: Bool, celsius: Int, minutes: Int) {
        #expect(Brewing.brew(for: leaf, strong: strongPot) == Brew(celsius: celsius, minutes: minutes))
    }

    /// A pot is a normal pot when the strength is not given. Darjeeling is used because a strong
    /// pot of it would brew longer, so the default can be told apart from a strong pot.
    @TableTest("""
        Scenario                  | Leaf       | Water Temperature (°C)? | Brewing Time (minutes)?
        Strength left unspecified | darjeeling | 90                      | 3
        """)
    func brewsANormalPotWhenStrengthIsNotGiven(leaf: Leaf, celsius: Int, minutes: Int) {
        #expect(Brewing.brew(for: leaf) == Brew(celsius: celsius, minutes: minutes))
    }
}
