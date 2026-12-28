# Eval Review — table-driven-testing, Iteration 22

**Model:** sonnet (claude-sonnet-5-5) · **Grading:** claude-sonnet-5-5 · **Date:** 2026-12-28 · **Evals:** 1

## Summary

8/8 (100.0%) · 213090 tokens · 23.7s · $0.1986

_Cost figures are Claude Code list-price estimates; actual billing may differ (e.g. promotional pricing). Timed-out evals score 0 with unrecorded token usage._

> ⛔ **Void comparison — none of the 1 evals could be compared** vs iteration 21. Every delta below is computed over nothing; an absence of movement here is not evidence that nothing moved. See `analysis-todo.md`.

## Delta vs Iteration 21

**Not comparable (1) — excluded from the deltas above:**
- ⚠️ eval-32-baggage-fees-py: iteration 21 did not run this eval; nothing to compare against

## Resource Comparison vs Iteration 21

| Eval | Pass Rate | Prev | Tokens | Prev | Time(s) | Prev |
|------|-----------|------|--------|------|---------|------|
| eval-32-baggage-fees-py | 8/8 | — | 213090 | — | 23.7 | — |

## Per-Eval Results

### ✅ Eval eval-32-baggage-fees-py

**8/8** · 213090 tokens · 23683ms

- ✅ **uses-parametrize**: Tests use @pytest.mark.parametrize (or pytest.param rows) — not one test function per case, and not a loop over cases inside a single test body.
- ✅ **parametrize-has-ids**: Parametrized cases carry scenario identifiers — an ids= argument or pytest.param(..., id=...) — so each case has a readable name in test output.
- ✅ **no-if-in-python-test**: Test function bodies contain no if/elif statements — expected outcomes come from the parametrized data, not branching logic.
- ✅ **full-tier-enumeration**: Every fee tier is represented (included, 75-euro heavy, 150-euro oversize) and every boundary is tested from both sides: 23 kg (included) vs 24 kg (heavy), 32 kg (heavy) vs 33 kg (oversize), 45 kg (oversize) vs 46 kg (not accepted). Middle-tier boundaries (23/24 and 32/33) must not be skipped in favour of only the outer edges.
- ✅ **scenario-names-describe-conditions**: Scenario ids name the variation the case exercises, not the result it produces. Decide each scenario id in two steps. (1) Read the expectation cells of that scenario id's own case — only those cells, never the rule and never another case. (2) The scenario id FAILS only when one of its words is a value in one of those cells, or says that value in other words — 'User cannot delete' beside an Allowed? cell of false, 'No discount applies' beside a Discount? cell of 0.00, 'Contractor gets no bonus' beside a Bonus? cell of 0, 'Blocked parcel' beside a State? cell of blocked. A scenario id whose words all come from the input cells, or from the situation the case starts in, PASSES even when a reader who knows the rule can predict the outcome from it: a count ('Third wrong code in a row'), a position against a limit ('Just outside the window', 'At the standard threshold, not above it'), a combination of inputs ('EU express, light package', 'Renewal with no claims'), a missing input ('Missing name'), or the rule itself ('Delivery and pickup items always split'). Do not fail an id because the outcome follows from it; fail it only when you can quote the expectation cell that it repeats. Also FAILS on generic labels ('Test 1', 'Test case 2'), which name no variation at all. A single offending id fails the assertion, and the evidence must quote that id and the cell it repeats. Judge every parametrized test in the file.
- ✅ **exception-case-separated**: The over-45-kg not-accepted case is expressed as its own test (or clearly separated parametrized cases) using pytest.raises(BagNotAccepted) — not mixed into the fee table via sentinel values, None expectations, or branching inside the test body.
- ✅ **concrete-domain-values**: Case values are concrete domain values (weights like 24, fees like 75) — not abstract placeholders or symbolic constants that hide the actual numbers from the reader.
- ✅ **compiles**: pytest can import and collect the test modules against the project scaffolding

