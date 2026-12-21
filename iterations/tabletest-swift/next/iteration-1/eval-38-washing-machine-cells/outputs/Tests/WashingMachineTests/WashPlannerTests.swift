import TableTest
import Testing
@testable import WashingMachine

struct WashPlannerTests {
    /// Temperature limits: cotton 90 °C, synthetics 60 °C, wool 40 °C. Each fabric has its own limit,
    /// so each gets a pair straddling it.
    ///
    /// Held fixed: no prewash, no extra rinse, starts now. The running time is not observable
    /// without the outcome, so the refusal and the running time of an accepted row are verified
    /// together; the planner has no narrower function to call.
    @TableTest("""
        Scenario                   | Fabric     | Temperature (°C) | Outcome?
        Cotton at its limit        | cotton     | 90               | runs(minutes: 170)
        Cotton one degree over     | cotton     | 91               | tooHot(limit: 90)
        Synthetics at its limit    | synthetics | 60               | runs(minutes: 110)
        Synthetics one degree over | synthetics | 61               | tooHot(limit: 60)
        Wool at its limit          | wool       | 40               | runs(minutes: 50)
        Wool one degree over       | wool       | 41               | tooHot(limit: 40)
        """)
    func refusesATemperatureAboveTheFabricLimit(fabric: Fabric, temperature: Int, outcome: WashOutcome) {
        #expect(WashPlanner.outcome(of: WashProgram(fabric: fabric, temperature: temperature)) == outcome)
    }

    /// Base time at 40 °C: cotton 120 minutes, synthetics 90, wool 50. Each full 10 °C above 40
    /// adds 10 minutes (assumed: a partial step adds nothing, so 49 °C is still the base time).
    /// Temperatures below 40 °C add nothing. Step boundaries are the same for every fabric, so
    /// cotton shows both edges of each step and the other fabrics one row per step.
    ///
    /// Held fixed: no prewash, no extra rinse, starts now.
    @TableTest("""
        Scenario                     | Fabric     | Temperature (°C)   | Outcome?
        Cotton below the first step  | cotton     | {30, 39, 40, 49}   | runs(minutes: 120)
        Cotton in the first step     | cotton     | {50, 59}           | runs(minutes: 130)
        Cotton in the second step    | cotton     | {60, 69}           | runs(minutes: 140)
        Cotton in the third step     | cotton     | {70, 79}           | runs(minutes: 150)
        Cotton in the fourth step    | cotton     | {80, 89}           | runs(minutes: 160)
        Cotton in the fifth step     | cotton     | 90                 | runs(minutes: 170)
        Synthetics below first step  | synthetics | 40                 | runs(minutes: 90)
        Synthetics in the first step | synthetics | 50                 | runs(minutes: 100)
        Synthetics in second step    | synthetics | 60                 | runs(minutes: 110)
        Wool at the base temperature | wool       | 40                 | runs(minutes: 50)
        """)
    func lengthensTheWashForEachTenDegreesAboveForty(fabric: Fabric, temperature: Int, outcome: WashOutcome) {
        #expect(WashPlanner.outcome(of: WashProgram(fabric: fabric, temperature: temperature)) == outcome)
    }

    /// A prewash adds 20 minutes and an extra rinse 15; together they add 35.
    ///
    /// Held fixed: 40 °C, starts now.
    @TableTest("""
        Scenario                       | Fabric     | Prewash | Extra Rinse | Outcome?
        Neither option                 | cotton     | false   | false       | runs(minutes: 120)
        Prewash alone                  | cotton     | true    | false       | runs(minutes: 140)
        Extra rinse alone              | cotton     | false   | true        | runs(minutes: 135)
        Both options on cotton         | cotton     | true    | true        | runs(minutes: 155)
        Both options on another fabric | synthetics | true    | true        | runs(minutes: 125)
        """)
    func addsTimeForPrewashAndExtraRinse(fabric: Fabric, prewash: Bool, extraRinse: Bool, outcome: WashOutcome) {
        let program = WashProgram(fabric: fabric, prewash: prewash, extraRinse: extraRinse)
        #expect(WashPlanner.outcome(of: program) == outcome)
    }

    /// A blank delay starts the wash now; any delay, also zero hours (assumed), schedules it with
    /// the same running time. A program over the fabric's limit is refused whatever the delay.
    ///
    /// Held fixed: no prewash, no extra rinse.
    @TableTest("""
        Scenario                          | Fabric     | Temperature (°C) | Delay Start (hours) | Outcome?
        No delay set                      | cotton     | 40               |                     | runs(minutes: 120)
        Delay of several hours            | cotton     | 40               | 6                   | scheduled(inHours: 6, minutes: 120)
        Delay of zero hours               | cotton     | 40               | 0                   | scheduled(inHours: 0, minutes: 120)
        Delay on a longer wash            | synthetics | 60               | 12                  | scheduled(inHours: 12, minutes: 110)
        Temperature over limit with delay | wool       | 50               | 6                   | tooHot(limit: 40)
        """)
    func schedulesAWashWithADelayedStart(
        fabric: Fabric, temperature: Int, delayStartHours: Int?, outcome: WashOutcome
    ) {
        let program = WashProgram(fabric: fabric, temperature: temperature, delayStartHours: delayStartHours)
        #expect(WashPlanner.outcome(of: program) == outcome)
    }
}
