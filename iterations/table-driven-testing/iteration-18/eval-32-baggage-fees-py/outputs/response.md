I wrote the tests in `tests/test_baggage.py`. They import and collect cleanly. All 7 cases fail with `NotImplementedError`, because the stub in `src/baggage.py` is untouched.

**Fee test, `test_charges_fee_by_bag_weight`.** It has one row per tier and both sides of each boundary. The columns are `weight_kg` and `fee_eur`.

| Weight (kg) | Fee (€) | Case |
|---|---|---|
| 1 | 0 | light bag |
| 23 | 0 | at the included-weight limit |
| 24 | 75 | just over the included-weight limit |
| 32 | 75 | at the heavy-bag limit |
| 33 | 150 | just over the heavy-bag limit |
| 45 | 150 | at the acceptance limit |

**Rejection test, `test_rejects_bag_over_acceptance_limit`.** It has one case, 46 kg, and uses `pytest.raises(BagNotAccepted)`. I kept it separate from the fee table because the fee tiers still make sense without the rejection. A second rejected weight further past 45 kg would add nothing.

**Assumptions** (also recorded in the module docstring):
- `weight_kg` is a whole number of kilograms, as the stub's `int` signature implies. So "just over" a limit means the limit plus 1.
- The limits are inclusive upper bounds: 23, 32 and 45 kg fall in the lower tier.
- Fractional weights such as 23.5 kg aren't covered. If you want to accept them, change the signature and add boundary rows like 23.01.

I ran the tests with `python3 -m pytest`, because `python` isn't on this machine's PATH.