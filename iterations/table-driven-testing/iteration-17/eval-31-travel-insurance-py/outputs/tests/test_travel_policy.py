"""Table-driven tests for travel_policy.evaluate_application.

Assumptions (the rules leave these open):
- Precedence: restricted destination > trip over 90 days > age/clearance check.
- An applicant aged 70+ without medical clearance on a trip of at most
  90 days is DECLINED ("approved only if" cleared; no review route stated).
- Medical clearance is only read for applicants aged 70 or over.
- Age 70 and trip length 90 days are the inclusive-side boundaries:
  70 is "70 or over"; 90 is "at most 90".
"""
import pytest

from travel_policy import Decision, evaluate_application


@pytest.mark.parametrize(
    ("age", "trip_days", "destination_restricted", "has_medical_clearance", "decision"),
    [
        # Under 70, short trip: clearance is ignored (varied together).
        pytest.param(69, 90, False, False, Decision.APPROVED, id="oldest under 70 on the longest standard trip"),
        pytest.param(18, 1, False, True, Decision.APPROVED, id="young applicant on a short trip"),
        # Age boundary, trip within 90 days.
        pytest.param(70, 90, False, True, Decision.APPROVED, id="age 70 with clearance"),
        pytest.param(85, 30, False, False, Decision.DECLINED, id="age 70 or over without clearance"),
        pytest.param(70, 90, False, False, Decision.DECLINED, id="age 70 exactly without clearance"),
        # Trip length boundary: manual review whatever the age or clearance.
        pytest.param(69, 91, False, False, Decision.MANUAL_REVIEW, id="first day past 90 under 70"),
        pytest.param(30, 365, False, True, Decision.MANUAL_REVIEW, id="year-long trip under 70"),
        pytest.param(70, 91, False, True, Decision.MANUAL_REVIEW, id="first day past 90 at 70 with clearance"),
        pytest.param(85, 120, False, False, Decision.MANUAL_REVIEW, id="long trip over 70 without clearance"),
        # Restricted destination: declined whatever else is true (varied together).
        pytest.param(30, 10, True, True, Decision.DECLINED, id="restricted, otherwise eligible young applicant"),
        pytest.param(75, 90, True, True, Decision.DECLINED, id="restricted, cleared older applicant"),
        pytest.param(40, 120, True, False, Decision.DECLINED, id="restricted, long trip"),
        pytest.param(85, 365, True, False, Decision.DECLINED, id="restricted, long trip, uncleared older applicant"),
    ],
)
def test_decides_application_outcome(
    age, trip_days, destination_restricted, has_medical_clearance, decision
):
    assert (
        evaluate_application(age, trip_days, destination_restricted, has_medical_clearance)
        == decision
    )
