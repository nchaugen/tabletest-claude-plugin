I wrote four `@TableTest` tables for `WashPlanner.outcome(of:)` in `Tests/WashingMachineTests/WashPlannerTests.swift`. All 21 cases pass with `swift test`.

I made one edit outside the test file, in `Sources/WashingMachine/WashPlanner.swift`. I added `CaseIterable` to `Fabric` and `Codable` to `WashOutcome`. Both are synthesised, so they add no behaviour. The cells need them to read `cotton` and `runs(minutes: 170)` directly. Without them I'd have needed hand-written conversion code in the tests. You said the machine code was done, so please check you're happy with that edit.

| Test | Rule | Cases |
|---|---|---|
| `refusesATemperatureAboveTheFabricLimit` | Each fabric is run at its limit and one degree above it: cotton 90, synthetics 60, wool 40. | 6 |
| `timesAWashByFabricAndTemperature` | Base time per fabric at 40 °C. Cotton at 30, 49, 50 and 60 shows that only full 10 °C steps add 10 minutes. | 7 |
| `addsTimeForPrewashAndExtraRinse` | All four combinations of prewash and extra rinse, with cotton at 40 °C held fixed (stated in the doc comment). | 4 |
| `schedulesADelayedWashWithoutChangingItsTime` | A blank delay starts now. A delay schedules the wash with the same time, with and without options. A too-hot program is still refused when a delay is set. | 4 |

Assumptions:
- **Below 40 °C:** the rules don't say what a cooler wash takes. The code gives it the 40 °C time, and the "Cotton cooler than the base" row (30 °C) pins that. Delete the row if you don't want it fixed.
- **Part-steps:** I read "each 10 °C above 40 adds 10 minutes" as full steps only, so 49 °C adds nothing and 50 °C adds 10. This matches the code.
- **Delay of 0:** I didn't test it, because the rules don't cover it.

The two cotton "above the limit" scenario names are close to the `tooHot` outcome. The tables are formatted with `tabletest-format`.