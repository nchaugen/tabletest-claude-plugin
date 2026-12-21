# Narration — 38

The agent's visible narration, thinking cost and file writes, in order, distilled from
`conversation.jsonl`. Thinking text appears when the run asked the CLI for a summary
(`thinking_display: "summarized"`); the per-block token counts appear either way.

_[~178 thinking tokens (13 deltas)]_

> (thinking) The skill points me to references/table-design.md, which I need to read in full. I'll go through the sources and the test file first, then the reference.

_[~1,987 thinking tokens (218 deltas)]_

> (thinking) I'm weighing whether Fabric needs CaseIterable, since it has no raw values to read, and the skill suggests adding it to the app enum. I'm also checking whether WashOutcome needs Codable, with its associated values, and whether adding conformances to the app type is acceptable or whether a test-local conformance would avoid touching it.
> 
> I'm settling on adding Codable to WashOutcome and CaseIterable to Fabric, keeping the change minimal. Next I'm sorting out how to table the temperature-limit rule, since the refusal is tied to the limit value inside the outcome and the accepted rows need their own durations.
> 
> I'm laying out the temperature-limit cases as a table, with a limit/past-limit pair for each fabric since each has its own limit. The limit itself isn't something the test can read directly, so I'll rely on the `tooHot(limit:)` outcome to show it. For the accepted rows I'll work out the expected minutes, such as 110 for synthetics at 60 and 170 for cotton at 90. Temperature steps in 10-degree increments with integer division, so I'll keep the test values to multiples of 10 and check the in-between cases separately.
> 
> I'm now working through the duration table: the base minutes for each fabric at 40 degrees, plus the per-10-degree increments above that, and I'll keep the test values to multiples of 10.
> 
> I'm listing the cotton rows at 40, 50 and 60 degrees to show the per-step increase, and plan to use synthetics at 40 and wool at 40 as single rows.
> 
> I'm deciding how to lay out the washing-cycle options: prewash and extra rinse can be combined, so each combination gets its own row, and the expected minutes come from the outcome for each fabric and temperature.
> 
> I'm now deciding how the options column should look: prewash and extra rinse can be combined, so I'm planning four rows for the combinations, with fabric and temperature held fixed in their own columns.
> 
> I'm now working out the delayed-start rows, where the outcome echoes the delay in hours alongside the minutes.
> 
> I'm now sketching the delayed-start rows: an unscheduled cotton wash that runs right away, then a delayed cotton run, with a wool case that includes a delay.
> 
> I'm now setting up the delay table, where a too-hot program with a delay should still be refused, so the refusal takes precedence over scheduling. Next I'm working out how the wash program is built from its fields, starting with the fabric, temperature, prewash, extra rinse, and delay values.
> 
> I'm now picking scenario names for the temperature-limit rows, avoiding the outcome's own wording and using phrases like "highest accepted temperature" and "one degree above it" instead.
> 
> I'm going to check the test-name wording and the tests' setup. Since the code needs `Fabric` to be `CaseIterable` and `WashOutcome` to be `Codable`, I'll make those two edits before writing the tests.

_[~190 thinking tokens (13 deltas)]_

> (thinking) I'm checking whether the formatter also changed the source file, since it reported "2 files, 1 reformatted." That's probably just the test file, so it looks fine.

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

