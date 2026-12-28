import TableTest
import Testing
@testable import Charging

struct ChargingFeeTests {

    /// The first five minutes are free. After that each started quarter of an hour costs the
    /// charger's rate, up to the charger's session maximum (AC 10, fast 25, ultrafast 40 euros).
    @TableTest("""
        Scenario                 | Charger   | Minutes | Fee (euros)?
        Last free minute         | fast      | 5       | 0
        First chargeable minute  | fast      | 6       | 3
        End of the first quarter | fast      | 15      | 3
        Start of second quarter  | fast      | 16      | 6
        Long fast session        | fast      | 240     | 25
        Lowest quarter rate      | ac        | 40      | 3
        Highest quarter rate     | ultrafast | 40      | 15
        Long ultrafast session   | ultrafast | 600     | 40
        """)
    func chargesEachStartedQuarterAfterTheFreeMinutes(charger: Charger, minutes: Int, euros: Int) {
        #expect(ChargingFee.euros(for: charger, minutes: minutes) == euros)
    }

    @TableTest("""
        Scenario     | Charger   | Fee (euros)?
        Slowest tier | ac        | 10
        Middle tier  | fast      | 25
        Top tier     | ultrafast | 40
        """)
    func chargesTheSessionMaximumForAnUnreadMeter(charger: Charger, euros: Int) {
        #expect(ChargingFee.unreadMeterEuros(for: charger) == euros)
    }

    // Kept as @Test(arguments:): the chargers come from the app, so a charger added later
    // is checked here without a change to the test.
    @Test("Every charger is free for five minutes", arguments: Charger.allCases)
    func isFreeForFiveMinutes(charger: Charger) {
        #expect(ChargingFee.euros(for: charger, minutes: 5) == 0)
    }
}
