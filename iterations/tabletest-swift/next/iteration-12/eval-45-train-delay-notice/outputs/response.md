I've written the tests and they pass: 9 cases, built and run with `swift build --build-tests` and `swift test`. I'm finishing the write-up now.

**What I wrote** (`Tests/DeparturesTests/DelayNoticeTests.swift`)
- **`decidesTheNoticeForADeparture`** is a `@TableTest` that calls `DelayNotice.notice(for:)`, the function that picks the notice. It has 7 rows, which expand to 8 cases because the cancelled row uses the value set `{0, 90}` for its delay.
  - Delays of 0 and 4 give on time.
  - A delay of 5 starts "delayed", and 59 is the last minute before the refund.
  - A delay of 60 starts the refund, and 185 is well past it.
  - A cancelled departure gives `cancelled(next:)` whatever its delay.
- **`wordsTheNoticeOfADepartureForPassengers`** is one plain `@Test` that calls `DelayNotice.text(for:)` with a 75-minute delay. It checks the full sentence, so it covers the service name, the minutes and the refund wording.

**One change to app code.** I added `Codable` to `Notice` in `Sources/Departures/DelayNotice.swift`. That lets the table cells hold values like `delayed(minutes: 5)` and `cancelled(next: 10:45)`. The conformance is synthesised and adds no behaviour.

**Assumptions**
- "Tests for `text(for:)`" means testing the decision that picks the notice, plus one check that the wording is wired through. I didn't assert every sentence, because those copies would only check that two copies of the text agree.
- A delay below 0, such as an early train, isn't covered. The code treats it as on time, but the spec doesn't say what it should mean.
- The 5- and 60-minute limits are literals in `DelayNotice.notice(for:)`, not constants. So the boundaries are shown as straddling rows (4/5 and 59/60) rather than as a threshold column.