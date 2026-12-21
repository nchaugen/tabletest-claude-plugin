import TableTest
import Testing
@testable import Charging

struct ChargingFeeTests {

    @TableTest("Charges each started quarter after the free minutes", table: """
        Scenario                     | Charger   | Minutes | Fee (euros)?
        Last free minute             | fast      | 5       | 0
        First minute after free time | fast      | 6       | 3
        Quarter hour full            | fast      | 15      | 3
        Second quarter begins        | fast      | 16      | 6
        Long session on fast charger | fast      | 240     | 25
        Slowest charger              | ac        | 40      | 3
        Fastest charger              | ultrafast | 40      | 15
        Long session on fastest      | ultrafast | 600     | 40
        """)
    func chargesEachStartedQuarter(charger: Charger, minutes: Int, euros: Int) {
        #expect(ChargingFee.euros(for: charger, minutes: minutes) == euros)
    }

    @TableTest("An unread meter costs the session maximum", table: """
        Scenario  | Charger   | Session Maximum (euros)?
        Low tier  | ac        | 10
        Mid tier  | fast      | 25
        High tier | ultrafast | 40
        """)
    func chargesTheSessionMaximumForAnUnreadMeter(charger: Charger, euros: Int) {
        #expect(ChargingFee.unreadMeterEuros(for: charger) == euros)
    }

    // Kept as @Test(arguments:): the chargers come from Charger.allCases, so a charger added
    // to the app is checked here without touching the test.
    @Test("Every charger is free for five minutes", arguments: Charger.allCases)
    func isFreeForFiveMinutes(charger: Charger) {
        #expect(ChargingFee.euros(for: charger, minutes: 5) == 0)
    }
}
