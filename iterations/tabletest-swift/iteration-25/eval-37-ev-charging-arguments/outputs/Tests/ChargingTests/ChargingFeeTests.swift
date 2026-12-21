import TableTest
import Testing
@testable import Charging

struct ChargingFeeTests {

    @TableTest("""
        Scenario                         | Charger   | Minutes | Fee (EUR)?
        Last free minute                 | fast      | 5       | 0
        First charged minute             | fast      | 6       | 3
        End of the first quarter         | fast      | 15      | 3
        Start of the second quarter      | fast      | 16      | 6
        Quarters add up past the cap     | fast      | 240     | 25
        Lowest-rate charger, mid-length  | ac        | 40      | 3
        Highest-rate charger, mid-length | ultrafast | 40      | 15
        Highest-rate charger, very long  | ultrafast | 600     | 40
        """)
    func chargesEachStartedQuarterAfterTheFreeMinutes(charger: Charger, minutes: Int, euros: Int) {
        #expect(ChargingFee.euros(for: charger, minutes: minutes) == euros)
    }

    @TableTest("""
        Scenario             | Charger   | Fee (EUR)?
        Lowest-rate charger  | ac        | 10
        Mid-rate charger     | fast      | 25
        Highest-rate charger | ultrafast | 40
        """)
    func chargesTheSessionMaximumForAnUnreadMeter(charger: Charger, euros: Int) {
        #expect(ChargingFee.unreadMeterEuros(for: charger) == euros)
    }

    // Kept as @Test(arguments:): the cases come from Charger.allCases, so a new charger
    // is covered without touching this test. A hand-written table would lose that.
    @Test("Every charger is free for five minutes", arguments: Charger.allCases)
    func isFreeForFiveMinutes(charger: Charger) {
        #expect(ChargingFee.euros(for: charger, minutes: 5) == 0)
    }
}
