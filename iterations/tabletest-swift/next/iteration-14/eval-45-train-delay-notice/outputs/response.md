I wrote and ran the tests for `DelayNotice.text(for:)`, and they pass. The work was done, so I'm summing it up now.

**What I wrote** (`Tests/DeparturesTests/DelayNoticeTests.swift`)
- **A table** for the decision behind the text. `text(for:)` picks its sentence from `notice(for:)`. The table calls that function and covers:
  - the on-time tier at delays of 0 and 4 minutes;
  - 5 and 59 minutes, the two edges of the delayed tier;
  - 60 minutes, where the refund starts;
  - cancellation, with 0 and 90 minutes of delay.
  
  `Next Departure` varies across rows with a value set (10.45 or 11.30), and the cancelled rows show the notice carries it.
- **One plain `@Test`** that checks `text(for:)` end to end. It checks the full sentence for a 20-minute delay: the service name, the minutes, and the delayed wording. I didn't assert every sentence, because that would only check one copy of the text against another.

**One change outside the tests:** I added `Codable` to `Notice` in `Sources/Departures/DelayNotice.swift`. It adds no behaviour, but without it a table cell can't hold `delayed(minutes: 5)`.

**Assumptions**
- By "tests for `text(for:)`" I took you to mean the decision that picks the notice, plus one check of the text. The table asserts on `notice(for:)`, not on the sentences.
- The thresholds (5 and 60 minutes) are literals in the code, not constants. They are stated in the table's doc comment rather than as a column the test can't read.
- Delays below 0 are untested, since the code treats them as on time and the spec doesn't mention them.

`swift test` passes: 2 tests, 13 cases.