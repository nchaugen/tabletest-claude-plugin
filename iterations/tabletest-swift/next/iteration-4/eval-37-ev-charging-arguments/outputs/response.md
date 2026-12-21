I converted two of the three tests in `Tests/ChargingTests/ChargingFeeTests.swift` to `@TableTest` and left the third as it was. `swift build --build-tests` succeeds and `swift test` passes, with the same 8 + 3 + 3 cases as before.

- **Charging fees (8 sessions):** now a table with `Charger`, `Minutes` and `Fee (euros)?` columns. `Charger` reads the enum's raw value, so no conversion code was needed. The scenario names say where each row sits against the rule, for example `Last free minute` and `First minute of the next`. They don't repeat the fee in the row.
- **Unread meter:** the `zip` pairs became three rows, one per charger.
- **Free for five minutes:** I kept this as `@Test(arguments: Charger.allCases)`, with a comment saying why. The chargers come from the app, so a charger added later is tested automatically, and a hand-written table would lose that.

I kept the existing test display names as table titles. I made no changes to the app code or `Package.swift`.

I assumed all eight session rows should stay, as they are in the original. I didn't add a `Rate` or `Cap` column. That would be a design change, not a conversion, and the rates and caps aren't inputs to the function.