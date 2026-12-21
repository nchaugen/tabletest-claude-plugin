I wrote the tests in `Tests/DeparturesTests/DelayNoticeTests.swift`, and they build and pass (10 cases).

I made one change to app code. I added `Codable` to `Notice` in `Sources/Departures/DelayNotice.swift`. The table needs it so a cell can read `delayed(minutes: 5)`. The compiler synthesizes it, so no behavior changes.

**What the tests cover**
- **Table test on `notice(for:)`**: `text(for:)` only renders wording, so I tested the decision behind it. That table covers:
  - 0 and 4 minutes give `onTime`.
  - 5 and 59 minutes give `delayed`.
  - 60 and 180 minutes give `delayedWithRefund`.
  - A cancelled departure gives `cancelled(next: 10:45)` at 0, 30 and 90 minutes of delay.
- **One plain `@Test` on `text(for:)`**: a 09:15 service to Bergen delayed 20 minutes. It checks the exact sentence, so it covers the service phrase and the minutes.

**Assumptions**
- I didn't write a test for each sentence template. It would only check the strings against copies of themselves. A change to the wording should be caught by the single `text(for:)` test.
- The 5-minute and 60-minute thresholds are literals in the code, not constants. They show up only as the boundary rows and in the doc comment.
- I left out negative delays, since the code treats everything under 5 as on time.