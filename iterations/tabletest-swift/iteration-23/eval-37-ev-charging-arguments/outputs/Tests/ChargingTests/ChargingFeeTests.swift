import TableTest
import Testing
@testable import Charging

struct ChargingFeeTests {

    @TableTest("Charges each started quarter after the free minutes", table: """
        Scenario                          | Charger   | Minutes | Fee (EUR)?
        Last free minute                  | fast      | 5       | 0
        First minute past the free period | fast      | 6       | 3
        Last minute of the first quarter  | fast      | 15      | 3
        First minute of the next quarter  | fast      | 16      | 6
        Long session on a fast charger    | fast      | 240     | 25
        Lowest-rate charger               | ac        | 40      | 3
        Highest-rate charger              | ultrafast | 40      | 15
        Long session on an ultrafast one  | ultrafast | 600     | 40
        """)
    func chargesEachStartedQuarter(charger: Charger, minutes: Int, euros: Int) {
        #expect(ChargingFee.euros(for: charger, minutes: minutes) == euros)
    }

    @TableTest("An unread meter costs the session maximum", table: """
        Scenario              | Charger   | Fee (EUR)?
        Lowest-power charger  | ac        | 10
        Mid-range charger     | fast      | 25
        Highest-power charger | ultrafast | 40
        """)
    func chargesTheSessionMaximumForAnUnreadMeter(charger: Charger, euros: Int) {
        #expect(ChargingFee.unreadMeterEuros(for: charger) == euros)
    }

    // Kept as @Test(arguments:): the chargers come from the app's `Charger.allCases`, so a
    // charger added later is covered here without touching the test. A hand-listed table would lose that.
    @Test("Every charger is free for five minutes", arguments: Charger.allCases)
    func isFreeForFiveMinutes(charger: Charger) {
        #expect(ChargingFee.euros(for: charger, minutes: 5) == 0)
    }
}
