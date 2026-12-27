I wrote three `@TableTest` tables in `Tests/WashingMachineTests/WashPlannerTests.swift`. `swift test` passes all 20 cases (7 + 10 + 3).

**One change to app code.** You said the code was done, but a table cell can't read `Fabric` or `WashOutcome` as they stood. I added `CaseIterable` to `Fabric` and `Codable` to `WashOutcome` in `Sources/WashingMachine/WashPlanner.swift`. Both are synthesised, so no behaviour changes. That lets cells read `cotton` and `scheduled(inHours: 3, minutes: 120)` directly, with no conversion code in the tests.

**The tables**
1. **Refuses a temperature above the fabric's limit** (7 rows):
   - Each fabric has its own limit, so each gets a row at the limit and one a degree over: cotton 90/91, synthetics 60/61, wool 40/41.
   - One more row checks that a delayed start doesn't rescue a refused wash.
   - The accepted rows show the full outcome, such as `runs(minutes: 170)`, so these rows also depend on the time rules.
2. **Adds up the wash time from fabric, temperature and options** (10 rows):
   - It has one row per fabric at 40 °C.
   - It has temperature rows at 30, 49, 50 and 60 °C.
   - It has rows for prewash only, extra rinse only, and both together with a 60 °C synthetics wash.
3. **Schedules a delayed wash for the time it would take now** (3 rows): no delay, a plain 3-hour delay, and a wool wash with prewash and rinse delayed 6 hours.

**Assumptions** (the doc comment doesn't settle these, so I matched what the code does):
- "Each 10 °C above 40 adds 10 minutes" means whole steps only. 49 °C adds nothing and 50 °C adds 10.
- Temperatures below 40 °C add nothing and don't shorten the wash (the 30 °C row).
- A delay of `0` hours would count as `scheduled`, not `runs`. I left that case out because the doc comment doesn't cover it.

I also ran the table formatter, which reformatted the test file.