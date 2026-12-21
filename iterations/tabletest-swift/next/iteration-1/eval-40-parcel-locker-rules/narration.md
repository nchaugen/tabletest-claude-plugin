# Narration — 40

The agent's visible narration, thinking cost and file writes, in order, distilled from
`conversation.jsonl`. Thinking text appears when the run asked the CLI for a summary
(`thinking_display: "summarized"`); the per-block token counts appear either way.

_[~180 thinking tokens (9 deltas)]_

> (thinking) I need to read the table-design reference file in full, found at skills/tabletest-swift/references/table-design.md in the work directory.

_[~1,606 thinking tokens (213 deltas)]_

> (thinking) I'm working through the attempt rules: with 0, 1 or 2 wrong codes already entered, a wrong code leaves 2 or 1 attempts, and a third wrong code blocks the parcel. A parcel already at three or more is blocked outright.
> 
> I'm settling the edge cases now: a 72-hour cutoff that treats 72 as still valid and 73 as returned, with expired taking precedence over blocked, and a short code counted as a wrong code.
> 
> I'm laying out the code-attempt table: a right code opens the parcel at any point before the third wrong one, a first or second wrong code leaves one or two attempts, and a third wrong code blocks it. I'm also noting that a malformed, one-digit-short code should count as a wrong code.
> 
> I'm setting the 72-hour boundary so that a right code still opens the parcel at 72 hours, while anything past that gets returned to the depot. For the table, I'll use a pickup code of 482913 and compare it against a typed 482913 and a wrong 482915, holding the wrong-code count at 0 and 3 to cover both the window and the blocked case.
> 
> I'm putting the pickup code column into each table, and building the parcel in the body with its pickup code, wrong-code count and hours since delivery. The 72-hour window gets its own column, though nothing in the code reads it, so it only documents the boundary. I'll keep that parameter even though the body never uses it, and note it so the unused value is not mistaken for a check.
> 
> I'm making PickupResult Codable so the expectation cells can hold wrongCode(attemptsLeft:) values, and I'll leave the stub itself unimplemented. I'm also renaming the scenarios so their names don't echo the outcome, with the mistyped-code case getting a name that describes the situation rather than the result.
> 
> I'm trying out scenario names that describe the situation instead of echoing the outcome: "Fresh parcel" and "One attempt used" for the wrong-code cases, and "Last attempt available" for a matching code after two misses.
> 
> I'm drafting the window table now: the right code should open the parcel at 72 hours, and a late pickup past that should be returned regardless of the code typed, even when the parcel is already blocked. For the blocked case I'm keeping one row with three wrong codes and both a matching and a mismatched code typed.
> 
> I'm settling the remaining test details: the malformed-code row stays in the attempt table, and the blocked case holds at three wrong codes, since a larger count adds nothing. The result cell for an opening is just the plain case, so the test body is a single throwing call compared against the expected result.

_[~341 thinking tokens (52 deltas)]_

> (thinking) The sed edit didn't work, so I need to redo the app change with the macOS-compatible form of the command. I'm also considering whether the last-hour row belongs in the "expired returns" table, since its expectation mixes up opens and returns. I think the boundary pair should stay together as one rule, and I'm weighing whether to keep the function name or retitle it to "Closes the pickup window 72 hours after delivery."
> 
> I'm weighing a handful of label names for the second table's row, since the current wording just echoes the input. "Blocked after third attempt" echoes the word "blocked," so I'm leaning toward "Third attempt used up" instead, which reads cleanly.

The tests are in `Tests/ParcelLockerTests/PickupTests.swift`. They compile, and all 17 cases fail with `NotImplemented()`, as intended.

The stub `Locker.pickUp` still throws. I made one change to `Pickup.swift`: `PickupResult` now conforms to `Codable`, so a table cell can say `wrongCode(attemptsLeft: 2)`. It adds no behaviour.

There are three `@TableTest` tables:
- **`refusesAWrongCodeAndCountsTheAttemptsLeft`** (6 cases):
  - The right code opens the locker with 0 or 2 earlier wrong codes.
  - A wrong code at 0 and at 1 earlier wrong codes gives `attemptsLeft` 2 and 1.
  - A wrong code at 2 earlier wrong codes gives `blocked`.
  - A five-digit code counts as a wrong code.
- **`keepsABlockedParcelBlocked`** (2 cases): at 3 wrong codes in a row, both the right code and a wrong code give `blocked`.
- **`closesThePickupWindow72HoursAfterDelivery`** (9 cases): a right code at 72 hours opens. At 73 hours the result is `returnedToDepot` for every code and every count of earlier wrong codes (0 to 3), blocked parcels included.

The spec didn't settle four points, so I assumed:
- **Counting attempts:** `wrongCodesInARow` is the count before this attempt. The third wrong code returns `blocked`, not `wrongCode(attemptsLeft: 0)`.
- **72 hours:** it is inclusive. A parcel at 72 whole hours can still be picked up, and 73 is expired.
- **Expired and blocked:** an expired parcel returns `returnedToDepot` even if it was also blocked.
- **Bad codes:** any code that isn't the pickup code, including a short one, is a wrong code.

These assumptions are in the doc comment on `PickupTests`. If any of them is wrong, the table cells to change are the `blocked` row, the 72/73 rows and the `returnedToDepot` row.

The window table has a "Pickup Window (hours)" column of 72 so the limit is visible. `pickUp` isn't given the window, so the tests don't assert it.

