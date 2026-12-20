"""Table-driven tests for travel_policy.evaluate_application.

Thresholds under test: applicants aged 70 or over need medical clearance;
trips longer than 90 days go to manual review.

Assumptions (the rules leave these open):
- Precedence is: restricted destination -> DECLINED, then trip over 90 days
  -> MANUAL_REVIEW, then the age/clearance rule.
- An applicant aged 70 or over without medical clearance on a trip of at most
  90 days is DECLINED ("approved only if" says not approved; it does not say
  they go to manual review).
- Medical clearance has no effect for applicants under 70.
- Values not varied by a table are held at an obviously valid value: age 40,
  a 30-day trip, an unrestricted destination.
"""

import pytest

from travel_policy import Decision, evaluate_application


@pytest.mark.parametrize(
    ("age", "trip_days", "has_medical_clearance", "decision"),
    [
        pytest.param(30, 7, False, Decision.DECLINED, id="young applicant, short trip"),
        pytest.param(75, 7, True, Decision.DECLINED, id="older applicant with clearance"),
        pytest.param(75, 7, False, Decision.DECLINED, id="older applicant without clearance"),
        pytest.param(40, 180, False, Decision.DECLINED, id="trip over 90 days"),
    ],
)
def test_declines_restricted_destination_regardless_of_other_inputs(
    age, trip_days, has_medical_clearance, decision
):
    assert (
        evaluate_application(
            age=age,
            trip_days=trip_days,
            destination_restricted=True,
            has_medical_clearance=has_medical_clearance,
        )
        == decision
    )


@pytest.mark.parametrize(
    ("age", "trip_days", "has_medical_clearance", "decision"),
    [
        pytest.param(40, 180, False, Decision.MANUAL_REVIEW, id="under 70"),
        pytest.param(75, 180, False, Decision.MANUAL_REVIEW, id="70 or over without clearance"),
        pytest.param(75, 180, True, Decision.MANUAL_REVIEW, id="70 or over with clearance"),
    ],
)
def test_sends_trips_over_90_days_to_manual_review_regardless_of_age(
    age, trip_days, has_medical_clearance, decision
):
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
    ("trip_days", "decision"),
    [
        pytest.param(1, Decision.APPROVED, id="shortest trip"),
        pytest.param(90, Decision.APPROVED, id="last day within the limit"),
        pytest.param(91, Decision.MANUAL_REVIEW, id="first day past the limit"),
    ],
)
def test_limits_automatic_approval_to_trips_of_90_days_or_less(trip_days, decision):
    assert (
        evaluate_application(
            age=40,
            trip_days=trip_days,
            destination_restricted=False,
            has_medical_clearance=False,
        )
        == decision
    )


@pytest.mark.parametrize(
    ("age", "has_medical_clearance", "decision"),
    [
        pytest.param(69, False, Decision.APPROVED, id="last age below 70, no clearance"),
        pytest.param(69, True, Decision.APPROVED, id="last age below 70, with clearance"),
        pytest.param(70, False, Decision.DECLINED, id="first age of 70, no clearance"),
        pytest.param(70, True, Decision.APPROVED, id="first age of 70, with clearance"),
    ],
)
def test_requires_medical_clearance_from_age_70(age, has_medical_clearance, decision):
    assert (
        evaluate_application(
            age=age,
            trip_days=30,
            destination_restricted=False,
            has_medical_clearance=has_medical_clearance,
        )
        == decision
    )
