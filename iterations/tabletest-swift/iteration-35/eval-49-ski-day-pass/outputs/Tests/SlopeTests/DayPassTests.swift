import TableTest
import Testing
@testable import Slope

struct DayPassTests {
    /// Prices are in kroner. Each row gives the first and last age of an age group, so every
    /// boundary between two groups is straddled by neighbouring rows.
    @TableTest("Sets the day pass price from the age of the skier", table: """
        Scenario              | Age        | Price (kr)?
        Child under 7         | {0, 6}     | 0
        Child from 7 to 15    | {7, 15}    | 250
        Youth from 16 to 19   | {16, 19}   | 380
        Adult from 20         | {20, 66}   | 520
        // @known-issue: SKI-212, a skier of 67 pays the adult price instead of the senior price
        Senior from 67        | 67         | 380
        Senior above 67       | {68, 100}  | 380
        """)
    func setsTheDayPassPrice(age: Int, price: Int) {
        #expect(DayPass.price(for: Skier(age: age)) == price)
    }
}
