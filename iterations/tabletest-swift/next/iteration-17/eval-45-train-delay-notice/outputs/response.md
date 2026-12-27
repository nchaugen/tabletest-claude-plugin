I wrote the tests in `Tests/DeparturesTests/DelayNoticeTests.swift`, and `swift test` passes: 2 tests, with 13 cases from the table.

`text(for:)` returns sentences that people read. Asserting each sentence would only check one copy of the text against another. So the tests check the decision behind the text, plus one end-to-end check of the text itself.

- **Decision table:** `choosesTheNotice` covers `notice(for:)`, which picks the notice from the delay and whether the train is cancelled.
  - **On-time limit:** delays of 0 and 4 minutes are on time, and 5 minutes is delayed.
  - **Refund limit:** 59 minutes is delayed, and 60 minutes earns a refund.
  - **Cancellation:** a cancelled train gets the cancelled notice at delays of 0, 5 and 60 minutes, with the next departure carried through.
  - **Ignored input:** on the non-cancelled rows, the next departure takes two values, so a row could show that it matters.
- **Wiring test:** `textNamesTheServiceAndTheDelay` checks one full delayed text from `text(for:)`. It confirms the service name and the minutes appear in the text.

I made one change outside the tests: `Notice` in `Sources/Departures/DelayNotice.swift` is now `Codable`. That lets the table cells read values like `delayed(minutes: 5)`, and it adds no behaviour.

- **Fixed values:** the table fixes scheduled time (09.30) and destination (Bergen), since they don't affect which notice is chosen. A doc comment says so.
- **Refund wording not tested:** the refund and cancelled sentences have no wording test. If you want them locked down too, I can add more wiring tests.
- **Thresholds not columns:** the 5 and 60 minute limits are not table columns, because the code exposes no constants for them. The boundary rows pin them instead.
- **Assumptions:** a cancellation overrides any delay, and a delay of exactly 5 minutes counts as delayed.