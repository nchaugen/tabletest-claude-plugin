"""Table-driven tests for late_fee_cents(days_late, childrens_section).

Assumptions (the brief leaves these open):
- ``days_late`` is whole days after the due date; 0 or negative means the book
  was returned on or before the due date.
- The 20 euro cap (2000 cents) applies to the final fee, so it is not halved
  for the children's section: that section reaches the cap at 80 days late.
- Fees are in whole cents; the children's rate is 25 cents per day.
"""

import pytest

from library_fees import late_fee_cents


@pytest.mark.parametrize(
    ("days_late", "childrens_section", "fee_cents"),
    [
        pytest.param(-3, False, 0, id="returned before the due date"),
        pytest.param(0, False, 0, id="returned on the due date"),
        pytest.param(1, False, 50, id="first day late"),
        pytest.param(2, False, 100, id="second day late"),
        pytest.param(3, False, 150, id="third day late"),
        pytest.param(40, False, 2000, id="at the cap"),
        pytest.param(41, False, 2000, id="first day past the cap"),
    ],
)
def test_charges_adult_books_fifty_cents_per_day_up_to_the_cap(
    days_late, childrens_section, fee_cents
):
    assert late_fee_cents(days_late, childrens_section) == fee_cents


@pytest.mark.parametrize(
    ("days_late", "childrens_section", "fee_cents"),
    [
        pytest.param(-3, True, 0, id="returned before the due date"),
        pytest.param(0, True, 0, id="returned on the due date"),
        pytest.param(1, True, 25, id="first day late"),
        pytest.param(2, True, 50, id="second day late"),
        pytest.param(3, True, 75, id="third day late"),
        pytest.param(40, True, 1000, id="where the adult fee would hit the cap"),
        pytest.param(80, True, 2000, id="at the cap"),
        pytest.param(81, True, 2000, id="first day past the cap"),
    ],
)
def test_charges_childrens_books_half_rate_up_to_the_same_cap(
    days_late, childrens_section, fee_cents
):
    assert late_fee_cents(days_late, childrens_section) == fee_cents
