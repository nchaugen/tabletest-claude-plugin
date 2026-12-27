import TableTest
import Testing
@testable import TeaShop

// The raw values of Leaf are stock database keys, so cells read the case names (sencha, puerh, …).
extension Leaf: TableValueDecodable {}

struct BrewingTests {
    /// Each row is one pot of tea. Sencha and gyokuro turn bitter, so a strong pot of either is
    /// brewed as a normal pot. A value set in the "Strong Pot" column means the row holds for
    /// both values. Pu-erh and rooibos brew alike, so one row stands for either leaf.
    @TableTest("Sets the water temperature and brewing time for a pot of tea", table: """
        Scenario                              | Leaf             | Strong Pot    | Water Temperature (°C)? | Brewing Time (minutes)?
        Bitter-prone sencha, either strength  | sencha           | {false, true} | 75                      | 1
        Bitter-prone gyokuro, either strength | gyokuro          | {false, true} | 60                      | 2
        Black tea, standard pot               | darjeeling       | false         | 90                      | 3
        Black tea, extended pot               | darjeeling       | true          | 90                      | 5
        Long-steeping leaf, standard pot      | {puerh, rooibos} | false         | 100                     | 5
        Long-steeping leaf, extended pot      | {puerh, rooibos} | true          | 100                     | 7
        """)
    func setsTheBrewForAPotOfTea(leaf: Leaf, strongPot: Bool, celsius: Int, minutes: Int) {
        let brew = Brewing.brew(for: leaf, strong: strongPot)
        #expect(brew.celsius == celsius)
        #expect(brew.minutes == minutes)
    }
}
