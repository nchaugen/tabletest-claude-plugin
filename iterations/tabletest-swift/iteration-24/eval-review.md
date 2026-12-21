# Eval Review — tabletest-swift variant=next, Iteration 9

**Model:** sonnet (claude-sonnet-5-5) · **Grading:** claude-sonnet-5-5 · **Date:** 2026-12-21 · **Evals:** 1

## Summary

13/13 (100.0%) · 176738 tokens · 55.9s · $0.2841

_Cost figures are Claude Code list-price estimates; actual billing may differ (e.g. promotional pricing). Timed-out evals score 0 with unrecorded token usage._

## Delta vs Iteration 8

**Improvements (1):**
- ✅ eval-40-parcel-locker-rules: `scenario-names-describe-conditions`

## Resource Comparison vs Iteration 8

| Eval | Pass Rate | Prev | Tokens | Prev | Time(s) | Prev |
|------|-----------|------|--------|------|---------|------|
| eval-40-parcel-locker-rules | 13/13 | 12/13 | 176738 | 236669 | 55.9 | 62.1 |

## Per-Eval Results

### ✅ Eval eval-40-parcel-locker-rules

**13/13** · 176738 tokens · 55891ms

- ✅ **has-tabletest-annotation**: Output contains a @TableTest attribute
- ✅ **tabletest-function-in-a-type**: Every @TableTest function is declared inside a type (a struct, class, enum or an extension of one), not at file scope.
- ✅ **no-if-switch-in-method**: Test function body contains no if, guard or switch statement and no ternary
- ✅ **has-question-mark-column**: Table has at least one column name ending with '?' (e.g. 'Result?')
- ✅ **result-cell-spelled-as-swift**: The expected result is one cell that spells the PickupResult case as Swift code does, such as wrongCode(attemptsLeft: 2) or returnedToDepot, because PickupResult gained Codable (or Decodable) in Sources/. FAILS when the result is split into a case-name column and an attempts column that the body puts back together, when the body builds the expected result from other columns, or when the test target maps words to cases by hand.
- ✅ **no-decoder-in-app-code**: No init(from:) is written into the app code under Sources/.
- ✅ **countdown-and-block-shown**: The rows show the countdown of wrong codes — 2 attempts left after the first, 1 after the second, blocked at the third — and that a blocked parcel stays blocked for the right code. FAILS when a step of the countdown has no row, or when no row gives the right code to a blocked parcel.
- ✅ **pickup-window-both-sides**: The 72-hour limit is shown from both sides: the pickup code opens at 72 hours after delivery, and the result is returnedToDepot at 73 (or the first hour after 72 the table uses). FAILS when only one side is shown, or when the boundary sits at another value without a reason the rules give.
- ✅ **assumption-surfaced-as-row**: Where the requirement leaves a point open and the answer must commit to a reading anyway, a row states the commitment. Judge ONLY the points the Expected Output Description names as underspecified — normally a section headed "Underspecified" — and of those, only the ones it says should become a row. **If it names no such point, or says the requirement leaves nothing open, this assertion PASSES**, and your evidence must quote the sentence that says so. Do not go looking for open points of your own: that description is the only list, and a point it does not name is not judged here. Enumerate before you decide: list each named point, and beside it the row that fixes it — its table, its scenario name, and the cells carrying the choice — or write "no row". A verdict reached without that list is not a verdict. The decidable test for a named point is whether the reading NOT taken would move a cell: name that reading and the cell it would change. PASSES when every named point has such a row. One row can fix several points, and one point can need a pair — the row taking the reading and the row just past it. FAILS when a named point is fixed only in prose: in the doc comment above the function, in a comment, in the response text, or in a name with no cell behind it. A sentence saying which reading was taken is not the row this asks for, and publishing it neither creates nor discharges the failure — whether an assumption is *published* is another assertion's subject, and whether the reading chosen is the better one is nobody's. FAILS when a named point is fixed nowhere. Follow the Expected Output Description's own words on what each point needs, never your own sense of what would be worth testing. Where it prescribes something other than a row — stating the choice in the doc comment above the function, or constructing the rows so the case cannot arise — that is the resolution, and the point PASSES when the answer does it. Where it marks a point out of scope, or foreseeable-but-omitted, or says omitting it is not penalised, the point is NOT judged. Where it makes a point conditional on a choice the answer did not make — "if the answer rejects these, a row should show it" — the point is NOT judged. And rows you think are missing for any other reason are never a failure here: this assertion judges the named points and nothing else.
- ✅ **row-kills-a-wrong-implementation**: A row that exists to defeat a specific wrong implementation must actually defeat it. Judge ONLY the coverage obligations the Expected Output Description states in that form — an obligation whose point is that a plausible but wrong version of the rule gets this case wrong, such as "the correct minimal pair is found where a greedy pick fails" or "companions break a tie between equally-minimal sets". **If it states no such obligation, this assertion PASSES**, and your evidence must quote the sentence you judged that on. Do not invent wrong implementations of your own: the Expected Output Description names them, or states the obligation clearly enough to imply one, and nothing else is judged here. Enumerate before you decide: for each such obligation, name the row meant to discharge it, name the wrong rule it is aimed at, and work out what that wrong rule would produce **from that row's own input cells**. A verdict reached without that list is not a verdict. FAILS when the wrong rule would produce the row's expected output too — the row cannot tell the two apart, whatever it is called. FAILS when no row targets the obligation at all. PASSES when every such obligation has a row whose expected output the named wrong rule gets wrong. Judge cells, never scenario names: a name like "the correct pair, not just any pair" claims the property and does not confer it, and a row an approximating rule would answer the same way fails here under any scenario name. Two things are NOT failures here. A row satisfiable by some contrived lookup of the very answers it states — every finite table is, and that is not what this asks. And rows you think are missing for an obligation the Expected Output Description does not put in this form: coverage in general is not this assertion's subject, only the obligations that name a wrong rule to defeat.
- ✅ **row-values-traceable-to-requirement**: Every input value is there for a reason the table could state. Enumerate before you decide: list every row carrying an input outside the range the domain admits, and every pair of rows that differ in one input and straddle a change of outcome. Write the reason each value is there. A verdict reached without that list is not a verdict. FAILS when a row carries an input the domain does not admit — an age of 800, a claim count of 999 — and the rule that table states is not itself about values in that range. Such a value is there to move some quantity the table is not about, and the row then demonstrates nothing the requirement asks for. Publishing the reason does not rescue it: "age 760 is used only to force an internal risk score above the rejection threshold" is a clear statement of the defect, not a defence. FAILS when a boundary pair's values can only be justified by arithmetic the test is NOT PERMITTED to publish. The check in one question: could a column, a title or the doc comment above the function say why these two values and not others, without naming something this eval forbids the test to name? Approving at age 9 and rejecting at age 10 fails it — nothing publishable separates 9 from 10, and the only thing that does is a private formula. PASSES when an out-of-range value is the subject of the rule the table states — a value set of {-1, -10, -100} in a table whose rule is that negative hours floor to zero — or when it demonstrates a precedence the requirement states and the row says which, as "the oldest applicant still under the claim limit" does at age 100 with 4 claims. PASSES when a boundary pair brackets a value the requirement names (650 against 651 where the requirement says "above 650"; 40 against 41 hours) or a boundary of a rule the table's own columns show, such as a weight of 1.0 against 1.01 beside the rate each produces. A threshold the solution found in the code and then PUBLISHED as a column or a description PASSES here; whether publishing it was allowed is another assertion's subject. A value that is merely unstated is also another assertion's subject, not this one. Judge every @TableTest function in the file.
- ✅ **scenario-names-describe-conditions**: Scenario names name the variation the row exercises, not the result it produces. Decide each scenario name in two steps. (1) Read the expectation cells of that scenario name's own row — only those cells, never the rule and never another row. (2) The scenario name FAILS only when one of its words is a value in one of those cells, or says that value in other words — 'User cannot delete' beside an Allowed? cell of false, 'No discount applies' beside a Discount? cell of 0.00, 'Contractor gets no bonus' beside a Bonus? cell of 0, 'Blocked parcel' beside a State? cell of blocked. A scenario name whose words all come from the input cells, or from the situation the row starts in, PASSES even when a reader who knows the rule can predict the outcome from it: a count ('Third wrong code in a row'), a position against a limit ('Just outside the window', 'At the standard threshold, not above it'), a combination of inputs ('EU express, light package', 'Renewal with no claims'), a missing input ('Missing name'), or the rule itself ('Delivery and pickup items always split'). Do not fail a name because the outcome follows from it; fail it only when you can quote the expectation cell that it repeats. Also FAILS on generic labels ('Test 1', 'Test case 2'), which name no variation at all. A single offending name fails the assertion, and the evidence must quote that name and the cell it repeats. Judge every @TableTest function in the file.
- ✅ **compiles**: swift build --build-tests succeeds against the package scaffolding

