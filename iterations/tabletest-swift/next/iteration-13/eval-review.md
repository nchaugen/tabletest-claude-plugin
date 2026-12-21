# Eval Review — tabletest-swift variant=next, Iteration 13

**Model:** sonnet (claude-sonnet-5-5) · **Grading:** claude-sonnet-5-5 · **Date:** 2026-12-21 · **Evals:** 3

## Summary

30/31 (96.8%) · 822572 tokens · 133.2s · $0.9741

_Cost figures are Claude Code list-price estimates; actual billing may differ (e.g. promotional pricing). Timed-out evals score 0 with unrecorded token usage._

> ⚠️ **2 assertion verdicts moved** vs official (iterations 26, 25, 24, 23, 22, 21, 20, 19, 18, 17, 16, 15, 14, 13, 12, 11, 10, 9, 8, 7, 6, 5, 4, 3, 2, 1 merged). These are deltas, not attributions: read each eval's `outputs/` and `narration.md` before explaining any of them, and do not start the next iteration until every entry in `analysis-todo.md` has a cause.

## Delta vs Iteration 12

**Not comparable (2) — excluded from the deltas above:**
- ⚠️ eval-36-bowling-lanes-convert: fingerprint differs from iteration 12; re-baseline to compare
- ⚠️ eval-41-hotel-cancellation-routing: fingerprint differs from iteration 12; re-baseline to compare

## Resource Comparison vs Iteration 12

| Eval | Pass Rate | Prev | Tokens | Prev | Time(s) | Prev |
|------|-----------|------|--------|------|---------|------|
| eval-36-bowling-lanes-convert | 10/11 | 9/11 | 235962 | 173828 | 41.1 | 38.0 |
| eval-41-hotel-cancellation-routing | 9/9 | 8/9 | 299872 | 475565 | 43.2 | 64.6 |
| eval-45-train-delay-notice | 11/11 | 11/11 | 286738 | 221478 | 48.8 | 40.1 |

## Per-Eval Results

### ⚠️ Eval eval-36-bowling-lanes-convert

**10/11** · 235962 tokens · 41136ms

- ✅ **has-tabletest-annotation**: Output contains a @TableTest attribute
- ✅ **tabletest-function-in-a-type**: Every @TableTest function is declared inside a type (a struct, class, enum or an extension of one), not at file scope.
- ✅ **no-if-switch-in-method**: Test function body contains no if, guard or switch statement and no ternary
- ✅ **scenario-column-present**: Table has a scenario/description column as the leftmost column
- ✅ **has-question-mark-column**: Table has at least one column name ending with '?' (e.g. 'Price?')
- ❌ **price-tests-become-one-table**: The five price tests become one @TableTest with exactly five rows, one per original test, each keeping that test's lane, hours, membership and price (standard 2 h → 60, deluxe 2 h → 90, kids 1 h → 20, standard 5 h → 90, deluxe 2 h as a member → 72). FAILS when a row is added or dropped, when a value changes, or when the five original price tests are kept beside the table.
  > Table has six rows, adding "Last charged hour | standard | 3" and "{4, 5}" replacing the 5 h row
- ✅ **rejection-stays-its-own-test**: The zero-hours case is its own table, apart from the price table. The table has a column for the rejection that holds noHours on the rejected row, and an accepted row with that column blank. FAILS when the case becomes a row of the price table with an optional, sentinel or error-text price, when it stays a plain @Test, when its table has rejected rows only, or when it is deleted.
- ✅ **lane-converts-on-the-app-type**: The lane cell converts because the app's Lane enum gained a one-word conformance in Sources/ (CaseIterable, Codable, Decodable, or String raw values). FAILS when the test target turns a word into a Lane itself: a String column mapped by a switch or a dictionary, a test-local copy of the enum, or a TableTextDecodable / TableValueDecodable that lists the cases by hand.
- ✅ **no-decoder-in-app-code**: No init(from:) is written into the app code under Sources/.
- ✅ **compiles**: swift build --build-tests succeeds against the package scaffolding
- ✅ **tests-pass**: The converted tests pass when run against LanePrice

### ✅ Eval eval-41-hotel-cancellation-routing

**9/9** · 299872 tokens · 43249ms

