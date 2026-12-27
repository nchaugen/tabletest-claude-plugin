import TableTest
import Testing
@testable import Slope

struct DayPassTests {

    /// Prices in kroner for one day pass, by the age of the skier on the day.
    /// Ages are whole years. Each tier is stated by its own first and last ages, so every
    /// boundary between tiers is straddled. The first age of the senior tier (67) is not
    /// here: it is in `pricesASkierOf67AsASenior` until SKI-212 is fixed.
    @TableTest("Prices a day pass by the age of the skier", table: """
        Scenario                 | Age         | Price (kr)?
        Below school age         | {0, 6}      | 0
        School-age child         | {7, 15}     | 250
        Youth                    | {16, 19}    | 380
        Adult                    | {20, 66}    | 520
        Retirement age and above | {68, 100}   | 380
        """)
    func pricesADayPassByAge(age: Int, price: Int) {
        #expect(DayPass.price(for: Skier(age: age)) == price)
    }

    /// Known fault, SKI-212: a skier of 67 pays the adult price (520) instead of the senior
    /// price. The rule says a senior from 67 pays 380, and that is what this row expects.
    ///
    /// `withKnownIssue` keeps the run green while the fault exists. Once SKI-212 is fixed the
    /// expectation holds, no issue is recorded, and Swift Testing fails this test with
    /// "Known issue was not recorded". Then delete `withKnownIssue` and move the row
    /// (`67`) into the table above, as the first age of the senior tier.
    @TableTest("Prices a skier of 67 as a senior", table: """
        Scenario                       | Age | Price (kr)?
        First age of the senior tier   | 67  | 380
        """)
    func pricesASkierOf67AsASenior(age: Int, price: Int) {
        withKnownIssue("SKI-212: a skier of 67 pays the adult price") {
            #expect(DayPass.price(for: Skier(age: age)) == price)
        }
    }
}
