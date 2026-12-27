# Narration — 8

The agent's visible narration, thinking cost and file writes, in order, distilled from
`conversation.jsonl`. Thinking text appears when the run asked the CLI for a summary
(`thinking_display: "summarized"`); the per-block token counts appear either way.

_[~408 thinking tokens (60 deltas)]_

> (thinking) I'm adding the tabletest-junit 1.3.0 dependency, and I'm laying out two tables per skill: one for parsed values, including null cases, and one for rejections. I'll keep the rejected rows apart from the value table, and handle blank inputs and expected cells as null. For the money converter, I'm planning to map the expected "10.00" cell to a Money value through a String-to-Money type converter, though blank cells will skip the converter.
> 
> I'm settling on a separate rejection table for the negative and zero-ish inputs, with the empty string kept apart from the null case in the value table. I'm weighing whether to add '-0.01' and whether "0.00" belongs in the tests at all, and I'll note it as an open question. For the Money column, I'm checking that the scale-sensitive equals will hold, since both "10.00" values share the same scale.

_[~211 thinking tokens (16 deltas)]_

> (thinking) The sed command choked on macOS with an undefined label, so the whole && chain stopped before mkdir and the file write ever ran. That means the file isn't there, so I'll redo it with the Edit tool.

**Edit /private/var/folders/fz/zxx_qbvj49gbql83cc5l47pr0000gn/T/eval-next-1798337378287/eval-8-work/build.gradle (edit)**

**Write /private/var/folders/fz/zxx_qbvj49gbql83cc5l47pr0000gn/T/eval-next-1798337378287/eval-8-work/src/test/java/com/example/MoneyParserTest.java (57 lines)**

I added the TableTests in `src/test/java/com/example/MoneyParserTest.java`. They compile and run, and all 6 rows fail, which is what you want before implementing.

I left the `MoneyParser` stub as it was, so it still throws `UnsupportedOperationException`. The only other change is `testImplementation 'org.tabletest:tabletest-junit:1.3.0'` in `build.gradle`.

**Tables**
- **`parsesAmountIntoMoney`** covers `10.00` → `Money(10.00)`, `0.01` → `Money(0.01)`, and a blank input, which is null, → `null`.
- **`rejectsInvalidAmount`** covers `''`, `abc` and `-5.00`. Each row has a `Throws?` column holding `java.lang.IllegalArgumentException`. The test records which exception, if any, the parser throws and compares it with that column. It doesn't branch per row.

I used two tables because the rejections would leave the parsing table meaningful without them. The null case sits in the value table because it returns a value rather than throwing.

**Assumptions**
- **`Money` equality:** `Money` is a record around `BigDecimal`, so its equality is scale-sensitive. `10.00` must parse as scale 2. The table's `@Description` says so.
- **Zero:** the spec doesn't say whether `0.00` is valid, so I left it out and noted it as an open question in the `@Description`.
- **Rejection rows:** I wrote one row per rejection reason you named, with no extra rows such as whitespace or `1.234`. The spec doesn't cover those.

Test run: `./gradlew test --offline`.

