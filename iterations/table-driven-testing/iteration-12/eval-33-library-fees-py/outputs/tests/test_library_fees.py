"""Table-driven tests for library_fees.late_fee_cents.

Assumptions (the rules leave these open):
- `days_late` is whole days after the due date; 0 means returned on the due
  date, negative means returned early. Neither incurs a fee.
- The 20 euro (2000 cent) cap applies to the final fee, after the children's
  half rate. It is not halved for children: a children's fee only reaches the
  cap at 80 days late, an adult fee at 40.
- Fees are integer cents; the children's rate is 25 cents per day.
"""

import pytest

from library_fees import late_fee_cents


@pytest.mark.parametrize(
    ("days_late", "childrens_section"),
    [
        pytest.param(0, False, id="returned on the due date, adult section"),
        pytest.param(-7, True, id="returned a week early, children's section"),
    ],
)
def test_charges_nothing_for_a_book_returned_by_the_due_date(days_late, childrens_section):
    assert late_fee_cents(days_late, childrens_section) == 0


@pytest.mark.parametrize(
    ("days_late", "childrens_section", "fee_cents"),
    [
        pytest.param(1, False, 50, id="adult, first day late"),
        pytest.param(2, False, 100, id="adult, second day late"),
        pytest.param(3, False, 150, id="adult, third day late"),
        pytest.param(1, True, 25, id="children's, first day late"),
        pytest.param(2, True, 50, id="children's, second day late"),
        pytest.param(3, True, 75, id="children's, third day late"),
    ],
)
def test_charges_per_day_late_at_the_section_rate(days_late, childrens_section, fee_cents):
    assert late_fee_cents(days_late, childrens_section) == fee_cents


@pytest.mark.parametrize(
    ("days_late", "childrens_section", "fee_cents"),
    [
        pytest.param(39, False, 1950, id="adult, last day below the cap"),
        pytest.param(40, False, 2000, id="adult, exactly reaching the cap"),
        pytest.param(41, False, 2000, id="adult, first day past the cap"),
        pytest.param(40, True, 1000, id="children's, adult cap day is half the cap"),
        pytest.param(79, True, 1975, id="children's, last day below the cap"),
        pytest.param(80, True, 2000, id="children's, exactly reaching the cap"),
        pytest.param(81, True, 2000, id="children's, first day past the cap"),
    ],
)
def test_caps_the_fee_at_twenty_euros(days_late, childrens_section, fee_cents):
    assert late_fee_cents(days_late, childrens_section) == fee_cents
