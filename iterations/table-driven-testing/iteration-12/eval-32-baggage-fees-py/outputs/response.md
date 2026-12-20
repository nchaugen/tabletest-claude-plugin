I wrote the tests in `tests/test_baggage.py`. All 7 cases fail with `NotImplementedError` from the stub, which is what we want before the logic exists. The file imports and collects cleanly, and I left `src/baggage.py` untouched.

There are two parametrized tests:

- **`test_charges_fee_by_weight_tier`** covers the three fee tiers and checks each boundary from both sides. Each case has a named id.

  | Weight (kg) | Fee (€) | Case |
  |---|---|---|
  | 1 | 0 | light bag |
  | 23 | 0 | at the included-weight limit |
  | 24 | 75 | just over the included-weight limit |
  | 32 | 75 | at the heavy-bag limit |
  | 33 | 150 | just over the heavy-bag limit |
  | 45 | 150 | at the maximum accepted weight |

- **`test_rejects_bag_over_maximum_weight`** expects `BagNotAccepted` at 46 kg, using `pytest.raises`. I kept it separate from the fee table because the three fee tiers still make sense without the rejection case. That also avoids branching inside the test body. Together with the 45 kg case above, it covers the 45/46 boundary.

I assumed weights are whole kilograms, since the stub takes an `int`, so "just over 23 kg" is 24. I also read each limit (23, 32, 45) as inclusive, so a bag at the limit belongs to the lower tier. Fractional weights aren't tested. If you want fractions, change the stub's type first and add cases like 23.5.