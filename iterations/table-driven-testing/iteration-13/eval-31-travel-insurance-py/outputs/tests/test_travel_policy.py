"""Table-driven tests for travel_policy.evaluate_application.

Assumptions where the rules are silent:
- "Under 70" is age < 70; age 70 is the first age needing medical clearance.
- "At most 90 days" is trip_days <= 90; 91 is the first trip going to review.
- Precedence: restricted destination > trip longer than 90 days > age rule.
  So a long trip is reviewed even for a 70+ applicant without clearance
  (the age rule is only reached for trips of 90 days or fewer).
- An applicant aged 70+ without clearance on an otherwise acceptable
  application is DECLINED (the rules say "approved only if", not what else).

Each test varies one rule; inputs owned by other rules are held at a valid
value (not restricted, 30 days, age 30, no clearance needed).
"""

import pytest

from travel_policy import Decision, evaluate_application


@pytest.mark.parametrize(
    ("age", "trip_days", "has_medical_clearance"),
    [
        pytest.param(30, 10, False, id="young applicant, short trip, no clearance"),
        pytest.param(75, 10, True, id="older applicant with clearance, short trip"),
        pytest.param(30, 120, False, id="young applicant, long trip"),
        pytest.param(75, 120, True, id="older applicant with clearance, long trip"),
    ],
)
def test_declines_restricted_destination_regardless(
    age, trip_days, has_medical_clearance
):
    decision = evaluate_application(
        age=age,
        trip_days=trip_days,
        destination_restricted=True,
        has_medical_clearance=has_medical_clearance,
    )

    assert decision == Decision.DECLINED


@pytest.mark.parametrize(
    ("trip_days", "age", "has_medical_clearance", "decision"),
    [
        pytest.param(90, 30, False, Decision.APPROVED, id="last day of the limit"),
        pytest.param(91, 30, False, Decision.MANUAL_REVIEW, id="first day past the limit, young"),
        pytest.param(91, 75, True, Decision.MANUAL_REVIEW, id="first day past the limit, older with clearance"),
        pytest.param(91, 75, False, Decision.MANUAL_REVIEW, id="first day past the limit, older without clearance"),
    ],
)
def test_sends_trips_over_90_days_to_manual_review(
    trip_days, age, has_medical_clearance, decision
):
    result = evaluate_application(
        age=age,
        trip_days=trip_days,
        destination_restricted=False,
        has_medical_clearance=has_medical_clearance,
    )

    assert result == decision


@pytest.mark.parametrize(
    ("age", "has_medical_clearance", "decision"),
    [
        pytest.param(69, False, Decision.APPROVED, id="last age below the threshold, no clearance"),
        pytest.param(69, True, Decision.APPROVED, id="last age below the threshold, with clearance"),
        pytest.param(70, False, Decision.DECLINED, id="first age at the threshold, no clearance"),
        pytest.param(70, True, Decision.APPROVED, id="first age at the threshold, with clearance"),
    ],
)
def test_requires_medical_clearance_from_age_70(age, has_medical_clearance, decision):
    result = evaluate_application(
        age=age,
        trip_days=30,
        destination_restricted=False,
        has_medical_clearance=has_medical_clearance,
    )

    assert result == decision
