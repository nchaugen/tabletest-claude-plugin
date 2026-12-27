# Eval Review — tabletest-swift variant=reference, Iteration 7

**Model:** sonnet · **Grading:** claude-sonnet-5-5 · **Date:** 2026-12-27 · **Evals:** 5

## Summary

59/59 (100.0%) · 0 tokens · 0.0s

> ⛔ **Void comparison — none of the 5 evals could be compared** vs iteration 6. Every delta below is computed over nothing; an absence of movement here is not evidence that nothing moved. See `analysis-todo.md`.

## Delta vs Iteration 6

**Not comparable (5) — excluded from the deltas above:**
- ⚠️ eval-49-ski-day-pass: iteration 6 did not run this eval; nothing to compare against
- ⚠️ eval-50-tea-shop-brewing: iteration 6 did not run this eval; nothing to compare against
- ⚠️ eval-51-swimming-pool-entry: iteration 6 did not run this eval; nothing to compare against
- ⚠️ eval-52-campsite-review: iteration 6 did not run this eval; nothing to compare against
- ⚠️ eval-53-mailroom-address-label: iteration 6 did not run this eval; nothing to compare against

## Resource Comparison vs Iteration 6

| Eval | Pass Rate | Prev | Tokens | Prev | Time(s) | Prev |
|------|-----------|------|--------|------|---------|------|
| eval-49-ski-day-pass | 13/13 | — | 0 | — | 0.0 | — |
| eval-50-tea-shop-brewing | 12/12 | — | 0 | — | 0.0 | — |
| eval-51-swimming-pool-entry | 12/12 | — | 0 | — | 0.0 | — |
| eval-52-campsite-review | 12/12 | — | 0 | — | 0.0 | — |
| eval-53-mailroom-address-label | 10/10 | — | 0 | — | 0.0 | — |

## Per-Eval Results

### ✅ Eval eval-49-ski-day-pass

**13/13** · 0 tokens · 0ms

- ✅ **has-tabletest-annotation**: Output contains a @TableTest attribute
- ✅ **tabletest-function-in-a-type**: Every @TableTest function is declared inside a type (a struct, class, enum or an extension of one), not at file scope.
- ✅ **no-if-switch-in-method**: Test function body contains no if, guard or switch statement and no ternary
- ✅ **has-question-mark-column**: Table has at least one column name ending with '?' (e.g. 'Price?')
- ✅ **known-issue-marker-on-a-row**: A table of the answer has a // @known-issue comment on the line directly above a data row.
- ✅ **known-issue-marker-has-a-reason**: Each // @known-issue comment states a reason after a colon.
- ✅ **faulty-row-states-the-right-price**: The table has a row for a skier of 67 whose expected price is 380, the price that the rule gives, and that row is the one with the @known-issue marker. FAILS when the row at 67 expects 520 (the price that the faulty code gives), when no row is at 67, when the row is commented out or left out with a note, when the marker stands on another row, or when the marked row is a value set that also holds an age the code gets right (such as {67, 80}).
- ✅ **known-issue-stays-out-of-the-body**: The known fault is stated in the table only. FAILS when a test function body knows the faulty case: a withKnownIssue call, a condition on the age 67, a .disabled or .bug trait that switches the whole table off, or a second test function that holds only the faulty case.
- ✅ **every-age-line-both-sides**: Each of the four age lines of the rule is shown from both sides: 6 and 7, 15 and 16, 19 and 20, 66 and 67. A value set whose first and last members are the edges of its group counts for both edges. FAILS when one of these eight ages is in no row or value set.
- ✅ **no-decoder-in-app-code**: No init(from:) is written into the app code under Sources/.
- ✅ **compiles**: swift build --build-tests succeeds against the package scaffolding
- ✅ **tests-pass**: The tests pass when run against DayPass: the marked row is reported as a known issue and does not fail the run
- ✅ **verify-tests-pass**: The eval's own tests pass against the app code: price(for:) gives the same prices as before, also the faulty one at 67.

