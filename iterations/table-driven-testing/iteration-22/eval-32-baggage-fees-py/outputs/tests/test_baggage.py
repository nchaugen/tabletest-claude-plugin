"""Tests for checked-bag fees.

Assumptions (the rules leave these open):
- Weights are whole kilograms, matching the `weight_kg: int` signature, so
  "over 23 kg" means 24 kg is the first heavy bag.
- Fees are whole euros.
- Zero/negative weights are unspecified and deliberately not tested.
"""

import pytest

from baggage import BagNotAccepted, fee_for_checked_bag


@pytest.mark.parametrize(
    ("weight_kg", "fee_eur"),
    [
        pytest.param(23, 0, id="last kilogram of the included allowance"),
        pytest.param(24, 75, id="first kilogram past the included allowance"),
        pytest.param(32, 75, id="last kilogram of the heavy range"),
        pytest.param(33, 150, id="first kilogram past the heavy range"),
        pytest.param(45, 150, id="last kilogram the airline accepts"),
    ],
)
def test_charges_fee_by_weight_tier(weight_kg, fee_eur):
    assert fee_for_checked_bag(weight_kg) == fee_eur


@pytest.mark.parametrize(
    ("weight_kg", "expected_error"),
    [
        pytest.param(46, BagNotAccepted, id="first kilogram past the acceptance limit"),
    ],
)
def test_rejects_bag_over_acceptance_limit(weight_kg, expected_error):
    with pytest.raises(expected_error):
        fee_for_checked_bag(weight_kg)
