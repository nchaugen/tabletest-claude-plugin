I wrote the tests in `Tests/DeparturesTests/DelayNoticeTests.swift`. They build and pass: 10 table cases plus 1 plain test.

`text(for:)` only renders wording for a decision that `notice(for:)` makes. So the table tests the decision, and one plain `@Test` checks the text.

- **Decision table (`decidesWhatThePassengersAreTold`):** each row builds a departure and checks `DelayNotice.notice(for:)`. The rows cover:
  - **On time:** delays of -2, 0 and 4 minutes (a value set).
  - **Delayed:** 5 and 59 minutes.
  - **Refund:** 60 and 240 minutes.
  - **Cancelled:** delays of 0 and 4 (a value set) and 90, which shows cancellation takes precedence over any delay.
- **Text check (`textNamesTheServiceAndStatesTheDelay`):** one departure checked against the full expected sentence. It confirms the service, destination and minutes are filled in. I did not assert each notice's wording separately, since that would only copy the strings.

**Change to app code:** I added `Codable` to `Notice` in `Sources/Departures/DelayNotice.swift`. This lets table cells like `delayed(minutes: 5)` convert to a `Notice`, and it adds no behaviour.

**Assumptions:**
- A negative delay (a train leaving early) counts as on time, because the code treats anything under 5 minutes that way. This is noted in the doc comment.
- The 5- and 60-minute thresholds are hard-coded in the app, not constants. So they appear in the doc comment and as boundary rows (4/5 and 59/60), not as a column.
- The fixture is fixed at the 09:15 service to Bergen, with the next departure at 10:45.

The wording of the four messages is not tested one by one. If you want that, I'd test `text(of:service:)` with short cells.