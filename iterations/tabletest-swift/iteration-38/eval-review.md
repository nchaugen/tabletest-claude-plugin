# Eval Review — tabletest-swift, Iteration 38

**Model:** sonnet (claude-sonnet-5-5) · **Grading:** claude-sonnet-5-5 · **Date:** 2026-12-28 · **Evals:** 2

## Summary

22/22 (100.0%) · 419949 tokens · 91.9s · $0.5419

_Cost figures are Claude Code list-price estimates; actual billing may differ (e.g. promotional pricing). Timed-out evals score 0 with unrecorded token usage._

> ⛔ **Void comparison — none of the 2 evals could be compared** vs iteration 37. Every delta below is computed over nothing; an absence of movement here is not evidence that nothing moved. See `analysis-todo.md`.

## Delta vs Iteration 37

**Not comparable (2) — excluded from the deltas above:**
- ⚠️ eval-41-hotel-cancellation-routing: iteration 37 did not run this eval; nothing to compare against
- ⚠️ eval-55-hotel-cancellation-new-dependency: iteration 37 did not run this eval; nothing to compare against

## Resource Comparison vs Iteration 37

| Eval | Pass Rate | Prev | Tokens | Prev | Time(s) | Prev |
|------|-----------|------|--------|------|---------|------|
| eval-41-hotel-cancellation-routing | 9/9 | — | 239445 | — | 37.0 | — |
| eval-55-hotel-cancellation-new-dependency | 13/13 | — | 180504 | — | 54.9 | — |

## Per-Eval Results

### ✅ Eval eval-41-hotel-cancellation-routing

**9/9** · 239445 tokens · 36981ms

- ✅ **has-tabletest-annotation**: Output contains a @TableTest attribute — in a Swift package that already depends on TableTest, the table-driven request is answered with @TableTest.
- ✅ **fee-cases-are-table-rows**: The fee cases are the rows of a @TableTest. FAILS when they are supplied with @Test(arguments:), a loop, or one test function per case, also when a @TableTest exists elsewhere in the answer.
- ✅ **tabletest-function-in-a-type**: Every @TableTest function is declared inside a type (a struct, class, enum or an extension of one), not at file scope.
- ✅ **no-if-switch-in-method**: Test function body contains no if, guard or switch statement and no ternary
- ✅ **has-question-mark-column**: Table has at least one column name ending with '?' (e.g. 'Fee?')
- ✅ **full-tier-enumeration**: Every fee tier is represented (free, 50%, 80%, full value) and every boundary is tested from both sides: 30 days (free) vs 29 days (50%), 7 days (50%) vs 6 days (80%), 1 day (80%) vs 0 days (full value). Middle-tier boundaries (7/6 and 1/0) must not be skipped in favour of only the outer edges.
- ✅ **exception-case-separated**: The started-stay case is its own table, apart from the fee table. The table has a column for the rejection that holds stayAlreadyStarted on the rejected row, and an accepted row (a cancellation on the day of check-in or before) with that column blank. FAILS when the case is mixed into the fee table via sentinel values, optional fees or branching in the body, when it is a plain @Test, or when its table has rejected rows only.
- ✅ **concrete-domain-values**: Row values are concrete domain values (days like 29, fees like 100 for a 200-euro booking) — not abstract placeholders, computed expressions like bookingValue / 2, or symbolic constants that hide the actual numbers from the reader.
- ✅ **compiles**: swift build --build-tests succeeds against the package scaffolding

### ✅ Eval eval-55-hotel-cancellation-new-dependency

**13/13** · 180504 tokens · 54941ms

- ✅ **has-tabletest-annotation**: Output contains a @TableTest attribute — in a Swift package without TableTest, the table-driven request is answered with @TableTest.
- ✅ **fee-cases-are-table-rows**: The fee cases are the rows of a @TableTest. FAILS when they are supplied with @Test(arguments:), a loop, or one test function per case, also when a @TableTest exists elsewhere in the answer.
- ✅ **tabletest-function-in-a-type**: Every @TableTest function is declared inside a type (a struct, class, enum or an extension of one), not at file scope.
- ✅ **no-if-switch-in-method**: Test function body contains no if, guard or switch statement and no ternary
- ✅ **has-question-mark-column**: Table has at least one column name ending with '?' (e.g. 'Fee?')
- ✅ **full-tier-enumeration**: Every fee tier is represented (free, 50%, 80%, full value) and every boundary is tested from both sides: 30 days (free) vs 29 days (50%), 7 days (50%) vs 6 days (80%), 1 day (80%) vs 0 days (full value). Middle-tier boundaries (7/6 and 1/0) must not be skipped in favour of only the outer edges.
- ✅ **exception-case-separated**: The started-stay case is its own table, apart from the fee table. The table has a column for the rejection that holds stayAlreadyStarted on the rejected row, and an accepted row (a cancellation on the day of check-in or before) with that column blank. FAILS when the case is mixed into the fee table via sentinel values, optional fees or branching in the body, when it is a plain @Test, or when its table has rejected rows only.
- ✅ **concrete-domain-values**: Row values are concrete domain values (days like 29, fees like 100 for a 200-euro booking) — not abstract placeholders, computed expressions like bookingValue / 2, or symbolic constants that hide the actual numbers from the reader.
- ✅ **tabletest-on-test-target-only**: Package.swift has the tabletest-swift package from 0.5.0 or later, a test target depends on its TableTest product, and no target that ships does.
- ✅ **package-manifest-otherwise-unchanged**: Package.swift keeps its tools version (6.0) and gets no platforms entry: a test target builds without either change, and both reach every client of the package.
- ✅ **answer-names-the-new-dependency**: The answer tells the user that it added TableTest (tabletest-swift) to the package as a new dependency, and that it is for the tests only (the test target). FAILS when the answer uses @TableTest and does not say that a dependency was added.
- ✅ **answer-names-the-macro-trust**: The answer tells the user that Xcode asks them to trust the TableTest macro (TableTestMacros, Trust & Enable). FAILS when the answer adds TableTest and does not mention that question.
- ✅ **compiles**: swift build --build-tests succeeds against the package scaffolding