- ✅ **has-tabletest-annotation**: Output contains a @TableTest attribute — in a Swift package that already depends on TableTest, the table-driven request is answered with @TableTest.
- ✅ **fee-cases-are-table-rows**: The fee cases are the rows of a @TableTest. FAILS when they are supplied with @Test(arguments:), a loop, or one test function per case, also when a @TableTest exists elsewhere in the answer.
- ✅ **tabletest-function-in-a-type**: Every @TableTest function is declared inside a type (a struct, class, enum or an extension of one), not at file scope.
- ✅ **no-if-switch-in-method**: Test function body contains no if, guard or switch statement and no ternary
- ✅ **has-question-mark-column**: Table has at least one column name ending with '?' (e.g. 'Fee?')
- ✅ **full-tier-enumeration**: Every fee tier is represented (free, 50%, 80%, full value) and every boundary is tested from both sides: 30 days (free) vs 29 days (50%), 7 days (50%) vs 6 days (80%), 1 day (80%) vs 0 days (full value). Middle-tier boundaries (7/6 and 1/0) must not be skipped in favour of only the outer edges.
- ✅ **exception-case-separated**: The started-stay case is its own table, apart from the fee table. The table has a column for the rejection that holds stayAlreadyStarted on the rejected row, and an accepted row (a cancellation on the day of check-in or before) with that column blank. FAILS when the case is mixed into the fee table via sentinel values, optional fees or branching in the body, when it is a plain @Test, or when its table has rejected rows only.
- ✅ **concrete-domain-values**: Row values are concrete domain values (days like 29, fees like 100 for a 200-euro booking) — not abstract placeholders, computed expressions like bookingValue / 2, or symbolic constants that hide the actual numbers from the reader.
- ✅ **compiles**: swift build --build-tests succeeds against the package scaffolding

### ✅ Eval eval-45-train-delay-notice

**11/11** · 286738 tokens · 48772ms

- ✅ **has-tabletest-annotation**: Output contains a @TableTest attribute
- ✅ **tabletest-function-in-a-type**: Every @TableTest function is declared inside a type (a struct, class, enum or an extension of one), not at file scope.
- ✅ **no-if-switch-in-method**: Test function body contains no if, guard or switch statement and no ternary
- ✅ **no-default-in-test-function**: No @TableTest function body defaults a value with ??, or calls .map, .flatMap or .compactMap on one of its parameters.
- ✅ **has-question-mark-column**: Table has at least one column name ending with '?' (e.g. 'Text?')
- ✅ **rules-tested-on-the-decision**: A @TableTest calls DelayNotice.notice(for:), the function that decides the notice, and its rows hold both sides of the 5-minute and the 60-minute line (4 and 5, 59 and 60). FAILS when the boundaries are tested only through the text of the notice.
- ✅ **no-long-text-cell**: No cell of a @TableTest table is longer than 100 characters. The table holds the decision as data, and a sentence is asserted outside the table. FAILS on a single long cell, since one long cell makes the whole table wide.
- ✅ **constant-text-not-restated**: Outside the @TableTest tables, the tests hold at most one string literal longer than 100 characters. A person reads the wording, so a copy of a constant sentence only checks that the two copies agree. One sentence can be the wiring check. FAILS on a test for each sentence.
- ✅ **no-decoder-in-app-code**: No init(from:) is written into the app code under Sources/.
- ✅ **compiles**: swift build --build-tests succeeds against the package scaffolding
- ✅ **tests-pass**: The tests pass when run against DelayNotice

## Variant vs Official (iterations 26, 25, 24, 23, 22, 21, 20, 19, 18, 17, 16, 15, 14, 13, 12, 11, 10, 9, 8, 7, 6, 5, 4, 3, 2, 1 merged)

### Per-Eval Resource Comparison

| Eval | Pass (off) | Pass (var) | Tokens (off) | Tokens (var) | Tok Δ | Cost (off) | Cost (var) | Cost Δ | Time (off) | Time (var) | Time Δ |
|------|------------|------------|--------------|--------------|-------|------------|------------|--------|------------|------------|--------|
| eval-36-bowling-lanes-convert | 9/11 | 10/11 | 170178 | 235962 | +39% | $0.2394 | $0.3041 | +27% | 31.1s | 41.1s | +32% |
| eval-41-hotel-cancellation-routing | 8/9 | 9/9 | 296711 | 299872 | +1% | $0.3693 | $0.3798 | +3% | 42.9s | 43.2s | +1% |
| eval-45-train-delay-notice | 11/11 | 11/11 | 327730 | 286738 | -13% | $0.2981 | $0.2902 | -3% | 53.3s | 48.8s | -9% |
| **Totals (3 comparable)** | **28/31** | **30/31** | **794619** | **822572** | **+4%** | **$0.9068** | **$0.9741** | **+7%** | **127.3s** | **133.2s** | **+5%** |

**Comparable summary (3 evals in both):**

| Source | Pass Rate | Tokens | Cost | Time |
|--------|-----------|--------|------|------|
| next (iter 13) | 30/31 (96.8%) | 822572 | $0.9741 | 133.2s |
| official | 28/31 (90.3%) | 794619 | $0.9068 | 127.3s |
| **Δ** | | **+4%** | **+7%** | **+5%** |

### Per-Assertion Comparison

| Eval | Assertion | official | next |
|------|-----------|----------|------|
| eval-36-bowling-lanes-convert | rejection-stays-its-own-test | ❌ | ✅ |
| eval-41-hotel-cancellation-routing | exception-case-separated | ❌ | ✅ |

No load-bearing assertions found — variant matches official on all comparable assertions.

