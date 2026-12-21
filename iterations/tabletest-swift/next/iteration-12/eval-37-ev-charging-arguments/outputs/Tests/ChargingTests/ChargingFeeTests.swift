import TableTest
import Testing
@testable import Charging

struct ChargingFeeTests {

    /// The first five minutes are free. After that each started quarter of an hour is charged at
    /// the charger's rate, up to the charger's session maximum.
    @TableTest("Charges each started quarter after the free minutes", table: """
        Scenario                      | Charger   | Minutes | Fee (euros)?
        Last free minute              | fast      | 5       | 0
        First started quarter         | fast      | 6       | 3
        End of the first quarter      | fast      | 15      | 3
        Second quarter begins         | fast      | 16      | 6
        Long stay on a fast charger   | fast      | 240     | 25
        Cheapest rate                 | ac        | 40      | 3
        Highest rate                  | ultrafast | 40      | 15
        Long stay on an ultrafast one | ultrafast | 600     | 40
        """)
    func chargesEachStartedQuarter(charger: Charger, minutes: Int, euros: Int) {
        #expect(ChargingFee.euros(for: charger, minutes: minutes) == euros)
    }

    @TableTest("An unread meter costs the session maximum", table: """
        Scenario          | Charger   | Fee (euros)?
        Slowest charger   | ac        | 10
        Mid-range charger | fast      | 25
        Fastest charger   | ultrafast | 40
        """)
    func chargesTheSessionMaximumForAnUnreadMeter(charger: Charger, euros: Int) {
        #expect(ChargingFee.unreadMeterEuros(for: charger) == euros)
    }

    // Kept as @Test(arguments:): the chargers come from `Charger.allCases`, so a charger added
    // to the app is checked here without any change to the test. A table would list them by hand.
    @Test("Every charger is free for five minutes", arguments: Charger.allCases)
    func isFreeForFiveMinutes(charger: Charger) {
        #expect(ChargingFee.euros(for: charger, minutes: 5) == 0)
    }
}
