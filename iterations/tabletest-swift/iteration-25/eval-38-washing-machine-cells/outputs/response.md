I wrote the tests in `Tests/WashingMachineTests/WashPlannerTests.swift`. The package builds and all 21 cases pass.

**Tables**
- **`refusesATemperatureAboveTheFabricLimit`** (6 cases): each fabric at its limit and one degree over it. These rows also show the wash time at the limit, because the duration isn't observable apart from the outcome. The doc comment says so.
- **`addsTimeForHeatPrewashAndExtraRinse`** (11 cases):
  - the base time for each fabric
  - below 40 °C, which adds nothing
  - three consecutive 10 °C steps, to show the time is added per step
  - prewash alone, extra rinse alone, and both together
  - a row combining a hot wash with both extras
- **`schedulesAWashWhenTheStartIsDelayed`** (4 cases):
  - a blank delay, which runs now
  - a delay, which schedules the wash
  - a delay with a prewash, where the wash time stays the same
  - a delayed wool wash at 60 °C, which is refused

**Change to app code:** I made two one-word changes in `Sources/WashingMachine/WashPlanner.swift` so the table cells can convert to app types. `Fabric` is now `CaseIterable`, and `WashOutcome` is now `Codable`. There is no behaviour change.

**Assumptions**
- Time is added in whole 10 °C steps, so I only used multiples of 10 above 40 °C. The code rounds down for something like 45 °C, but the rules don't say what should happen.
- I left out a delay of 0 hours. The code treats it as scheduled, but the rules don't say whether it counts as delayed.

I ran the table formatter, so the table alignment in the test file differs from what I first wrote.