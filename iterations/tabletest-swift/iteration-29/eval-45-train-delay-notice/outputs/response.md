I wrote the tests for `DelayNotice.text(for:)` in `Tests/DeparturesTests/DelayNoticeTests.swift`. `swift test` passes: the table gives 14 cases and the wiring test is one more.

The notice wording is read by people, so I tested the decision behind it and checked the text with one test.

- **Decision table, `decidesTheNoticeForADeparture`:** it calls `DelayNotice.notice(for:)`, which `text(for:)` uses to pick the wording. It covers every tier and both sides of each boundary:
  - 4 minutes is on time.
  - 5 and 59 minutes are delayed.
  - 60 and 135 minutes are delayed with a refund.
  - A cancelled train gives the next departure whatever the delay (0, 30 or 90 minutes).
  - For non-cancelled trains, the next departure varies across two values to show it doesn't change the notice.
- **Wiring test, `textNamesTheServiceAndCarriesTheNoticeData`:** a single `@Test` calls `text(for:)` with a 75-minute delay. It checks the full string, including the service name and the minutes. I did not assert each notice's wording sentence by sentence, because that would only check that two copies of the text agree.

I made one change outside the tests. I added `Codable` to `Notice` in `Sources/Departures/DelayNotice.swift`, so table cells can read values like `delayedWithRefund(minutes: 60)`. It adds no behaviour.

**Assumptions:**
- I assumed the 5-minute and 60-minute limits are as the doc comment on `notice(for:)` states them. The code has them as literals, so they appear as boundary rows, not as a threshold column.
- The scheduled time and destination are fixed at 14:05 and Oslo, since the notice doesn't depend on them. The table's doc comment says so.
- Times in the table cells are quoted, because the colon in `15:05` breaks parsing inside a value set.