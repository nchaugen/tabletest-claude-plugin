import TableTest
import Testing
@testable import WashingMachine

struct WashPlannerTests {
    /// Each fabric has its own highest temperature. The machine runs a program at that limit and
    /// refuses one degree above it, naming the limit. Prewash, extra rinse and delayed start are
    /// held off, so a program that runs shows only its fabric's own time.
    @TableTest("""
        Scenario                            | Fabric     | Temperature (°C) | Outcome?
        Cotton at the fabric maximum        | cotton     | 90               | runs(minutes: 170)
        Cotton just over the fabric maximum | cotton     | 91               | tooHot(limit: 90)
        Synthetics at the fabric maximum    | synthetics | 60               | runs(minutes: 110)
        Synthetics just over the maximum    | synthetics | 61               | tooHot(limit: 60)
        Wool at the fabric maximum          | wool       | 40               | runs(minutes: 50)
        Wool just over the fabric maximum   | wool       | 41               | tooHot(limit: 40)
        """)
    func refusesATemperatureAboveTheFabricLimit(fabric: Fabric, temperature: Int, outcome: WashOutcome) {
        #expect(WashPlanner.outcome(of: WashProgram(fabric: fabric, temperature: temperature)) == outcome)
    }

    /// Wash time by fabric and temperature, with no prewash, extra rinse or delayed start.
    /// Every full 10 °C above 40 adds 10 minutes; a part-step adds nothing. Assumption: the
    /// rules are silent below 40 °C, so a cooler wash is taken to take the 40 °C time.
    @TableTest("""
        Scenario                           | Fabric     | Temperature (°C) | Outcome?
        Cotton at the base temperature     | cotton     | 40               | runs(minutes: 120)
        Synthetics at the base temperature | synthetics | 40               | runs(minutes: 90)
        Wool at the base temperature       | wool       | 40               | runs(minutes: 50)
        Cotton cooler than the base        | cotton     | 30               | runs(minutes: 120)
        Cotton short of the first step     | cotton     | 49               | runs(minutes: 120)
        Cotton at the first step           | cotton     | 50               | runs(minutes: 130)
        Cotton at the second step          | cotton     | 60               | runs(minutes: 140)
        """)
    func timesAWashByFabricAndTemperature(fabric: Fabric, temperature: Int, outcome: WashOutcome) {
        #expect(WashPlanner.outcome(of: WashProgram(fabric: fabric, temperature: temperature)) == outcome)
    }

    /// Prewash and extra rinse each add to the wash time, and add up when both are chosen.
    /// Held fixed: cotton at 40 °C, which takes 120 minutes without either.
    @TableTest("""
        Scenario              | Prewash | Extra Rinse | Outcome?
        Neither option        | false   | false       | runs(minutes: 120)
        Prewash alone         | true    | false       | runs(minutes: 140)
        Extra rinse alone     | false   | true        | runs(minutes: 135)
        Both options together | true    | true        | runs(minutes: 155)
        """)
    func addsTimeForPrewashAndExtraRinse(prewash: Bool, extraRinse: Bool, outcome: WashOutcome) {
        let program = WashProgram(fabric: .cotton, prewash: prewash, extraRinse: extraRinse)
        #expect(WashPlanner.outcome(of: program) == outcome)
    }

    /// A delayed start schedules the wash without changing its time; a blank delay starts it now.
    /// A program the machine refuses is refused whatever the delay.
    @TableTest("""
        Scenario                         | Fabric     | Temperature (°C) | Prewash | Extra Rinse | Delay Start (Hours) | Outcome?
        Starting now                     | cotton     | 40               | false   | false       |                     | runs(minutes: 120)
        Plain wash with a delay          | cotton     | 40               | false   | false       | 3                   | scheduled(inHours: 3, minutes: 120)
        Fully loaded wash with a delay   | synthetics | 60               | true    | true        | 8                   | scheduled(inHours: 8, minutes: 145)
        Refused temperature with a delay | wool       | 50               | false   | false       | 2                   | tooHot(limit: 40)
        """)
    func schedulesADelayedWashWithoutChangingItsTime(
        fabric: Fabric, temperature: Int, prewash: Bool, extraRinse: Bool, delayStartHours: Int?, outcome: WashOutcome
    ) {
        let program = WashProgram(fabric: fabric, temperature: temperature, prewash: prewash,
                                  extraRinse: extraRinse, delayStartHours: delayStartHours)
        #expect(WashPlanner.outcome(of: program) == outcome)
    }
}
