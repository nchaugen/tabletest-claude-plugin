I wrote four `@TableTest` tables for `WashPlanner.outcome(of:)` in `Tests/WashingMachineTests/WashPlannerTests.swift`. `swift test` passes: 21 cases across the four tables.

| Table | Cases | What it covers |
|---|---|---|
| Refuses a temperature above the fabric's limit | 6 | Each fabric at its limit and one degree past it (cotton 90, synthetics 60, wool 40) |
| Adds 10 minutes for each full 10 °C above 40 | 7 | Base time per fabric; cotton at 49, 50 and 60; synthetics at 60 |
| Adds time for a prewash and for an extra rinse | 5 | Neither, each alone and both; one hot cotton row where all the additions combine |
| Schedules a delayed start for the same wash time | 3 | Start now, a delayed start, and a refused program that has a delay |

I added two words to `Sources/WashingMachine/WashPlanner.swift`: `Fabric` is now `CaseIterable` and `WashOutcome` is now `Codable`. TableTest needs them to read cells like `runs(minutes: 170)`. They are synthesised conformances, so behaviour doesn't change. You said the code is done, so this is a small edit to a file you didn't ask me to touch.

I made these assumptions where the rules were silent:
- **Partial steps:** a temperature of 49 °C adds nothing, and the first 10 minutes come at 50 °C. The code floors to whole steps, and the doc comment doesn't say what a part-step does.
- **Refusal beats scheduling:** a program that is too hot is refused even when it has a delay. I covered this with one row.
- **Not tested:** temperatures below 40 °C and a delay of 0 hours. The rules don't say what either should do.
- **Refusal table:** the accepted rows show the full `runs(minutes:)` result rather than just "accepted". The temperature limits are private in the code, so the table can only show them in the `tooHot(limit:)` cells.

I also ran the TableTest formatter on the test file.