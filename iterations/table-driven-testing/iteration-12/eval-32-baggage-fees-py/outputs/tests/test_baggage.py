"""Checked-bag fee rules.

Assumptions:
- Weights are whole kilograms (the stub takes an int), so "just over 23 kg" is 24.
- Limits are inclusive upper bounds: 23, 32 and 45 kg belong to the lower tier.
- Fees are in euros.
"""

import pytest

from baggage import BagNotAccepted, fee_for_checked_bag


@pytest.mark.parametrize(
    ("weight_kg", "fee_eur"),
    [
        pytest.param(1, 0, id="light bag"),
        pytest.param(23, 0, id="at the included-weight limit"),
        pytest.param(24, 75, id="just over the included-weight limit"),
        pytest.param(32, 75, id="at the heavy-bag limit"),
        pytest.param(33, 150, id="just over the heavy-bag limit"),
        pytest.param(45, 150, id="at the maximum accepted weight"),
    ],
)
def test_charges_fee_by_weight_tier(weight_kg, fee_eur):
    assert fee_for_checked_bag(weight_kg) == fee_eur


@pytest.mark.parametrize(
    "weight_kg",
    [
        pytest.param(46, id="just over the maximum accepted weight"),
    ],
)
def test_rejects_bag_over_maximum_weight(weight_kg):
    with pytest.raises(BagNotAccepted):
        fee_for_checked_bag(weight_kg)
