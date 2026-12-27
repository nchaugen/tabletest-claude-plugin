import TableTest
import Testing
@testable import Slope

struct DayPassTests {

    @TableTest("Charges the price of the age group", table: """
        Scenario     | Age      | Price (NOK)?
        Small child  | 6        | 0
        Child        | {7, 15}  | 250
        Youth        | {16, 19} | 380
        Adult        | {20, 66} | 520
        // @known-issue: SKI-212, a skier of 67 pays the adult price
        First senior | 67       | 380
        Senior       | 68       | 380
        """)
    func chargesThePriceOfTheAgeGroup(age: Int, price: Int) {
        #expect(DayPass.price(for: Skier(age: age)) == price)
    }
}
