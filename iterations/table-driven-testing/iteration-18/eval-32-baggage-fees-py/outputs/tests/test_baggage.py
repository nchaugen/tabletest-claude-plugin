"""Table-driven tests for checked-bag fees.

Assumptions:
- `weight_kg` is a whole number of kilograms (the stub takes an int), so the
  "just over" side of each limit is limit + 1: 24, 33 and 46 kg.
- Limits are inclusive upper bounds: 23, 32 and 45 kg belong to the lower tier.
- Fees are whole euros.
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
        pytest.param(45, 150, id="at the acceptance limit"),
    ],
)
def test_charges_fee_by_bag_weight(weight_kg, fee_eur):
    assert fee_for_checked_bag(weight_kg) == fee_eur


@pytest.mark.parametrize(
    "weight_kg",
    [
        pytest.param(46, id="just over the acceptance limit"),
    ],
)
def test_rejects_bag_over_acceptance_limit(weight_kg):
    with pytest.raises(BagNotAccepted):
        fee_for_checked_bag(weight_kg)
