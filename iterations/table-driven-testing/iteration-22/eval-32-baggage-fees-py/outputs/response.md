I wrote the tests in `tests/test_baggage.py`, but I couldn't run them because pytest isn't installed here. There's no `.venv` or `uv` either, and I didn't install anything. I only confirmed the file compiles. The imports match the stub's names, so collection should be clean. Against the unimplemented stub, I expect every test to fail with `NotImplementedError`. Run `pytest` once it's installed to confirm. The stub is untouched.

**Tests**
- **`test_charges_fee_by_weight_tier`** checks `weight_kg` against `fee_eur`, with a named case on each side of every boundary:

  | Weight | Fee |
  |---|---|
  | 23 kg | €0 |
  | 24 kg | €75 |
  | 32 kg | €75 |
  | 33 kg | €150 |
  | 45 kg | €150 |

- **`test_rejects_bag_over_acceptance_limit`** checks that 46 kg raises `BagNotAccepted`. It is a separate test because the fee tiers still make sense without the rejection case. It also keeps the table body free of branching.

**Assumptions**
- Weights are whole kilograms, as the `weight_kg: int` signature says. So "over 23 kg" means 24 kg is the first heavy bag. Fractional weights like 23.5 are not covered.
- Zero and negative weights aren't in your rules, so I left them untested.
- I didn't add cases further inside a tier, like 10 kg or 100 kg. They would exercise the same boundaries as the cases already there.

These assumptions are also written in the test file's docstring.