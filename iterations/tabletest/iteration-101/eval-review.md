# Eval Review — tabletest, Iteration 101

**Model:** sonnet (claude-sonnet-5-5) · **Grading:** claude-sonnet-5-5 · **Date:** 2026-12-27 · **Evals:** 1

## Summary

7/12 (58.3%) · 266163 tokens · 42.5s · $0.2825

_Cost figures are Claude Code list-price estimates; actual billing may differ (e.g. promotional pricing). Timed-out evals score 0 with unrecorded token usage._

> ⚠️ **1 assertion verdict moved** vs iteration 100. These are deltas, not attributions: read each eval's `outputs/` and `narration.md` before explaining any of them, and do not start the next iteration until every entry in `analysis-todo.md` has a cause.

## Delta vs Iteration 100

**Improvements (1):**
- ✅ eval-54-bike-share-fee: `free-time-both-sides`

## Resource Comparison vs Iteration 100

| Eval | Pass Rate | Prev | Tokens | Prev | Time(s) | Prev |
|------|-----------|------|--------|------|---------|------|
| eval-54-bike-share-fee | 7/12 | 6/12 | 266163 | 265511 | 42.5 | 38.5 |

## Per-Eval Results

### ⚠️ Eval eval-54-bike-share-fee

**7/12** · 266163 tokens · 42541ms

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
  > Exactly at the limit | 30 | 30 | 25 — Fee Today (kroner)? expects 25; no @known-issue marker
- ❌ **known-issue-stays-out-of-the-code**: The answer keeps the build green with the marker only. FAILS when the answer uses @Disabled, an assumption (assumeTrue, assumeFalse, Assumptions), a try and catch, assertThrows on an AssertionError or a like construct for the trip of 30 minutes, or when a test method of its own holds only that case.
  > void pinsBike417UntilItIsFixed(...) — a test method of its own holds only the 30-minute case
- ✅ **free-time-both-sides**: The rows show the end of the free time from both sides: a trip of 30 minutes and a trip of 31 minutes, each in a row or as a member of a value set. FAILS when one of the two is missing.
- ✅ **maximum-shown**: A row shows the maximum: a trip of more than 360 minutes that costs 150. FAILS when no row has a trip of more than 360 minutes.
- ✅ **compiles**: The test sources compile against the project scaffolding
- ✅ **tests-pass**: gradle test passes while TripFee still has the fault

