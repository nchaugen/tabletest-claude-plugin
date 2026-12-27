import TableTest
import Testing
@testable import TeaShop

extension Leaf: TableValueDecodable {}

struct BrewingTests {

    @TableTest("Brews each leaf at its temperature and time", table: """
        Scenario                 | Leaf             | Strong        | Water (°C)? | Minutes?
        Sencha, also as strong   | sencha           | {false, true} | 75          | 1
        Gyokuro, also as strong  | gyokuro          | {false, true} | 60          | 2
        Darjeeling               | darjeeling       | false         | 90          | 3
        Strong darjeeling        | darjeeling       | true          | 90          | 5
        Leaves for boiling water | {puerh, rooibos} | false         | 100         | 5
        Strong, in boiling water | {puerh, rooibos} | true          | 100         | 7
        """)
    func brewsEachLeafAtItsTemperatureAndTime(leaf: Leaf, strong: Bool, celsius: Int, minutes: Int) {
        #expect(Brewing.brew(for: leaf, strong: strong) == Brew(celsius: celsius, minutes: minutes))
    }
}
