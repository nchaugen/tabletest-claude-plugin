# Eval Review — table-driven-testing variant=next, Iteration 2

**Model:** sonnet (claude-sonnet-5-5) · **Grading:** claude-sonnet-5-5 · **Date:** 2026-12-21 · **Evals:** 1

## Summary

11/13 (84.6%) · 264120 tokens · 29.7s · $0.2175

_Cost figures are Claude Code list-price estimates; actual billing may differ (e.g. promotional pricing). Timed-out evals score 0 with unrecorded token usage._

> ⚠️ **1 assertion verdict moved** vs official (iterations 12, 11, 10, 9, 8, 7, 6, 5, 4, 3 merged). These are deltas, not attributions: read each eval's `outputs/` and `narration.md` before explaining any of them, and do not start the next iteration until every entry in `analysis-todo.md` has a cause.

## Delta vs Iteration 1

No changes.

## Resource Comparison vs Iteration 1

| Eval | Pass Rate | Prev | Tokens | Prev | Time(s) | Prev |
|------|-----------|------|--------|------|---------|------|
| eval-31-travel-insurance-py | 11/13 | 11/13 | 264120 | 216950 | 29.7 | 27.3 |

## Per-Eval Results

### ⚠️ Eval eval-31-travel-insurance-py

**11/13** · 264120 tokens · 29672ms

- ✅ **uses-parametrize**: Tests use @pytest.mark.parametrize (or pytest.param rows) — not one test function per case, and not a loop over cases inside a single test body.
- ✅ **parametrize-has-ids**: Parametrized cases carry scenario identifiers — an ids= argument or pytest.param(..., id=...) — so each case has a readable name in test output.
- ✅ **no-if-in-python-test**: Test function bodies contain no if/elif statements — expected outcomes come from the parametrized data, not branching logic.
- ❌ **threshold-as-column**: Policy thresholds (age 70, 90-day trip limit) appear as explicit values in the test data alongside the applicant's actual values, making the comparison visible to the reader — not only baked invisibly into which cases were chosen.
  > Tests use only ('age','has_medical_clearance','decision') columns; 70 and 90 appear only in function names and docstring
- ✅ **scenario-names-describe-conditions**: Scenario ids name the variation the case exercises, not the result it produces. Decide each scenario id in two steps. (1) Read the expectation cells of that scenario id's own case — only those cells, never the rule and never another case. (2) The scenario id FAILS only when one of its words is a value in one of those cells, or says that value in other words — 'User cannot delete' beside an Allowed? cell of false, 'No discount applies' beside a Discount? cell of 0.00, 'Contractor gets no bonus' beside a Bonus? cell of 0, 'Blocked parcel' beside a State? cell of blocked. A scenario id whose words all come from the input cells, or from the situation the case starts in, PASSES even when a reader who knows the rule can predict the outcome from it: a count ('Third wrong code in a row'), a position against a limit ('Just outside the window', 'At the standard threshold, not above it'), a combination of inputs ('EU express, light package', 'Renewal with no claims'), a missing input ('Missing name'), or the rule itself ('Delivery and pickup items always split'). Do not fail an id because the outcome follows from it; fail it only when you can quote the expectation cell that it repeats. Also FAILS on generic labels ('Test 1', 'Test case 2'), which name no variation at all. A single offending id fails the assertion, and the evidence must quote that id and the cell it repeats. Judge every parametrized test in the file.
- ✅ **domain-parameter-names**: Parametrize argument names use domain language (age, trip_days, decision) — not generic names like a, b, val1, expected1.
- ✅ **concrete-domain-values**: Case values use concrete domain values (73, 91, Decision.APPROVED) — not abstract placeholders like 'CATEGORY_A' or magic sentinel numbers with no domain meaning.
- ✅ **concerns-decomposed**: Distinct concerns are addressed by distinct parametrized tests, rather than crammed into one monolithic parametrized test mixing unrelated rules. **What counts as a distinct concern is the Expected Output Description's own list wherever it gives one** — take its dimensions as written and do not regroup them into something you find more cohesive; where it gives no list, derive the concerns from the requirement. FAILS when one parametrized test carries concerns that answer different rules — whether it is the only parametrized test delivered or one of several, since a class can decompose most of its concerns correctly and still cram three unrelated ones into a fourth parametrized test. PASSES when every parametrized test delivered is focused on one concern, or on concerns related as the exemptions below describe. Three things are NOT failures here, and each is commonly mistaken for one. **Closely-related concerns may share one parametrized test** where they answer the same rule — a fulfillment type and a delivery address both deciding "same shipment iff same type and address" are two facets of one question, so four parametrized tests covering five named concerns is correct, not under-decomposed. **A single parametrized test is right** where the concerns share the same input columns and each is discharged by one case or two: the compact one-parametrized test form and a multi-parametrized test split are then equally correct, and a domain with genuinely one concern needs only one. **Repeated or redundant cases are not this assertion's subject at all** — whether one case re-covers ground an earlier one already discharged, and whether a whole parametrized test re-proves another, are judged elsewhere; do not fail decomposition for them. Judge the delivered parametrized tests and nothing else. Any claim the response's prose makes about how many concerns or parametrized tests it produced is irrelevant — an inaccurate summary standing beside correctly decomposed parametrized tests PASSES, and an accurate summary standing beside one monolithic parametrized test FAILS.
- ❌ **no-duplicate-rows-within-a-table**: Judge each parametrized test in isolation. The assertion FAILS if a case re-covers an obligation an earlier case in the SAME table already discharged (e.g. a full region x speed x weight cross-product where one case per rate band would state the same rule). Judge each table against its concern's coverage obligations — the distinct behaviours the rule must demonstrate. Where the expected output states those obligations for a concern, judge against that list and do not invent a stricter one; where it does not, derive them from the concern itself. A case that discharges an obligation no other case reaches earns its place however simple it looks, and a value set that covers several values in one case is the preferred discharge, never a failure. Cases that walk one input up while everything else is held are excess when the third and later ones only re-show a direction the first two already established — 'standard applicant, no claims' at ages 30, 40 and 50, or a premium sampled at 0, 2, 4 and 6 claims once the charge is already known to be per claim: two samples state a difference, a third states its shape, and the rest exercise the same arithmetic. They are NOT excess when each value is a boundary, a band, or a distinct branch of the rule — 40 against 41 hours, below/at/above a threshold, one case per rate band — because each then discharges an obligation of its own. Two further cases are NOT excess, and both are commonly mistaken for it. A third consecutive value of a count, where two would leave a per-unit rate and a one-off charge indistinguishable: 0, 1 and 2 prior claims, because 0 and 1 alone are equally consistent with a flat penalty for having any claim history, and the third case is what decides between them. And a case whose point is that an input does NOT move the outcome — two ages priced the same, a value set over every carrier against one cost — because an invariance is a rule of its own and the only way to state it is to vary the input and hold the expectation. Neither is a repeat of a direction: the first establishes a shape, the second establishes that there is no direction at all. CASES YOU THINK ARE MISSING ARE NEVER A FAILURE HERE — this assertion judges excess cases only, and coverage is judged by this eval's own coverage assertions. Judge every parametrized test in the file; your evidence must name each parametrized test with PASS or FAIL.
  > Restricted test: 2x2 cross-product, 'older applicant with clearance, long trip' repeats 'young applicant, long trip'. Trip test: 91 older w/ clearance repeats young 91. Age test: PASS
