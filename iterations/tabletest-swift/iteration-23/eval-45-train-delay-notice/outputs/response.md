I added tests for `DelayNotice`, and `swift build --build-tests` and `swift test` both pass. The new tests are in `Tests/DeparturesTests/DelayNoticeTests.swift`. The table runs as 12 cases, and there is one plain `@Test`.

**What I tested:** `text(for:)` only renders the wording of `notice(for:)`'s decision. So the table tests the decision, and one plain test checks the wording. I did not assert all four sentences, because a copy of each string only checks that two copies agree.

**Decision table (`decidesWhichNoticeADepartureGets`):**
- **Within the grace period:** delays 0 and 4 give `onTime`.
- **First minute past the grace period:** a delay of 5 gives `delayed(minutes: 5)`.
- **Last minute before the refund:** a delay of 59 gives `delayed(minutes: 59)`.
- **Beyond the refund threshold:** a delay of 60 gives `delayedWithRefund(minutes: 60)`.
- **Withdrawn from the timetable:** a cancelled departure with a delay of 0 or 90 gives `cancelled(next: 10:45)`.
- **Ignored inputs:** a running departure's next-departure time is varied across two values, and a cancelled departure's delay across two values. That shows these inputs don't change the result.

**Wording test (`textNamesTheServiceAndTheDelay`):** it checks the full text for a 20-minute delay through `text(for:)`. That covers the service name, the minutes and the delayed wording.

**One source change:** I added `Codable` to `Notice` in `Sources/Departures/DelayNotice.swift`. This lets the table write results as `delayed(minutes: 5)`. It adds no behaviour.

**Assumptions:**
- Scheduled time and destination are fixed in the test body, because the decision doesn't read them.
- I didn't test negative delays (early departures). The code treats anything under 5 as on time, but the spec doesn't mention early departures.
- The refund and cancellation wordings, and the `text(of:service:)` helper, have no direct tests.