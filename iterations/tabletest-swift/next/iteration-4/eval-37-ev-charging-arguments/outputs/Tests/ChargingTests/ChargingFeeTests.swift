import TableTest
import Testing
@testable import Charging

struct ChargingFeeTests {

    @TableTest("Charges each started quarter after the free minutes", table: """
        Scenario                    | Charger   | Minutes | Fee (euros)?
        Last free minute            | fast      | 5       | 0
        First charged minute        | fast      | 6       | 3
        Last minute of the quarter  | fast      | 15      | 3
        First minute of the next    | fast      | 16      | 6
        Fast session beyond the cap | fast      | 240     | 25
        Slow charger                | ac        | 40      | 3
        Ultrafast, three quarters   | ultrafast | 40      | 15
        Ultrafast beyond the cap    | ultrafast | 600     | 40
        """)
    func chargesEachStartedQuarter(charger: Charger, minutes: Int, euros: Int) {
        #expect(ChargingFee.euros(for: charger, minutes: minutes) == euros)
    }

    @TableTest("An unread meter costs the session maximum", table: """
        Scenario  | Charger   | Fee (euros)?
        AC        | ac        | 10
        Fast      | fast      | 25
        Ultrafast | ultrafast | 40
        """)
    func chargesTheSessionMaximumForAnUnreadMeter(charger: Charger, euros: Int) {
        #expect(ChargingFee.unreadMeterEuros(for: charger) == euros)
    }

    // Kept as @Test(arguments:): the chargers come from Charger.allCases, so a charger added
    // to the app is covered without a change here. A hand-written table would lose that.
    @Test("Every charger is free for five minutes", arguments: Charger.allCases)
    func isFreeForFiveMinutes(charger: Charger) {
        #expect(ChargingFee.euros(for: charger, minutes: 5) == 0)
    }
}
