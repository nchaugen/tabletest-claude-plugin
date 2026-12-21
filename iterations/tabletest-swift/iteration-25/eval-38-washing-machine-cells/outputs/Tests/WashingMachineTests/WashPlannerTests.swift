import TableTest
import Testing
@testable import WashingMachine

/// The machine's observable result is one `WashOutcome`, so a refusal and the wash time share the
/// outcome column. The duration is not observable apart from the outcome, so the boundary rows of
/// the temperature limit also show the wash time at the limit.
///
/// Assumption: the temperature adds time in whole 10 °C steps, so only multiples of 10 are used
/// above 40 °C. A delay of 0 hours is not covered, as the rules do not say if it counts as delayed.
struct WashPlannerTests {
    /// Each fabric's limit is straddled: the highest accepted temperature beside one degree more.
    @TableTest("""
        Scenario                | Fabric     | Temperature | Outcome?
        Cotton at its limit     | cotton     | 90          | runs(minutes: 170)
        Cotton one degree over  | cotton     | 91          | tooHot(limit: 90)
        Synthetics at its limit | synthetics | 60          | runs(minutes: 110)
        Synthetics one over     | synthetics | 61          | tooHot(limit: 60)
        Wool at its limit       | wool       | 40          | runs(minutes: 50)
        Wool one degree over    | wool       | 41          | tooHot(limit: 40)
        """)
    func refusesATemperatureAboveTheFabricLimit(fabric: Fabric, temperature: Int, outcome: WashOutcome) {
        #expect(WashPlanner.outcome(of: WashProgram(fabric: fabric, temperature: temperature)) == outcome)
    }

    /// Wash time of an immediate start. Fabric sets the base time at 40 °C; each extra adds its own time.
    @TableTest("""
        Scenario                  | Fabric     | Temperature | Prewash | Extra Rinse | Outcome?
        Cotton base time          | cotton     | 40          | false   | false       | runs(minutes: 120)
        Synthetics base time      | synthetics | 40          | false   | false       | runs(minutes: 90)
        Wool base time            | wool       | 40          | false   | false       | runs(minutes: 50)
        Below the standard heat   | cotton     | 30          | false   | false       | runs(minutes: 120)
        First step above 40       | cotton     | 50          | false   | false       | runs(minutes: 130)
        Second step above 40      | cotton     | 60          | false   | false       | runs(minutes: 140)
        Third step above 40       | cotton     | 70          | false   | false       | runs(minutes: 150)
        Prewash only              | synthetics | 40          | true    | false       | runs(minutes: 110)
        Extra rinse only          | synthetics | 40          | false   | true        | runs(minutes: 105)
        Prewash with extra rinse  | wool       | 40          | true    | true        | runs(minutes: 85)
        Hot wash with every extra | cotton     | 90          | true    | true        | runs(minutes: 205)
        """)
    func addsTimeForHeatPrewashAndExtraRinse(
        fabric: Fabric, temperature: Int, prewash: Bool, extraRinse: Bool, outcome: WashOutcome
    ) {
        let program = WashProgram(fabric: fabric, temperature: temperature, prewash: prewash, extraRinse: extraRinse)
        #expect(WashPlanner.outcome(of: program) == outcome)
    }

    /// A blank delay starts the wash now.
    @TableTest("""
        Scenario                        | Fabric | Temperature | Prewash | Delay Start Hours | Outcome?
        Start now                       | cotton | 40          | false   |                   | runs(minutes: 120)
        Start later                     | cotton | 40          | false   | 6                 | scheduled(inHours: 6, minutes: 120)
        Start later with a prewash      | cotton | 60          | true    | 8                 | scheduled(inHours: 8, minutes: 160)
        Start later, fabric too fragile | wool   | 60          | false   | 4                 | tooHot(limit: 40)
        """)
    func schedulesAWashWhenTheStartIsDelayed(
        fabric: Fabric, temperature: Int, prewash: Bool, delayStartHours: Int?, outcome: WashOutcome
    ) {
        let program = WashProgram(
            fabric: fabric, temperature: temperature, prewash: prewash, delayStartHours: delayStartHours)
        #expect(WashPlanner.outcome(of: program) == outcome)
    }
}
