# Narration — 8

The agent's visible narration, thinking cost and file writes, in order, distilled from
`conversation.jsonl`. Thinking text appears when the run asked the CLI for a summary
(`thinking_display: "summarized"`); the per-block token counts appear either way.

_[~394 thinking tokens (59 deltas)]_

> (thinking) I'm adding a dependency and weighing a two-table design for each strike test: one table for valid inputs returning Money, with null input as its own outcome, and another for rejections. I need a converter that turns strings like "10.00" into Money, and I'm checking how blank expected cells should map to null.
> 
> I'm settling the row choices for the valid-input table: 10.00, 0.01, and null input, and I'm leaving out zero as outside the spec. Money's equality depends on scale, and these inputs share one, so the comparisons hold. For the rejection table I'm using empty strings, "abc", and "-5.00", each asserted to throw through the thrownBy helper, with the expectation class in its own column. Then I'll add the dependency at version 1.2.3.

I wrote the tests in `src/test/java/com/example/MoneyParserTest.java`. They compile, and all 6 cases fail as expected, because `MoneyParser` is still the unimplemented stub (it throws `UnsupportedOperationException`). I left the stub as it was.

I also added `testImplementation 'org.tabletest:tabletest-junit:1.2.3'` to `build.gradle`.

**The two tables**
- **`parsesAmountIntoMoney`** covers the return-a-value cases.
  - `10.00` gives `Money(10.00)`.
  - `0.01` gives `Money(0.01)`.
  - A blank (null) input gives `null`.
- **`rejectsInvalidAmount`** covers the failures. Empty string, `abc` and `-5.00` each expect `java.lang.IllegalArgumentException`.

I split them into two tables because rejection is a separate outcome from returning a value. Each row's expected result sits in its own column, so the test body has no branching. The expected `Money` is built from the cell text by a small converter, `parseMoney`, in the test class.

**Assumptions**
- The parser's `parse` is an instance method, so the test creates a `MoneyParser`.
- The parsed amount keeps the scale of the input text, so `10.00` equals `Money(new BigDecimal("10.00"))`. I noted this in the table's `@Description`.
- I kept to the cases you listed. I did not add rows for zero (`0.00`), whitespace-only input, or more than two decimal places. Those are open decisions for you.

To run the tests, use `gradle test`. The project has no wrapper (`./gradlew` is missing), and I ran it with the system `gradle`.

