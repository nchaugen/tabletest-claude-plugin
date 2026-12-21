# Narration — 45

The agent's visible narration, thinking cost and file writes, in order, distilled from
`conversation.jsonl`. Thinking text appears when the run asked the CLI for a summary
(`thinking_display: "summarized"`); the per-block token counts appear either way.

_[~165 thinking tokens (7 deltas)]_

> (thinking) The project is built on TableTest Swift, so I'll load the tabletest-swift skill.

_[~906 thinking tokens (105 deltas)]_

> (thinking) I'm settling the design: text(for:) should produce person-readable wording, building on the existing notice(for:) decision. For the tests, I'm thinking of a table over notice(for:) cases, which means Notice needs to be Codable, and I'd add one plain wiring test through text(for:). I'm also weighing whether the service name and minutes interpolation deserves its own small table at text(of:service:).
> 
> I'm weighing whether the service name and minutes interpolation needs its own test, and I'm leaning toward one wiring test with a delayed departure that checks the full text. For the decision table, I'd cover the tiers and both sides of each boundary, plus cancelled taking precedence over delay.
> 
> I'm settling the table rows: a delay of 4 minutes is on time, and the delayed tier starts at 5 with checks at 5 and 59, with 60 as the refund case. Cancelled rows will use delay values of 0 and 90 with a fixed next departure at 09:15, and the non-cancelled rows will keep that column constant.
> 
> I'm going to keep the wiring test to one case, a delayed departure checked against the full text, since that covers the service name and minutes without a separate table. The refund path is already reached through text(for:), so one test is enough, though I'll note in my reply why I stopped at one.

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