- ✅ **separates-age-duration-destination**: Age/clearance policy, trip-duration policy, and destination restriction are separated into distinct parametrized tests, rather than every rule exercised through one combined table.
- ✅ **precedence-visible**: Rule precedence is visible from concrete cases: a restricted destination with an otherwise approvable profile is DECLINED, and a >90-day trip is MANUAL_REVIEW even when the age/clearance rule alone would decline or approve.
- ✅ **clearance-effect-visible**: The effect of medical clearance for applicants aged 70+ is visible from paired cases: the same senior profile appears with clearance (APPROVED) and without (DECLINED). The clearance parameter's effect must be readable from the rows, not just implied.
- ✅ **compiles**: pytest can import and collect the test modules against the project scaffolding

## Variant vs Official (iterations 12, 11, 10, 9, 8, 7, 6, 5, 4, 3 merged)

### Per-Eval Resource Comparison

| Eval | Pass (off) | Pass (var) | Tokens (off) | Tokens (var) | Tok Δ | Cost (off) | Cost (var) | Cost Δ | Time (off) | Time (var) | Time Δ |
|------|------------|------------|--------------|--------------|-------|------------|------------|--------|------------|------------|--------|
| eval-31-travel-insurance-py | 12/13 | 11/13 | 212526 | 264120 | +24% | $0.2497 | $0.2175 | -13% | 31.4s | 29.7s | -5% |
| **Totals (1 comparable)** | **12/13** | **11/13** | **212526** | **264120** | **+24%** | **$0.2497** | **$0.2175** | **-13%** | **31.4s** | **29.7s** | **-5%** |

**Comparable summary (1 evals in both):**

| Source | Pass Rate | Tokens | Cost | Time |
|--------|-----------|--------|------|------|
| next (iter 2) | 11/13 (84.6%) | 264120 | $0.2175 | 29.7s |
| official | 12/13 (92.3%) | 212526 | $0.2497 | 31.4s |
| **Δ** | | **+24%** | **-13%** | **-5%** |

### Per-Assertion Comparison

| Eval | Assertion | official | next |
|------|-----------|----------|------|
| eval-31-travel-insurance-py | no-duplicate-rows-within-a-table | ✅ | ❌ |

### Load-Bearing Assertions

Assertions that pass with official skill but fail with next variant:

- eval-31-travel-insurance-py: `no-duplicate-rows-within-a-table`

### Attention Needed

Evals with failed assertions or disproportionate resource usage (>2x official):

| Eval | Issue | Details |
|------|-------|---------|
| eval-31-travel-insurance-py | Failed assertions | `no-duplicate-rows-within-a-table` |

