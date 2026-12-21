# Narration — 38

The agent's visible narration, thinking cost and file writes, in order, distilled from
`conversation.jsonl`. Thinking text appears when the run asked the CLI for a summary
(`thinking_display: "summarized"`); the per-block token counts appear either way.

_[~1,839 thinking tokens (223 deltas)]_

> (thinking) I'm weighing whether Fabric needs CaseIterable, and WashOutcome needs Codable so the `runs(minutes: 120)` case works. The user says the washing machine code is done and should pass the tests, but the skill treats adding these conformances in app source as the first step, so I'm considering adding them as a minimal change with no behavior impact.
> 
> I'm settling on adding CaseIterable to Fabric and Codable to WashOutcome in the app code, since the skill puts conformances first and they don't change behavior. For the temperature-limit rows, I'm planning to use the outcome column, with at-limit cases showing runs(minutes:) with their computed totals.
> 
> I'm working out how to set up the temperature-limit rows: the rejected cases only show the limit in their expectation, while the at-limit cases get their computed run totals. Next I'm sketching the duration table by fabric and temperature, stepping up in 10-degree bands to check how the extra minutes accumulate.
> 
> I'm checking each cotton row against the 40 °C base: 49 °C stays at 120 minutes, while 50 °C adds the first 10 minutes to reach 130, and 60 °C and 90 °C follow the same steps.
> 
> I'm listing the duration rows now: cotton at the 40 °C base, synthetics and wool at their bases, then cotton at 30, 49, 50, and 60 °C to show where the extra minutes begin.
> 
> I'm weighing whether the options table should hold fabric fixed at cotton 40 °C or add a fabric column, and I'm leaning toward a doc comment for the held constants. For the prewash and extra rinse combinations, I'm planning the four cases as none, prewash, rinse, and both, with outcomes of 120, 140, 135, and 155 minutes.
> 
> I'm weighing a delay-start row next: whether a blank delay should read as a plain run, and whether zero hours should come back as a scheduled outcome, since the code seems to return scheduled with a zero value.
> 
> I'm sketching the delay-start rows now: no delay stays a plain run, a delayed start schedules with the same wash minutes, and a delayed synthetics wash with prewash and rinse should still total 145 minutes.
> 
> I'm working through the rejection rule next: a too-hot request should come back as tooHot even when a delayed start is set, so I'm planning a row where wool at 50 °C with a two-hour delay gives tooHot(limit: 40).
> 
> I'm settling the test table layout now: the at-limit rows will carry their run totals, the rejected rows will show the limit in their expectation, and I'll use Bool columns for prewash and extra rinse with an optional delay column. I still need to add CaseIterable and Codable in the app code, then build and run the tests.
> 
> I'm picking names for the limit-test scenarios, going with "Cotton at the fabric maximum" and "Cotton just over the fabric maximum" so they avoid repeating the outcome words. I'll also add doc comments on each test title and name the test functions as actions.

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

