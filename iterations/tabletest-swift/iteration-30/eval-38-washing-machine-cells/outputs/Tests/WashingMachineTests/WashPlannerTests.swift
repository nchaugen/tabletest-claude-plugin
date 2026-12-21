import TableTest
import Testing
@testable import WashingMachine

struct WashPlannerTests {
    /// Each fabric has its own highest temperature, so each one owes a pair straddling it.
    /// A refused program reports the limit that was exceeded; an accepted one runs at once, with
    /// no prewash and no extra rinse.
    @TableTest("""
        Scenario                                | Fabric     | Temperature (°C) | Outcome?
        Cotton at its highest accepted          | cotton     | 90               | runs(minutes: 170)
        Cotton one degree above the highest     | cotton     | 91               | tooHot(limit: 90)
        Synthetics at their highest accepted    | synthetics | 60               | runs(minutes: 110)
        Synthetics one degree above the highest | synthetics | 61               | tooHot(limit: 60)
        Wool at its highest accepted            | wool       | 40               | runs(minutes: 50)
        Wool one degree above the highest       | wool       | 41               | tooHot(limit: 40)
        """)
    func refusesATemperatureAboveTheFabricLimit(fabric: Fabric, temperature: Int, outcome: WashOutcome) {
        #expect(WashPlanner.outcome(of: WashProgram(fabric: fabric, temperature: temperature)) == outcome)
    }

    /// Washes start at once, with no prewash and no extra rinse. Temperatures are whole steps of
    /// 10 °C; how the machine treats a part of a step is not specified here.
    @TableTest("""
        Scenario                           | Fabric     | Temperature (°C) | Outcome?
        Cotton at the base temperature     | cotton     | 40               | runs(minutes: 120)
        Synthetics at the base temperature | synthetics | 40               | runs(minutes: 90)
        Wool at the base temperature       | wool       | 40               | runs(minutes: 50)
        Cotton one step above the base     | cotton     | 50               | runs(minutes: 130)
        Cotton two steps above the base    | cotton     | 60               | runs(minutes: 140)
        Synthetics two steps above         | synthetics | 60               | runs(minutes: 110)
        """)
    func timesAWashFromFabricAndTemperature(fabric: Fabric, temperature: Int, outcome: WashOutcome) {
        #expect(WashPlanner.outcome(of: WashProgram(fabric: fabric, temperature: temperature)) == outcome)
    }

    /// Cotton at 40 °C, starting at once.
    @TableTest("""
        Scenario                 | Fabric | Temperature (°C) | Prewash | Extra Rinse | Outcome?
        Neither option chosen    | cotton | 40               | false   | false       | runs(minutes: 120)
        Prewash only             | cotton | 40               | true    | false       | runs(minutes: 140)
        Extra rinse only         | cotton | 40               | false   | true        | runs(minutes: 135)
        Prewash with extra rinse | cotton | 40               | true    | true        | runs(minutes: 155)
        """)
    func addsTimeForPrewashAndExtraRinse(
        fabric: Fabric, temperature: Int, prewash: Bool, extraRinse: Bool, outcome: WashOutcome
    ) {
        let program = WashProgram(fabric: fabric, temperature: temperature, prewash: prewash, extraRinse: extraRinse)
        #expect(WashPlanner.outcome(of: program) == outcome)
    }

    /// A blank delay starts the wash now. No prewash and no extra rinse.
    @TableTest("""
        Scenario                   | Fabric | Temperature (°C) | Delay Start (hours) | Outcome?
        No delay chosen            | cotton | 40               |                     | runs(minutes: 120)
        Delay on a long wash       | cotton | 40               | 1                   | scheduled(inHours: 1, minutes: 120)
        Delay on a short wash      | wool   | 40               | 6                   | scheduled(inHours: 6, minutes: 50)
        Delay on a refused program | cotton | 95               | 2                   | tooHot(limit: 90)
        """)
    func schedulesADelayedStart(fabric: Fabric, temperature: Int, delayStartHours: Int?, outcome: WashOutcome) {
        let program = WashProgram(fabric: fabric, temperature: temperature, delayStartHours: delayStartHours)
        #expect(WashPlanner.outcome(of: program) == outcome)
    }
}
