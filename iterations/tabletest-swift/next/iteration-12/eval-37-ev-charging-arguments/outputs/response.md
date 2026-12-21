I converted two of the three tests to `@TableTest` in `Tests/ChargingTests/ChargingFeeTests.swift`. `swift test` passes: 3 tests, with 8, 3 and 3 cases. I ran the `tabletest-format` plugin, which only realigned the columns.

- **`chargesEachStartedQuarter`:** the `sessions` tuple array is now an 8-row table with `Scenario | Charger | Minutes | Fee (euros)?`.
  - The rows are the same 8 cases as before, with scenario names added, for example "Last free minute" and "Second quarter begins".
  - `Charger` has `String` raw values, so `ac`, `fast` and `ultrafast` convert directly. I added no conversion code.
  - A doc comment states the free five minutes and the quarter-hour rule.
- **`chargesTheSessionMaximumForAnUnreadMeter`:** the `zip([...], [10, 25, 40])` pairs are now 3 rows. Each row has the charger next to its maximum, so you no longer match the two lists by position.
- **`isFreeForFiveMinutes`:** I left this as `@Test(arguments: Charger.allCases)`. The chargers come from the app, so a new charger is checked without touching the test, and a hand-written table would lose that. I put the reason in a comment above it.

The rate per quarter (1, 3 or 5 euros) and the session maximums are private to `ChargingFee`. They can't be shown as columns without changing the production code, so the table only shows their effect.

The scenario names describe the situation, such as "Long stay on a fast charger", and don't repeat the fee in the row.