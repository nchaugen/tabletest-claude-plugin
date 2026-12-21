I wrote four `@TableTest` tables for `WashPlanner.outcome(of:)` in `Tests/WashingMachineTests/WashPlannerTests.swift`. All 20 cases pass with `swift test`.

I made one change outside the test file. I added `CaseIterable` to `Fabric` and `Codable` to `WashOutcome` in `Sources/WashingMachine/WashPlanner.swift`. The tables need these so cells can read `cotton` and `runs(minutes: 120)` directly. The conformances are synthesized, so no behavior changed. If you want the source untouched, I'd have to add conversion code in the test target instead.

| Test | Cases | What it checks |
|---|---|---|
| `refusesATemperatureAboveTheFabricLimit` | 6 | Each fabric's limit (cotton 90, synthetics 60, wool 40), with a row at the limit and a row 1 °C above it. |
| `timesAWashFromFabricAndTemperature` | 6 | Base time per fabric at 40 °C. Cotton also has one and two 10 °C steps above 40, so a per-step rule can be told from a flat surcharge. Synthetics has one step too. |
| `addsTimeForPrewashAndExtraRinse` | 4 | Neither option, prewash only, extra rinse only, and both together (cotton at 40 °C). |
| `schedulesADelayedStart` | 4 | A blank delay runs now, a delay schedules with unchanged minutes (cotton and wool), and a too-hot program with a delay is still refused. |

**Assumptions**
- Temperatures are whole 10 °C steps. The doc comment doesn't say what happens at 45 °C. The code currently rounds down, so I didn't write a row that locks that in.
- Below 40 °C is not tested, because the doc comment doesn't say whether a cold wash is shorter.
- A delay of 0 hours is not tested, since "nil starts it now" doesn't cover it.
- The temperature limits are private in the code, so there's no limit column to check against a constant. Each limit shows up in the `tooHot(limit:)` cell instead.
- The refusal rows include the minutes for accepted rows (for example `runs(minutes: 170)` for cotton at 90 °C), so that table also checks the arithmetic at those points.

I ran the table formatter, and it reformatted the test file's column alignment.