I converted two of the three tests in `Tests/ChargingTests/ChargingFeeTests.swift` to `@TableTest` and left the third as it was. The build passes and `swift test` passes, with 8, 3 and 3 cases.

- **Fee per session:** the `sessions` tuple array is now one table with scenario, charger, minutes and fee columns. All 8 cases are kept. Each scenario names where its row sits against the rule, such as "Last free minute" and "First minute of the next quarter". None of the names repeat the expected fee.
- **Unread meter:** the `zip(...)` pairing is now a 3-row table, one row per charger.
- **Every charger is free for five minutes:** I kept `@Test(arguments: Charger.allCases)` and added a comment saying why. The arguments come from the app's enum, so a new charger is covered automatically. A hand-written table would lose that.

The `Charger` enum already has `String` raw values, so the cells read `ac`, `fast` and `ultrafast` directly. No conversion code was needed.

I gave both tables the original display names as titles. The fee column is headed `Fee (EUR)?`, with `?` marking it as the expected value. I also ran the package's table formatter, which reformatted one file.