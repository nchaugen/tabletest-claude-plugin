import TableTest
import Testing
@testable import Slope

struct DayPassTests {
    /// The price of a day pass in kroner, by the age of the skier on the day.
    ///
    /// Each age band has one row. A value set lists the band's first and last age, so every
    /// boundary is straddled by the neighbouring rows. The one boundary not shown here is
    /// the senior band's first age, 67, which is known to be wrong and has its own table below.
    @TableTest("Prices a day pass by the age of the skier", table: """
        Scenario                    | Age (years) | Price (kr)?
        Toddler to pre-school       | {0, 6}      | 0
        Child band                  | {7, 15}     | 250
        Youth band                  | {16, 19}    | 380
        Adult band                  | {20, 66}    | 520
        Senior band, past its start | {68, 100}   | 380
        """)
    func pricesADayPassByAge(age: Int, price: Int) {
        #expect(DayPass.price(for: Skier(age: age)) == price)
    }

    /// The senior price starts at 67. Known fault: a 67-year-old pays the adult price of 520
    /// instead of 380 (SKI-212). The expectation below is the correct price, wrapped in
    /// `withKnownIssue`, so the run stays green while the fault exists. When SKI-212 is fixed
    /// the call no longer records an issue, and Swift Testing fails this test with
    /// "Known issue was not recorded". Then remove the `withKnownIssue` wrapper, and fold
    /// the row into the table above by adding 67 to the senior band's value set.
    @TableTest("Prices a day pass at the senior price from age 67", table: """
        Scenario                     | Age (years) | Price (kr)?
        First age of the senior band | 67          | 380
        """)
    func pricesASeniorDayPassFromAge67(age: Int, price: Int) {
        withKnownIssue("SKI-212: a skier of 67 pays the adult price") {
            #expect(DayPass.price(for: Skier(age: age)) == price)
        }
    }
}
