import TableTest
import Testing
@testable import TeaShop

/// The report shows the shop's tea names. The stock database keys (`TEA_GREEN_SENCHA`) are the
/// leaf's raw values, so a cell finds its leaf through the app's own list of leaves, by name.
extension Leaf: TableTextDecodable {
    public init?(tableText: String) {
        let name = tableText.lowercased().filter { $0.isLetter }
        guard let leaf = Leaf.allCases.first(where: { String(describing: $0).lowercased() == name }) else {
            return nil
        }
        self = leaf
    }
}

struct BrewingTests {
    /// A pot is brewed for one leaf at a time. Sencha and gyokuro turn bitter when brewed longer,
    /// so their rows show that a strong pot and a normal pot give the same brew.
    @TableTest("Brews a pot at the leaf's own temperature and time, longer when strong", table: """
        Scenario                           | Leaf              | Strong Pot    | Water Temperature (°C)? | Brewing Time (minutes)?
        Delicate green tea                 | Sencha            | {false, true} | 75                      | 1
        Shaded green tea                   | Gyokuro           | {false, true} | 60                      | 2
        Black tea in an ordinary pot       | Darjeeling        | false         | 90                      | 3
        Black tea in a strong pot          | Darjeeling        | true          | 90                      | 5
        Dark and herbal teas, ordinary pot | {Pu-erh, Rooibos} | false         | 100                     | 5
        Dark and herbal teas, strong pot   | {Pu-erh, Rooibos} | true          | 100                     | 7
        """)
    func brewsAPotForALeaf(leaf: Leaf, strong: Bool, celsius: Int, minutes: Int) {
        #expect(Brewing.brew(for: leaf, strong: strong) == Brew(celsius: celsius, minutes: minutes))
    }
}
