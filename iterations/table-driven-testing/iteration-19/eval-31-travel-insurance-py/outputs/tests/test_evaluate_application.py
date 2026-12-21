"""Table-driven tests for travel_policy.evaluate_application.

Assumptions where the rules leave room:
- Precedence: restricted destination > trip over 90 days > age/clearance.
- Age 70 or over without medical clearance on a trip of at most 90 days
  is DECLINED (the rules say "approved only if", with no review path).
- A trip over 90 days goes to MANUAL_REVIEW for any age and any clearance
  status, including applicants aged 70+ without clearance.
- Medical clearance is only read for applicants aged 70 or over.
- Each table holds the inputs it does not vary at a valid, unremarkable
  value: age 30, 10-day trip, unrestricted destination, no clearance.
"""

import pytest

from travel_policy import Decision, evaluate_application


@pytest.mark.parametrize(
    ("age", "trip_days", "has_medical_clearance"),
    [
        pytest.param(30, 10, True, id="young applicant on a short trip"),
        pytest.param(85, 10, True, id="elderly cleared applicant on a short trip"),
        pytest.param(85, 120, False, id="elderly uncleared applicant on a long trip"),
        pytest.param(30, 120, False, id="young applicant on a long trip"),
    ],
)
def test_declines_restricted_destination_regardless(age, trip_days, has_medical_clearance):
    decision = evaluate_application(
        age=age,
        trip_days=trip_days,
        destination_restricted=True,
        has_medical_clearance=has_medical_clearance,
    )
    assert decision == Decision.DECLINED


@pytest.mark.parametrize(
    ("age", "has_medical_clearance", "decision"),
    [
        pytest.param(18, True, Decision.APPROVED, id="well under 70, clearance ignored"),
        pytest.param(69, False, Decision.APPROVED, id="last age under 70, clearance ignored"),
        pytest.param(70, False, Decision.DECLINED, id="first age of 70 or over, no clearance"),
        pytest.param(70, True, Decision.APPROVED, id="first age of 70 or over, cleared"),
    ],
)
def test_requires_medical_clearance_from_age_70(age, has_medical_clearance, decision):
    result = evaluate_application(
        age=age,
        trip_days=10,
        destination_restricted=False,
        has_medical_clearance=has_medical_clearance,
    )
    assert result == decision


@pytest.mark.parametrize(
    ("trip_days", "age", "has_medical_clearance", "decision"),
    [
        pytest.param(90, 30, False, Decision.APPROVED, id="last day within the limit"),
        pytest.param(91, 30, False, Decision.MANUAL_REVIEW, id="first day past the limit"),
        pytest.param(91, 85, True, Decision.MANUAL_REVIEW, id="past the limit, elderly and cleared"),
        pytest.param(91, 85, False, Decision.MANUAL_REVIEW, id="past the limit, elderly and uncleared"),
    ],
)
def test_sends_trips_over_90_days_to_manual_review(trip_days, age, has_medical_clearance, decision):
    result = evaluate_application(
        age=age,
        trip_days=trip_days,
        destination_restricted=False,
        has_medical_clearance=has_medical_clearance,
    )
    assert result == decision
