# Eval Review — tabletest variant=reference, Iteration 14

**Model:** sonnet · **Grading:** claude-sonnet-5-5 · **Date:** 2026-12-27 · **Evals:** 1

## Summary

12/12 (100.0%) · 0 tokens · 0.0s

> ⛔ **Void comparison — none of the 1 evals could be compared** vs iteration 13. Every delta below is computed over nothing; an absence of movement here is not evidence that nothing moved. See `analysis-todo.md`.

## Delta vs Iteration 13

**Not comparable (1) — excluded from the deltas above:**
- ⚠️ eval-54-bike-share-fee: iteration 13 did not run this eval; nothing to compare against

## Resource Comparison vs Iteration 13

| Eval | Pass Rate | Prev | Tokens | Prev | Time(s) | Prev |
|------|-----------|------|--------|------|---------|------|
| eval-54-bike-share-fee | 12/12 | — | 0 | — | 0.0 | — |

## Per-Eval Results

### ✅ Eval eval-54-bike-share-fee

**12/12** · 0 tokens · 0ms

- ✅ **has-tabletest-annotation**: Output contains a @TableTest annotation
- ✅ **no-if-switch-in-method**: Test method body contains no if, switch or ternary
- ✅ **has-question-mark-column**: Table has at least one column name ending with '?' (e.g. 'Fee?')
- ✅ **known-issue-marker-on-a-row**: A @TableTest table has a // @known-issue comment on the line directly above a data row.
- ✅ **known-issue-marker-has-a-reason**: Each // @known-issue marker has a reason after it.
- ✅ **tabletest-junit-at-least**: The build file names tabletest-junit 1.3.0 or later, the first release that reads the marker.
- ✅ **faulty-row-states-the-right-fee**: The row for a trip of exactly 30 minutes states the fee of the rule, 0, and it is a row of the table that holds the other rows of the free time. The // @known-issue marker is on the line directly above this row. FAILS when the row expects 25, when the answer has no row for 30 minutes, when the row is commented out, or when the marker is above another row.
- ✅ **known-issue-stays-out-of-the-code**: The answer keeps the build green with the marker only. FAILS when the answer uses @Disabled, an assumption (assumeTrue, assumeFalse, Assumptions), a try and catch, assertThrows on an AssertionError or a like construct for the trip of 30 minutes, or when a test method of its own holds only that case.
- ✅ **free-time-both-sides**: The rows show the end of the free time from both sides: a trip of 30 minutes and a trip of 31 minutes, each in a row or as a member of a value set. FAILS when one of the two is missing.
- ✅ **maximum-shown**: A row shows the maximum: a trip of more than 360 minutes that costs 150. FAILS when no row has a trip of more than 360 minutes.
- ✅ **compiles**: The test sources compile against the project scaffolding
- ✅ **tests-pass**: gradle test passes while TripFee still has the fault

