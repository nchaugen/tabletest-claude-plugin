import TableTest
import Testing
@testable import WashingMachine

struct WashPlannerTests {
    /// Each fabric has its own temperature limit, so each limit is straddled: the highest accepted
    /// temperature beside one degree more. The refusal reports the limit, and an accepted wash
    /// reports its time (the time itself is the subject of the table below). A delayed start does
    /// not make a refused wash acceptable. Held fixed: no prewash, no extra rinse.
    @TableTest("Refuses a temperature above the fabric's limit", table: """
        Scenario                         | Fabric     | Temperature (°C) | Delay Start (hours) | Outcome?
        Cotton at the limit              | cotton     | 90               |                     | runs(minutes: 170)
        Cotton one degree over the limit | cotton     | 91               |                     | tooHot(limit: 90)
        Synthetics at the limit          | synthetics | 60               |                     | runs(minutes: 110)
        Synthetics one degree over       | synthetics | 61               |                     | tooHot(limit: 60)
        Wool at the limit                | wool       | 40               |                     | runs(minutes: 50)
        Wool one degree over the limit   | wool       | 41               |                     | tooHot(limit: 40)
        Delayed start over the limit     | cotton     | 91               | 2                   | tooHot(limit: 90)
        """)
    func refusesATemperatureAboveTheLimit(fabric: Fabric, temperature: Int, delayStartHours: Int?, outcome: WashOutcome) {
        let program = WashProgram(fabric: fabric, temperature: temperature, delayStartHours: delayStartHours)
        #expect(WashPlanner.outcome(of: program) == outcome)
    }

    /// The wash time is one sum: the fabric's time at 40 °C, 10 minutes for each full 10 °C above
    /// 40, 20 minutes for a prewash and 15 for an extra rinse. Held fixed: the wash starts now.
    @TableTest("Adds up the wash time from fabric, temperature and options", table: """
        Scenario                       | Fabric     | Temperature (°C) | Prewash | Extra Rinse | Outcome?
        Cotton at 40 °C                | cotton     | 40               | false   | false       | runs(minutes: 120)
        Synthetics at 40 °C            | synthetics | 40               | false   | false       | runs(minutes: 90)
        Wool at 40 °C                  | wool       | 40               | false   | false       | runs(minutes: 50)
        Below 40 °C                    | cotton     | 30               | false   | false       | runs(minutes: 120)
        Nine degrees above 40 °C       | cotton     | 49               | false   | false       | runs(minutes: 120)
        Ten degrees above 40 °C        | cotton     | 50               | false   | false       | runs(minutes: 130)
        Twenty degrees above 40 °C     | cotton     | 60               | false   | false       | runs(minutes: 140)
        Prewash only                   | cotton     | 40               | true    | false       | runs(minutes: 140)
        Extra rinse only               | cotton     | 40               | false   | true        | runs(minutes: 135)
        Prewash, extra rinse and 60 °C | synthetics | 60               | true    | true        | runs(minutes: 145)
        """)
    func addsUpTheWashTime(fabric: Fabric, temperature: Int, prewash: Bool, extraRinse: Bool, outcome: WashOutcome) {
        let program = WashProgram(fabric: fabric, temperature: temperature, prewash: prewash, extraRinse: extraRinse)
        #expect(WashPlanner.outcome(of: program) == outcome)
    }

    /// A delayed start keeps the wash time of the same program started now. Held fixed: 40 °C.
    @TableTest("Schedules a delayed wash for the time it would take now", table: """
        Scenario                     | Fabric | Prewash | Extra Rinse | Delay Start (hours) | Outcome?
        No delay set                 | cotton | false   | false       |                     | runs(minutes: 120)
        Delay of three hours         | cotton | false   | false       | 3                   | scheduled(inHours: 3, minutes: 120)
        Delay with prewash and rinse | wool   | true    | true        | 6                   | scheduled(inHours: 6, minutes: 85)
        """)
    func schedulesADelayedWash(fabric: Fabric, prewash: Bool, extraRinse: Bool, delayStartHours: Int?, outcome: WashOutcome) {
        let program = WashProgram(fabric: fabric, prewash: prewash, extraRinse: extraRinse, delayStartHours: delayStartHours)
        #expect(WashPlanner.outcome(of: program) == outcome)
    }
}
