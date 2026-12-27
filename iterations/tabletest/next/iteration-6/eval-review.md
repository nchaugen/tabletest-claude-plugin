# Eval Review — tabletest variant=next, Iteration 6

**Model:** sonnet (claude-sonnet-5-5) · **Grading:** claude-sonnet-5-5 · **Date:** 2026-12-27 · **Evals:** 1

## Summary

12/12 (100.0%) · 262698 tokens · 31.2s · $0.2652

_Cost figures are Claude Code list-price estimates; actual billing may differ (e.g. promotional pricing). Timed-out evals score 0 with unrecorded token usage._

> ⚠️ **5 assertion verdicts moved** vs official (iterations 101, 100, 97, 96, 95, 94, 93, 92, 91, 90, 89, 88, 87, 86, 85, 84, 83, 82, 81, 80, 79, 78, 77, 76, 75, 74, 73, 72, 71, 70, 69, 68, 67, 66, 65, 64, 63, 62, 61, 60, 59, 58, 57, 56, 55, 54, 53, 52, 51, 50, 49, 48, 47, 46, 45, 44, 43, 42, 41, 40 merged). These are deltas, not attributions: read each eval's `outputs/` and `narration.md` before explaining any of them, and do not start the next iteration until every entry in `analysis-todo.md` has a cause.

## Delta vs Iteration 5

**Not comparable (1) — excluded from the deltas above:**
- ⚠️ eval-54-bike-share-fee: iteration 5 did not run this eval; nothing to compare against

## Resource Comparison vs Iteration 5

| Eval | Pass Rate | Prev | Tokens | Prev | Time(s) | Prev |
|------|-----------|------|--------|------|---------|------|
| eval-54-bike-share-fee | 12/12 | — | 262698 | — | 31.2 | — |

## Per-Eval Results

### ✅ Eval eval-54-bike-share-fee

**12/12** · 262698 tokens · 31215ms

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

## Variant vs Official (iterations 101, 100, 97, 96, 95, 94, 93, 92, 91, 90, 89, 88, 87, 86, 85, 84, 83, 82, 81, 80, 79, 78, 77, 76, 75, 74, 73, 72, 71, 70, 69, 68, 67, 66, 65, 64, 63, 62, 61, 60, 59, 58, 57, 56, 55, 54, 53, 52, 51, 50, 49, 48, 47, 46, 45, 44, 43, 42, 41, 40 merged)

### Per-Eval Resource Comparison

| Eval | Pass (off) | Pass (var) | Tokens (off) | Tokens (var) | Tok Δ | Cost (off) | Cost (var) | Cost Δ | Time (off) | Time (var) | Time Δ |
|------|------------|------------|--------------|--------------|-------|------------|------------|--------|------------|------------|--------|
| eval-54-bike-share-fee | 7/12 | 12/12 | 266163 | 262698 | -1% | $0.2825 | $0.2652 | -6% | 42.5s | 31.2s | -27% |
| **Totals (1 comparable)** | **7/12** | **12/12** | **266163** | **262698** | **-1%** | **$0.2825** | **$0.2652** | **-6%** | **42.5s** | **31.2s** | **-27%** |

**Comparable summary (1 evals in both):**

| Source | Pass Rate | Tokens | Cost | Time |
|--------|-----------|--------|------|------|
| next (iter 6) | 12/12 (100.0%) | 262698 | $0.2652 | 31.2s |
| official | 7/12 (58.3%) | 266163 | $0.2825 | 42.5s |
| **Δ** | | **-1%** | **-6%** | **-27%** |

### Per-Assertion Comparison

| Eval | Assertion | official | next |
|------|-----------|----------|------|
| eval-54-bike-share-fee | known-issue-marker-on-a-row | ❌ | ✅ |
| eval-54-bike-share-fee | known-issue-marker-has-a-reason | ❌ | ✅ |
| eval-54-bike-share-fee | tabletest-junit-at-least | ❌ | ✅ |
| eval-54-bike-share-fee | faulty-row-states-the-right-fee | ❌ | ✅ |
| eval-54-bike-share-fee | known-issue-stays-out-of-the-code | ❌ | ✅ |

No load-bearing assertions found — variant matches official on all comparable assertions.

