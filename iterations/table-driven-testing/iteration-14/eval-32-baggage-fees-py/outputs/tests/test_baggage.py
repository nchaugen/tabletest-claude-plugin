"""Tests for checked-bag fees.

Assumptions:
- Weights are whole kilograms (the stub takes an int), so "just over 23 kg"
  is 24 kg.
- Limits are inclusive upper bounds: 23, 32 and 45 kg belong to the lower band.
- Fees are in euros.
"""

import pytest

from baggage import BagNotAccepted, fee_for_checked_bag


@pytest.mark.parametrize(
    ("weight_kg", "fee_eur"),
    [
        pytest.param(23, 0, id="last weight in the lowest band"),
        pytest.param(24, 75, id="first weight in the middle band"),
        pytest.param(32, 75, id="last weight in the middle band"),
        pytest.param(33, 150, id="first weight in the top band"),
        pytest.param(45, 150, id="last weight the airline accepts"),
    ],
)
def test_charges_fee_by_bag_weight_band(weight_kg, fee_eur):
    assert fee_for_checked_bag(weight_kg) == fee_eur


@pytest.mark.parametrize(
    ("weight_kg", "expected_error"),
    [
        pytest.param(46, BagNotAccepted, id="first weight past the acceptance limit"),
    ],
)
def test_rejects_bag_over_acceptance_limit(weight_kg, expected_error):
    with pytest.raises(expected_error):
        fee_for_checked_bag(weight_kg)
