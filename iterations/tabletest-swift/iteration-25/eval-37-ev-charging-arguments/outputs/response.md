I converted two of the three tests in `Tests/ChargingTests/ChargingFeeTests.swift` to `@TableTest` and left the third as it was. `swift test` passes, and the table formatter has aligned the columns.

- **Fee per session:** the 8 tuples are now 8 rows with columns `Charger | Minutes | Fee (EUR)?`. The five-minute and fifteen-minute boundaries are still shown from both sides. The test was renamed to `chargesEachStartedQuarterAfterTheFreeMinutes` to describe what the code does.
- **Unread meter:** the `zip` of chargers and amounts is now 3 rows, one per pair.
- **Free for five minutes:** I kept this as `@Test(arguments: Charger.allCases)` and added a comment explaining why. The cases come from the app, so a new `Charger` case gets tested without any edit. A hand-written table would lose that.

Each row has a scenario name, e.g. "Last free minute" or "Highest-rate charger, very long". I wrote the names myself because the old tuples had none.

All 14 cases are kept: 8 + 3 + 3. I didn't add or drop any rows. The `Charger` cells use the enum's raw values (`ac`, `fast`, `ultrafast`), so the app code needed no changes.

I didn't add a column for the five free minutes, so that threshold is only visible through the 5 and 6 minute rows. I held back because you asked for a conversion, not new coverage.