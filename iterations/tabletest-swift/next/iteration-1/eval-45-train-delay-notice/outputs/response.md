I wrote the tests for `DelayNotice.text(for:)` in `Tests/DeparturesTests/DelayNoticeTests.swift`, and they build and pass (2 tests, 10 cases).

- **Decision table:** `text(for:)` only renders the result of `notice(for:)` as prose. So I tested the decision with a `@TableTest` on `notice(for:)`. It has 5 rows, and two rows use value sets, which expand to 9 cases.
  - **On-time delays (0 and 4):** one row, as both give the same result.
  - **First delayed minute (5):** the lowest delay that counts as delayed.
  - **Last delayed minute (59):** the last delay before a refund.
  - **First refund minute (60):** the lowest delay that earns a refund.
  - **Well into refund territory (180):** a delay far past 60.
  - **Cancelled departures:** a single row covers delays of 0, 5 and 60. It shows that a cancelled departure points to the next departure whatever its delay.
- **Wiring test:** one plain `@Test` calls `text(for:)` for a 75-minute delay. It checks the full refund sentence, including the service name and the minutes. I didn't assert each notice's wording separately, because that would only check that two copies of the same text agree.

**One change outside the tests:** I added `Codable` to the `Notice` enum in `Sources/Departures/DelayNotice.swift`. This lets a table cell read a value like `delayed(minutes: 5)`. It adds no behaviour.

**Assumptions:**
- The 5-minute and 60-minute thresholds are literals in the code, so I stated them in the doc comment instead of as a column.
- The scheduled time and destination are held fixed in the table, since the decision ignores them.