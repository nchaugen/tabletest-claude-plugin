import TableTest
import Testing
@testable import WashingMachine

struct WashPlannerTests {
    /// Each fabric has its own temperature limit. The wash time shown for the accepted rows is
    /// the one for that fabric and temperature, with no prewash, no extra rinse and a start now.
    @TableTest("Refuses a temperature above the fabric's limit", table: """
        Scenario                | Fabric     | Temperature (°C) | Outcome?
        Cotton at its limit     | cotton     | 90               | runs(minutes: 170)
        Cotton just past it     | cotton     | 91               | tooHot(limit: 90)
        Synthetics at its limit | synthetics | 60               | runs(minutes: 110)
        Synthetics just past it | synthetics | 61               | tooHot(limit: 60)
        Wool at its limit       | wool       | 40               | runs(minutes: 50)
        Wool just past it       | wool       | 41               | tooHot(limit: 40)
        """)
    func refusesATemperatureAboveTheFabricsLimit(fabric: Fabric, temperature: Int, outcome: WashOutcome) {
        #expect(WashPlanner.outcome(of: WashProgram(fabric: fabric, temperature: temperature)) == outcome)
    }

    /// Held fixed: no prewash, no extra rinse, and the wash starts now.
    @TableTest("Adds 10 minutes for each full 10 °C above 40", table: """
        Scenario                          | Fabric     | Temperature (°C) | Outcome?
        Cotton at the base temperature    | cotton     | 40               | runs(minutes: 120)
        Synthetics at the base            | synthetics | 40               | runs(minutes: 90)
        Wool at the base                  | wool       | 40               | runs(minutes: 50)
        Cotton one degree short of a step | cotton     | 49               | runs(minutes: 120)
        Cotton at the first step          | cotton     | 50               | runs(minutes: 130)
        Cotton at the second step         | cotton     | 60               | runs(minutes: 140)
        Synthetics at its second step     | synthetics | 60               | runs(minutes: 110)
        """)
    func addsTimeForEachTenDegreesAboveForty(fabric: Fabric, temperature: Int, outcome: WashOutcome) {
        #expect(WashPlanner.outcome(of: WashProgram(fabric: fabric, temperature: temperature)) == outcome)
    }

    /// Held fixed: the wash starts now.
    @TableTest("Adds time for a prewash and for an extra rinse", table: """
        Scenario                   | Fabric | Temperature (°C) | Prewash | Extra Rinse | Outcome?
        Neither option             | wool   | 40               | false   | false       | runs(minutes: 50)
        Prewash only               | wool   | 40               | true    | false       | runs(minutes: 70)
        Extra rinse only           | wool   | 40               | false   | true        | runs(minutes: 65)
        Both options               | wool   | 40               | true    | true        | runs(minutes: 85)
        Both options on a hot wash | cotton | 60               | true    | true        | runs(minutes: 175)
        """)
    func addsTimeForAPrewashAndAnExtraRinse(
        fabric: Fabric, temperature: Int, prewash: Bool, extraRinse: Bool, outcome: WashOutcome
    ) {
        let program = WashProgram(fabric: fabric, temperature: temperature, prewash: prewash, extraRinse: extraRinse)
        #expect(WashPlanner.outcome(of: program) == outcome)
    }

    /// A blank delay starts the wash now. Assumption: a refused program is refused whether or not
    /// it has a delay. A delay of 0 hours is not covered, because the rules do not say what it means.
    @TableTest("Schedules a delayed start for the same wash time", table: """
        Scenario                   | Fabric | Temperature (°C) | Prewash | Delay Start (hours) | Outcome?
        Start now                  | cotton | 40               | true    |                     | runs(minutes: 140)
        Start later                | cotton | 40               | true    | 6                   | scheduled(inHours: 6, minutes: 140)
        Delay on a program refused | wool   | 60               | false   | 3                   | tooHot(limit: 40)
        """)
    func schedulesADelayedStartForTheSameWashTime(
        fabric: Fabric, temperature: Int, prewash: Bool, delayStartHours: Int?, outcome: WashOutcome
    ) {
        let program = WashProgram(fabric: fabric, temperature: temperature, prewash: prewash,
                                  delayStartHours: delayStartHours)
        #expect(WashPlanner.outcome(of: program) == outcome)
    }
}