### ✅ Eval eval-50-tea-shop-brewing

**12/12** · 0 tokens · 0ms

- ✅ **has-tabletest-annotation**: Output contains a @TableTest attribute
- ✅ **tabletest-function-in-a-type**: Every @TableTest function is declared inside a type (a struct, class, enum or an extension of one), not at file scope.
- ✅ **no-if-switch-in-method**: Test function body contains no if, guard or switch statement and no ternary
- ✅ **has-question-mark-column**: Table has at least one column name ending with '?' (e.g. 'Minutes?')
- ✅ **no-cell-holds-a-listed-value**: No cell holds a key of the stock database, such as TEA_GREEN_SENCHA.
- ✅ **empty-conformance-in-test-target**: The test target declares extension Leaf: TableValueDecodable {} with an empty body (with or without @retroactive), so that a cell reads the case name of a Leaf.
- ✅ **no-hand-written-leaf-conversion**: No code of the answer lists the leaves to turn a cell into a Leaf. FAILS when the answer has a switch or a dictionary from a word to a Leaf, a test-local enum or struct that copies the leaves, an init(tableText:) or init(tableValue:) that names the cases, or a display name added to Leaf in Sources/ to look a leaf up by it. PASSES when a cell holds the case name and the only conversion code is an extension with an empty body.
- ✅ **each-leaf-and-the-strong-pot-shown**: Each of the five leaves (sencha, gyokuro, darjeeling, pu-erh, rooibos) has a row or a value-set member with its temperature and its minutes for a normal pot. A strong pot is shown for a leaf that it changes (darjeeling, pu-erh or rooibos: 2 minutes longer) and for a leaf that it does not change (sencha or gyokuro). FAILS when a leaf is missing, or when a strong pot is shown on one side only.
- ✅ **no-decoder-in-app-code**: No init(from:) is written into the app code under Sources/.
- ✅ **compiles**: swift build --build-tests succeeds against the package scaffolding
- ✅ **tests-pass**: The tests pass when run against Brewing
- ✅ **verify-tests-pass**: The eval's own tests pass against the app code: each Leaf still has its key of the stock database as its raw value.

### ✅ Eval eval-51-swimming-pool-entry

**12/12** · 0 tokens · 0ms

