I wrote four `@TableTest` tables for `WashPlanner.outcome(of:)` in `Tests/WashingMachineTests/WashPlannerTests.swift`. `swift build --build-tests` succeeds, and `swift test` passes all 33 cases.

**Tables**
- **`refusesATemperatureAboveTheFabricLimit`** has 6 rows. Each fabric gets one row at its limit (cotton 90, synthetics 60, wool 40) and one row 1 °C over it.
- **`lengthensTheWashForEachTenDegreesAboveForty`** has 10 rows and 17 cases.
  - Cotton covers every 10 °C step. Each step is a value set holding the step's first and last temperature (for example `{50, 59}`), so both edges of every boundary are tested.
  - The first cotton row also holds temperatures below 40 °C, to check they add no time.
  - Synthetics and wool get one row per step.
- **`addsTimeForPrewashAndExtraRinse`** has 5 rows: neither option, prewash alone, extra rinse alone, both on cotton, and both on synthetics.
- **`schedulesAWashWithADelayedStart`** has 5 rows: no delay (blank cell), a delay of several hours, a delay of zero, a delay on a longer wash, and an over-limit temperature with a delay, which is refused.

**Change to app code** (adds no behaviour): `Fabric` now conforms to `CaseIterable` and `WashOutcome` to `Codable`, in `Sources/WashingMachine/WashPlanner.swift`. This lets table cells read `cotton` and `runs(minutes: 170)` directly, without conversion code in the tests.

**Assumptions** (also in the doc comments)
- A partial 10 °C step adds nothing, so 49 °C takes the base time. The doc comment says "each 10 °C above 40" and the code rounds down, so I pinned that reading.
- A delay of 0 hours counts as scheduled, not as "now". Only a blank delay starts the wash now.
- Temperatures below 40 °C add no time.
- The refusal table's accepted rows also check the running time. The public API can't separate the two, so I noted that in the doc comment.