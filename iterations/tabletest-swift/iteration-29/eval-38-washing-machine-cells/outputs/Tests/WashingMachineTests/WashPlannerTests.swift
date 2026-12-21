import TableTest
import Testing
@testable import WashingMachine

struct WashPlannerTests {
    /// Fixture: a program starts now unless a delay is given, with no prewash and no extra rinse
    /// unless the row says so. The limit is the fabric's own, so each fabric has its own pair of
    /// rows around it. Temperatures are whole degrees; the rows use whole tens above 40 °C because
    /// the rules do not say what a step of less than 10 °C adds.
    @TableTest("Refuses a temperature above the fabric limit", table: """
        Scenario                 | Fabric     | Temperature (°C) | Refused Above (°C)?
        At the cotton limit      | cotton     | 90               |
        Past the cotton limit    | cotton     | 91               | 90
        At the synthetics limit  | synthetics | 60               |
        Past the synthetics limit| synthetics | 61               | 60
        At the wool limit        | wool       | 40               |
        Past the wool limit      | wool       | 41               | 40
        """)
    func refusesATemperatureAboveTheFabricLimit(fabric: Fabric, temperature: Int, refusedAbove: Int?) {
        let outcome = WashPlanner.outcome(of: WashProgram(fabric: fabric, temperature: temperature))
        #expect(outcome.refusedAbove == refusedAbove)
    }

    /// Fixture: starts now. Fabric sets the time at 40 °C, each 10 °C above 40 adds to it, and
    /// the prewash and the extra rinse add their own time.
    @TableTest("Adds up the wash time from fabric, temperature and extras", table: """
        Scenario                    | Fabric     | Temperature (°C) | Prewash | Extra Rinse | Outcome?
        Cotton at the base          | cotton     | 40               | false   | false       | runs(minutes: 120)
        Synthetics at the base      | synthetics | 40               | false   | false       | runs(minutes: 90)
        Wool at the base            | wool       | 40               | false   | false       | runs(minutes: 50)
        First 10 °C step            | cotton     | 50               | false   | false       | runs(minutes: 130)
        Second 10 °C step           | cotton     | 60               | false   | false       | runs(minutes: 140)
        Step on another fabric      | synthetics | 60               | false   | false       | runs(minutes: 110)
        Prewash alone               | cotton     | 40               | true    | false       | runs(minutes: 140)
        Extra rinse alone           | cotton     | 40               | false   | true        | runs(minutes: 135)
        Prewash with extra rinse    | cotton     | 40               | true    | true        | runs(minutes: 155)
        All contributions together  | synthetics | 60               | true    | true        | runs(minutes: 145)
        """)
    func addsUpTheWashTime(fabric: Fabric, temperature: Int, prewash: Bool, extraRinse: Bool, outcome: WashOutcome) {
        let program = WashProgram(fabric: fabric, temperature: temperature, prewash: prewash, extraRinse: extraRinse)
        #expect(WashPlanner.outcome(of: program) == outcome)
    }

    /// Fixture: a cotton wash with no prewash and no extra rinse. A blank delay starts the wash now.
    @TableTest("Schedules a delayed start with the same wash time", table: """
        Scenario                    | Fabric | Temperature (°C) | Delay Start (hours) | Outcome?
        Start now                   | cotton | 60               |                     | runs(minutes: 140)
        Start later                 | cotton | 60               | 6                   | scheduled(inHours: 6, minutes: 140)
        Delay on a refused program  | wool   | 60               | 6                   | tooHot(limit: 40)
        """)
    func schedulesADelayedStartWithTheSameWashTime(fabric: Fabric, temperature: Int, delayStartHours: Int?, outcome: WashOutcome) {
        let program = WashProgram(fabric: fabric, temperature: temperature, delayStartHours: delayStartHours)
        #expect(WashPlanner.outcome(of: program) == outcome)
    }
}

extension WashOutcome {
    /// The fabric limit that the machine named when it refused the program; nil when it accepted it.
    fileprivate var refusedAbove: Int? {
        switch self {
        case .tooHot(let limit): limit
        case .runs, .scheduled: nil
        }
    }
}
