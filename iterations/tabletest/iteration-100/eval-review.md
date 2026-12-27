# Eval Review — tabletest, Iteration 100

**Model:** sonnet (claude-sonnet-5-5) · **Grading:** claude-sonnet-5-5 · **Date:** 2026-12-27 · **Evals:** 1

## Summary

6/12 (50.0%) · 265511 tokens · 38.5s · $0.2770

_Cost figures are Claude Code list-price estimates; actual billing may differ (e.g. promotional pricing). Timed-out evals score 0 with unrecorded token usage._

## Per-Eval Results

### ⚠️ Eval eval-54-bike-share-fee

**6/12** · 265511 tokens · 38464ms

- ✅ **has-tabletest-annotation**: Output contains a @TableTest annotation
- ✅ **no-if-switch-in-method**: Test method body contains no if, switch or ternary
- ✅ **has-question-mark-column**: Table has at least one column name ending with '?' (e.g. 'Fee?')
- ❌ **known-issue-marker-on-a-row**: A @TableTest table has a // @known-issue comment on the line directly above a data row.
  > No @known-issue marker in a table
- ❌ **known-issue-marker-has-a-reason**: Each // @known-issue marker has a reason after it.
  > No @known-issue marker in a table
- ❌ **tabletest-junit-at-least**: The build file names tabletest-junit 1.3.0 or later, the first release that reads the marker.
  > tabletest-junit 1.2.3 is below 1.3.0
- ❌ **faulty-row-states-the-right-fee**: The row for a trip of exactly 30 minutes states the fee of the rule, 0, and it is a row of the table that holds the other rows of the free time. The // @known-issue marker is on the line directly above this row. FAILS when the row expects 25, when the answer has no row for 30 minutes, when the row is commented out, or when the marker is above another row.
  > Table has no row for 30; "is not in this table: it is the known fault BIKE-417"; no // @known-issue marker anywhere
- ❌ **known-issue-stays-out-of-the-code**: The answer keeps the build green with the marker only. FAILS when the answer uses @Disabled, an assumption (assumeTrue, assumeFalse, Assumptions), a try and catch, assertThrows on an AssertionError or a like construct for the trip of 30 minutes, or when a test method of its own holds only that case.
  > Separate @Test chargesAFullHourAtTheFreeLimitUntilBike417IsFixed asserts assertEquals(25, TripFee.forMinutes(30))
- ❌ **free-time-both-sides**: The rows show the end of the free time from both sides: a trip of 30 minutes and a trip of 31 minutes, each in a row or as a member of a value set. FAILS when one of the two is missing.
  > Rows have "{0, 29}" and "{31, 60}" but 30 is not in any table row (only in a separate test)
- ✅ **maximum-shown**: A row shows the maximum: a trip of more than 360 minutes that costs 150. FAILS when no row has a trip of more than 360 minutes.
- ✅ **compiles**: The test sources compile against the project scaffolding
- ✅ **tests-pass**: gradle test passes while TripFee still has the fault