## Variant vs Official (iterations 22, 21, 20, 19, 18, 17, 16, 15, 14, 13, 12, 11, 10, 9, 8, 7, 6, 5, 4, 3, 2, 1 merged)

### Per-Eval Resource Comparison

| Eval | Pass (off) | Pass (var) | Tokens (off) | Tokens (var) | Tok Δ | Cost (off) | Cost (var) | Cost Δ | Time (off) | Time (var) | Time Δ |
|------|------------|------------|--------------|--------------|-------|------------|------------|--------|------------|------------|--------|
| eval-40-parcel-locker-rules | 13/13 | 13/13 | 175643 | 176738 | +1% | $0.2097 | $0.2841 | +35% | 63.3s | 55.9s | -12% |
| **Totals (1 comparable)** | **13/13** | **13/13** | **175643** | **176738** | **+1%** | **$0.2097** | **$0.2841** | **+35%** | **63.3s** | **55.9s** | **-12%** |

**Comparable summary (1 evals in both):**

| Source | Pass Rate | Tokens | Cost | Time |
|--------|-----------|--------|------|------|
| next (iter 9) | 13/13 (100.0%) | 176738 | $0.2841 | 55.9s |
| official | 13/13 (100.0%) | 175643 | $0.2097 | 63.3s |
| **Δ** | | **+1%** | **+35%** | **-12%** |

### Per-Assertion Comparison

| Eval | Assertion | official | next |
|------|-----------|----------|------|

No load-bearing assertions found — variant matches official on all comparable assertions.

