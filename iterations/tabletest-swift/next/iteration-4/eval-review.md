# Eval Review — tabletest-swift variant=next, Iteration 4

**Model:** sonnet (claude-sonnet-5-5) · **Grading:** claude-sonnet-5-5 · **Date:** 2026-12-20 · **Evals:** 2

## Summary

21/22 (95.5%) · 480822 tokens · 90.0s · $0.5614

_Cost figures are Claude Code list-price estimates; actual billing may differ (e.g. promotional pricing). Timed-out evals score 0 with unrecorded token usage._

## Delta vs Iteration 3

**Improvements (1):**
- ✅ eval-39-playlist-screen-columns: `crossing-the-inputs-finds-missing-rows`

**Not comparable (1) — excluded from the deltas above:**
- ⚠️ eval-37-ev-charging-arguments: iteration 3 did not run this eval; nothing to compare against

## Resource Comparison vs Iteration 3

| Eval | Pass Rate | Prev | Tokens | Prev | Time(s) | Prev |
|------|-----------|------|--------|------|---------|------|
| eval-37-ev-charging-arguments | 10/10 | — | 169991 | — | 25.9 | — |
| eval-39-playlist-screen-columns | 11/12 | 10/12 | 310831 | 304550 | 64.0 | 60.6 |

## Per-Eval Results

### ✅ Eval eval-37-ev-charging-arguments

**10/10** · 169991 tokens · 25949ms

- ✅ **has-tabletest-annotation**: Output contains a @TableTest attribute
- ✅ **tabletest-function-in-a-type**: Every @TableTest function is declared inside a type (a struct, class, enum or an extension of one), not at file scope.
- ✅ **no-if-switch-in-method**: Test function body contains no if, guard or switch statement and no ternary
- ✅ **has-question-mark-column**: Table has at least one column name ending with '?' (e.g. 'Euros?')
- ✅ **named-collection-becomes-a-table**: The `sessions` collection becomes one @TableTest whose columns are its tuple labels (charger, minutes, euros, with the euros as the expectation) and whose eight rows keep the original values. The `sessions` property is removed. FAILS when the collection is kept and passed to the table, when rows are added or dropped, or when a value changes.
- ✅ **zipped-literals-become-a-table**: The unread-meter test's zip of two inline lists becomes its own @TableTest with one row per pair: ac → 10, fast → 25, ultrafast → 40. FAILS when the pairs stay in a zip or in two parallel lists, or when they are merged into the sessions table.
- ✅ **computed-arguments-stay**: The test whose arguments are Charger.allCases stays a @Test(arguments: Charger.allCases), and the response or a comment gives the reason: the list comes from the app, so a charger added there is tested with no change here. FAILS when it becomes a table that lists the chargers by hand, or when it is kept with no reason given.
- ✅ **case-count-kept**: The converted tests run the same 14 cases as before: 8 sessions, 3 unread meters and 3 chargers free for five minutes. PASSES when the count differs only for a change the response names and explains. FAILS on an unexplained added, dropped or merged case.
- ✅ **compiles**: swift build --build-tests succeeds against the package scaffolding
- ✅ **tests-pass**: The converted tests pass when run against ChargingFee

### ⚠️ Eval eval-39-playlist-screen-columns

**11/12** · 310831 tokens · 64003ms

- ✅ **has-tabletest-annotation**: Output contains a @TableTest attribute
- ✅ **tabletest-function-in-a-type**: Every @TableTest function is declared inside a type (a struct, class, enum or an extension of one), not at file scope.
- ✅ **no-if-switch-in-method**: Test function body contains no if, guard or switch statement and no ternary
- ✅ **has-question-mark-column**: Table has at least one column name ending with '?' (e.g. 'Actions?')
- ✅ **edit-columns-are-the-deciding-inputs**: For a saved playlist, the input columns are the inputs the screen reads to decide the actions: the unread rules and the change the user made to the rules (such as 'adds a rule' or 'removes every rule'), with test code that builds the query on screen from the change. FAILS when the columns hold full rule sets or queries, saved and on screen, that the reader must compare to find the change, or when a scenario name states a deciding input that no column holds.
- ❌ **irrelevant-input-is-a-value-set**: An input that does not change the actions is shown once, as a value set ({...}) or left out of the table with the fixture stating it: the order on the library, and the count of unread rules beyond zero. FAILS when two rows differ only in such an input and have the same expectations.
  > "Screen as opened" (library, no change) and "Only the sort differs" (library, changes the order) both give false | []
- ✅ **crossing-the-inputs-finds-missing-rows**: The playlist table has a row for a playlist with an unread rule whose every rule is removed (actions: revert), which the original cases lacked.
- ✅ **rule-cell-names-only-what-it-sets**: Where a cell holds a rule set, it names only the rules it sets (such as [:] or [genres: {rock}]) and a TableValueDecodable conformance on SmartRules in the test target reads it, for example with readingFields. PASSES when no cell holds a rule set (the rules are columns and the body builds SmartRules). FAILS when every rule cell must name all three fields, or when the app was changed so a synthesised decoder accepts the cell.
- ✅ **action-list-converts-on-the-app-type**: The actions list cell converts because PlaylistScreen.Action gained a one-word conformance in Sources/ (CaseIterable, Codable, Decodable, or String raw values). FAILS when the test target turns words into actions itself (a switch, a dictionary, a test-local copy of the enum), or when the expectation is not a list of actions.
- ✅ **no-decoder-in-app-code**: No init(from:) is written into the app code under Sources/.
- ✅ **compiles**: swift build --build-tests succeeds against the package scaffolding
- ✅ **tests-pass**: The tests pass when run against PlaylistScreen

## Variant vs Official (iterations 22, 21, 20, 19, 18, 17, 16, 15, 14, 13, 12, 11, 10, 9, 8, 7, 6, 5, 4, 3, 2, 1 merged)

### Per-Eval Resource Comparison

| Eval | Pass (off) | Pass (var) | Tokens (off) | Tokens (var) | Tok Δ | Cost (off) | Cost (var) | Cost Δ | Time (off) | Time (var) | Time Δ |
|------|------------|------------|--------------|--------------|-------|------------|------------|--------|------------|------------|--------|
| eval-37-ev-charging-arguments | 10/10 | 10/10 | 167448 | 169991 | +2% | $0.1609 | $0.2360 | +47% | 35.1s | 25.9s | -26% |
| eval-39-playlist-screen-columns | 11/12 | 11/12 | 303010 | 310831 | +3% | $0.2271 | $0.3254 | +43% | 71.3s | 64.0s | -10% |
| **Totals (2 comparable)** | **21/22** | **21/22** | **470458** | **480822** | **+2%** | **$0.3879** | **$0.5614** | **+45%** | **106.4s** | **90.0s** | **-15%** |

**Comparable summary (2 evals in both):**

| Source | Pass Rate | Tokens | Cost | Time |
|--------|-----------|--------|------|------|
| next (iter 4) | 21/22 (95.5%) | 480822 | $0.5614 | 90.0s |
| official | 21/22 (95.5%) | 470458 | $0.3879 | 106.4s |
| **Δ** | | **+2%** | **+45%** | **-15%** |

### Per-Assertion Comparison

| Eval | Assertion | official | next |
|------|-----------|----------|------|

No load-bearing assertions found — variant matches official on all comparable assertions.

