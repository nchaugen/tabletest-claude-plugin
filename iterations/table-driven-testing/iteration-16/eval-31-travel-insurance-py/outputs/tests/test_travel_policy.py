"""Decision rules for travel insurance applications.

Assumptions (the rules leave these open):
- Precedence: a restricted destination is declined first; then a trip over
  90 days goes to manual review; only then are age and medical clearance
  considered.
- An applicant aged 70 or over without medical clearance on a trip of at most
  90 days is DECLINED ("approved only if cleared" -> otherwise not approved).
- Under 70, medical clearance makes no difference.
- Age 70 is "70 or over"; 90 days is "at most 90 days".
"""

import pytest

from travel_policy import Decision, evaluate_application


@pytest.mark.parametrize(
    ("age", "trip_days", "has_medical_clearance", "decision"),
    [
        pytest.param(35, 30, True, Decision.APPROVED, id="under 70 with clearance"),
        pytest.param(69, 90, False, Decision.APPROVED, id="oldest under 70 on the longest standard trip, no clearance"),
        pytest.param(70, 90, True, Decision.APPROVED, id="70 with clearance on the longest standard trip"),
        pytest.param(70, 90, False, Decision.DECLINED, id="70 without clearance on the longest standard trip"),
        pytest.param(69, 91, False, Decision.MANUAL_REVIEW, id="under 70 on the shortest long trip"),
        pytest.param(70, 91, True, Decision.MANUAL_REVIEW, id="70 with clearance on a long trip"),
        pytest.param(70, 91, False, Decision.MANUAL_REVIEW, id="70 without clearance on a long trip"),
    ],
)
def test_decides_by_age_trip_length_and_clearance(age, trip_days, has_medical_clearance, decision):
    assert (
        evaluate_application(
            age=age,
            trip_days=trip_days,
            destination_restricted=False,
            has_medical_clearance=has_medical_clearance,
        )
        == decision
    )


@pytest.mark.parametrize(
    ("age", "trip_days", "has_medical_clearance"),
    [
        pytest.param(35, 30, False, id="young applicant on a short trip"),
        pytest.param(75, 120, True, id="cleared older applicant on a long trip"),
        pytest.param(69, 91, True, id="young applicant on the shortest long trip"),
        pytest.param(70, 90, True, id="cleared older applicant on the longest standard trip"),
    ],
)
def test_declines_restricted_destination_regardless_of_other_inputs(age, trip_days, has_medical_clearance):
    assert (
        evaluate_application(
            age=age,
            trip_days=trip_days,
            destination_restricted=True,
            has_medical_clearance=has_medical_clearance,
        )
        == Decision.DECLINED
    )
