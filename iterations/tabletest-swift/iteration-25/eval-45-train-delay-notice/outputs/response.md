I wrote the tests in `Tests/DeparturesTests/DelayNoticeTests.swift`, and `swift build --build-tests` and `swift test` both pass (7 table cases plus 1 plain test). The table tests `notice(for:)`, the function that decides the notice, rather than the wording `text(for:)` builds from it.

- **Decision table (`decidesWhichNoticeADepartureGets`):** `text(for:)` only turns the result of `notice(for:)` into a sentence. Each row builds a `Departure` for the 08:15 service to Oslo, with 09:15 as the next departure, and checks the `Notice`.
  - On time: delays of 0 and 4 minutes, one row.
  - Delayed: 5 and 59 minutes, one row each, so both sides of the 4/5 boundary are covered.
  - Refund: 60 minutes, which sits just past the 59-minute row.
  - Cancelled: delays of 0 and 90 minutes, one row, showing that a cancellation wins over any delay and offers the next departure.
- **Wording check (`wordsTheNoticeForTheDepartureOnTheBoard`):** one plain `@Test` calls `text(for:)` for a 75-minute delay. It checks the full refund sentence, including the service name and minutes. I didn't assert every sentence, because that would only check the strings against a copy of themselves.

I added `Codable` to `Notice` in `Sources/Departures/DelayNotice.swift`, so a table cell can read `delayed(minutes: 5)`. That is the only change outside the test file, and it adds no behaviour.

**Assumptions:**
- Delays under 5 minutes count as on time and 60 or more earns a refund, as the doc comment says.
- Negative delays (a train running early) aren't tested, because the code doesn't treat them specially.
- `text(of:service:)` has no table of its own, since it only switches on the notice and fills in the service and minutes.