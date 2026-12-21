I wrote three `@TableTest` tables in `Tests/WashingMachineTests/WashPlannerTests.swift`. `swift build --build-tests` and `swift test` pass, with 19 cases across the three tables.

**Tables**
1. **Refuses a temperature above the fabric limit** has 6 rows. Each fabric has a pair of rows straddling its limit: 90/91 for cotton, 60/61 for synthetics, 40/41 for wool. The `Refused Above (°C)?` column is blank when the program is accepted.
2. **Adds up the wash time from fabric, temperature and extras** has 10 rows.
   - The base time of each fabric is covered.
   - The 40, 50 and 60 °C steps are three consecutive values, so a per-step rule can be told from a flat extra.
   - Prewash and extra rinse are each tested alone, then together.
   - One row combines every contribution.
3. **Schedules a delayed start with the same wash time** has 3 rows. They cover starting now (blank delay), a delayed start that keeps the same minutes, and a delay on a program that is too hot, which is still refused.

**One change to the app code.** You said the code is done, but the table cells need conversions that can only come from the app types. Test targets can't synthesise them. I added `CaseIterable` to `Fabric` and `Codable` to `WashOutcome`, and changed nothing else. Behaviour is unchanged.

**Assumptions**
- The rules don't say what a step of less than 10 °C adds (for example 45 °C), so no row covers it.
- They also don't say what happens below 40 °C or with a 0-hour delay, so there are no rows for those either.
- The code treats a program that is too hot as refused even when a delay is set. I read that as intended and put it in a row.
- The refusal table's expectation is the limit, read through a small test-local `WashOutcome.refusedAbove` property. That keeps the arithmetic out of that table and any branching out of the test body.