"""Tests for the library late-fee rules.

Assumptions (the spec leaves these open):
- `days_late` is days after the due date; 0 means returned on the due date and
  a negative value means returned early. Neither incurs a fee.
- The adult rate is 50 cents per day late; the children's section pays half
  of that, 25 cents per day.
- The cap is 20 euros (2000 cents) on the fee actually charged, so it is applied
  after the children's discount and is the same for both sections. A children's
  book therefore reaches the cap at 80 days late, an adult book at 40.
"""

import pytest

from library_fees import late_fee_cents


@pytest.mark.parametrize(
    ("days_late", "childrens_section", "fee_cents"),
    [
        # Adult section: 50 cents per day, capped at 2000 cents
        pytest.param(-3, False, 0, id="adult, returned before the due date"),
        pytest.param(0, False, 0, id="adult, returned on the due date"),
        pytest.param(1, False, 50, id="adult, first day late"),
        pytest.param(2, False, 100, id="adult, second day late"),
        pytest.param(3, False, 150, id="adult, third day late"),
        pytest.param(39, False, 1950, id="adult, last day below the cap"),
        pytest.param(40, False, 2000, id="adult, fee reaches the cap exactly"),
        pytest.param(41, False, 2000, id="adult, first day past the cap"),
        # Children's section: 25 cents per day, same 2000 cent cap
        pytest.param(-3, True, 0, id="children's, returned before the due date"),
        pytest.param(0, True, 0, id="children's, returned on the due date"),
        pytest.param(1, True, 25, id="children's, first day late"),
        pytest.param(2, True, 50, id="children's, second day late"),
        pytest.param(3, True, 75, id="children's, third day late"),
        pytest.param(79, True, 1975, id="children's, last day below the cap"),
        pytest.param(80, True, 2000, id="children's, fee reaches the cap exactly"),
        pytest.param(81, True, 2000, id="children's, first day past the cap"),
        # Interaction: the cap applies to the discounted fee, not the undiscounted one
        pytest.param(41, True, 1025, id="children's, past the adult cap point"),
    ],
)
def test_charges_late_fee_by_days_late_and_section(days_late, childrens_section, fee_cents):
    assert late_fee_cents(days_late, childrens_section) == fee_cents
