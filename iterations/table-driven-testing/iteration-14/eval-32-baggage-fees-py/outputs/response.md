I wrote the tests in `tests/test_baggage.py`. They import and collect cleanly. All 6 fail with `NotImplementedError` from the stub, which is what we want before the fee logic exists. I left `src/baggage.py` as it was.

**Fee test: `test_charges_fee_by_bag_weight_band`**

One row per edge of each band:

| Weight | Fee |
|---|---|
| 23 kg | €0 |
| 24 kg | €75 |
| 32 kg | €75 |
| 33 kg | €150 |
| 45 kg | €150 |

Together these cover all three fee bands and both sides of the 23/24 and 32/33 boundaries. The 45 kg row also confirms the last accepted weight is charged rather than rejected.

**Rejection test: `test_rejects_bag_over_acceptance_limit`**

It has one row, 46 kg, and expects `BagNotAccepted`. I kept it separate because the fee test still describes the fee bands without it. I didn't add heavier weights because they would only repeat the same check.

**Assumptions**
- The stub takes an `int`, so I treated weights as whole kilograms and "just over 23 kg" as 24 kg.
- 23, 32 and 45 kg belong to the lower band.
- The test file's docstring records these assumptions.

I couldn't use `python -m pytest` because the `python3` here has no pytest, so I ran the Homebrew `pytest` directly. I deleted the `__pycache__` folders the test run created.