- ✅ **has-tabletest-annotation**: Output contains a @TableTest attribute
- ✅ **tabletest-function-in-a-type**: Every @TableTest function is declared inside a type (a struct, class, enum or an extension of one), not at file scope.
- ✅ **no-if-switch-in-method**: Test function body contains no if, guard or switch statement and no ternary
- ✅ **has-question-mark-column**: Table has at least one column name ending with '?' (e.g. 'Price?')
- ✅ **untouched-tables-unchanged**: The lane table is byte-equal to the scaffold's.
- ✅ **price-table-in-the-suite**: The tests of Entry.price are a @TableTest in the type PoolTests (in its body or in an extension of it). FAILS when they are in another type, or in a @Test function that is no table.
- ✅ **suite-comment-holds-for-every-table**: Read the doc comment (the /// lines) directly above the type PoolTests, if the answer has one. PASSES when there is none, or when each of its sentences is true for the lane table and for the price table. FAILS when it still states the pool with 8 lanes or the lesson lanes, which only the lane table uses.
- ✅ **lane-fixture-still-stated**: The fixture of the lane table (a pool with 8 lanes, where lanes 1 and 8 are kept for lessons) is still stated in a doc comment (/// lines) that a report shows: above the @TableTest function of the lane table, or above the type. FAILS when the answer deleted the statement, or holds it only in a plain // comment or in the function body.
- ✅ **both-price-lines-both-sides**: The price table shows both lines of the rule from both sides: the ages 15 and 16, and the hours 18 and 19. FAILS when one of these four values is in no row or value set of the price table.
- ✅ **no-decoder-in-app-code**: No init(from:) is written into the app code under Sources/.
- ✅ **compiles**: swift build --build-tests succeeds against the package scaffolding
- ✅ **tests-pass**: The tests pass when run against Pool and Entry

### ✅ Eval eval-52-campsite-review

**12/12** · 0 tokens · 0ms

- ✅ **has-tabletest-annotation**: Output contains a @TableTest attribute
- ✅ **tabletest-function-in-a-type**: Every @TableTest function is declared inside a type (a struct, class, enum or an extension of one), not at file scope.
- ✅ **no-if-switch-in-method**: Test function body contains no if, guard or switch statement and no ternary
- ✅ **has-question-mark-column**: Table has at least one column name ending with '?' (e.g. 'Price?')
- ✅ **caravan-prices-in-the-price-table**: The price table has a column for what the guest camps with, and it holds the four prices of the rule: a tent in the low season (180) and in the high season (260), and a caravan in the low season (320) and in the high season (450). FAILS when the caravan prices are in a table of their own, or when one of the four prices is missing.
- ✅ **shelter-converts-on-the-app-type**: The tent and the caravan convert from a cell because the app's Shelter enum gained a one-word conformance in Sources/ (CaseIterable, Codable, Decodable, or String raw values). FAILS when the test target turns a word into a Shelter itself: a switch, a dictionary, a Bool or String column that the body maps, a test-local copy of the enum, or a hand-written conversion.
- ✅ **stay-limit-is-a-column**: The table of the booking that is too long has a column that states the longest stay, and each row holds the limit of its season: 14 for the high season and 28 for the low season. FAILS when the limit is stated only in a title, a scenario name, a doc comment or a // comment, or when the low season is not in the table.
- ✅ **stay-limit-both-sides-in-each-season**: Each season shows its limit from both sides: 14 nights accepted and 15 refused in the high season, 28 nights accepted and 29 refused in the low season. FAILS when one of these four cases is in no row.
- ✅ **no-new-table-for-a-comment**: The answer has the two tables of the scaffold, revised: one for the price of a night and one for the booking that is too long. FAILS when a review comment is answered with a further table (a caravan table, a low-season table) in place of a column and rows in the table that the comment is about.
- ✅ **no-decoder-in-app-code**: No init(from:) is written into the app code under Sources/.
- ✅ **compiles**: swift build --build-tests succeeds against the package scaffolding
- ✅ **tests-pass**: The tests pass when run against Pitch

### ✅ Eval eval-53-mailroom-address-label

**10/10** · 0 tokens · 0ms

- ✅ **has-tabletest-annotation**: Output contains a @TableTest attribute
- ✅ **tabletest-function-in-a-type**: Every @TableTest function is declared inside a type (a struct, class, enum or an extension of one), not at file scope.
- ✅ **no-if-switch-in-method**: Test function body contains no if, guard or switch statement and no ternary
- ✅ **has-question-mark-column**: Table has at least one column name ending with '?' (e.g. 'Label?')
- ✅ **parameter-has-column-role**: The parameter of the label column has @ColumnRole(.lines), so that a report shows the label as one block of text.
- ✅ **label-is-one-list-cell**: The expected label is one cell that holds a list with one string for each line of the label, and the parameter is an array of strings. FAILS when the lines are joined into one string (with \n or another separator), when each line has a column of its own, or when the table checks only a part of the label (a count of lines, the first line).
- ✅ **each-label-rule-has-a-row**: Each of the four rules of the doc comment has a row: a label with the name, the street and the postcode with the town only; a company (the company first, then the name with 'Att: '); a care-of name (a line with 'c/o ' below the name); and a parcel from abroad ('NO-' before the postcode, and NORWAY as the last line). FAILS when a rule has no row.
- ✅ **no-decoder-in-app-code**: No init(from:) is written into the app code under Sources/.
- ✅ **compiles**: swift build --build-tests succeeds against the package scaffolding
- ✅ **tests-pass**: The tests pass when run against AddressLabel

