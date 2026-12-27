import TableTest
import Testing
@testable import Charging

struct ChargingFeeTests {

    /// The first five minutes are free. After that each started quarter of an hour costs the
    /// charger's rate, up to the charger's session maximum.
    @TableTest("Charges each started quarter after the free minutes", table: """
        Scenario                        | Charger   | Minutes | Fee (€)?
        Last free minute                | fast      | 5       | 0
        First chargeable minute         | fast      | 6       | 3
        End of the first quarter        | fast      | 15      | 3
        Start of the second quarter     | fast      | 16      | 6
        Long session                    | fast      | 240     | 25
        Started quarters on a slow rate | ac        | 40      | 3
        Started quarters on a fast rate | ultrafast | 40      | 15
        Overnight session               | ultrafast | 600     | 40
        """)
    func chargesEachStartedQuarter(charger: Charger, minutes: Int, euros: Int) {
        #expect(ChargingFee.euros(for: charger, minutes: minutes) == euros)
    }

    @TableTest("Charges the session maximum for an unread meter", table: """
        Scenario            | Charger   | Fee (€)?
        Lowest-rate charger | ac        | 10
        Mid-rate charger    | fast      | 25
        Top-rate charger    | ultrafast | 40
        """)
    func chargesTheSessionMaximumForAnUnreadMeter(charger: Charger, euros: Int) {
        #expect(ChargingFee.unreadMeterEuros(for: charger) == euros)
    }

    // Kept as @Test(arguments:): the chargers come from the app (`Charger.allCases`), so a charger
    // added there is covered here without a change to this test. A hand-written table would lose that.
    @Test("Every charger is free for five minutes", arguments: Charger.allCases)
    func isFreeForFiveMinutes(charger: Charger) {
        #expect(ChargingFee.euros(for: charger, minutes: 5) == 0)
    }
}
