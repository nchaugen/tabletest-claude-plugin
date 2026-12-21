"""Table-driven tests for travel_policy.evaluate_application.

Assumptions (the rules leave these open):
- Precedence is: restricted destination > trip over 90 days > age/clearance.
  So a restricted destination is DECLINED even on a long trip, and a long trip
  goes to MANUAL_REVIEW even for a 70+ applicant without medical clearance.
- Age 70 is "70 or over" (the senior rule applies); 69 is the last "under 70".
- A trip of exactly 90 days is "at most 90 days"; 91 is the first long trip.
- Medical clearance is irrelevant for applicants under 70.
- The 70-year and 90-day limits are fixed in the policy and not parameters of
  evaluate_application, so they appear in the ids and values, not as columns.
- Each table holds the inputs owned by other rules at an obviously valid value
  (unrestricted destination, 30-day trip or age 30) unless it varies them.
"""

import pytest

from travel_policy import Decision, evaluate_application


@pytest.mark.parametrize(
    ("age", "trip_days", "has_medical_clearance", "decision"),
    [
        pytest.param(30, 10, False, Decision.DECLINED, id="young applicant on a short trip"),
        pytest.param(75, 10, True, Decision.DECLINED, id="senior with clearance on a short trip"),
        pytest.param(30, 120, False, Decision.DECLINED, id="young applicant on a long trip"),
        pytest.param(75, 120, True, Decision.DECLINED, id="senior with clearance on a long trip"),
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
    ("age", "has_medical_clearance", "decision"),
    [
        pytest.param(69, False, Decision.APPROVED, id="last age under 70 without clearance"),
        pytest.param(69, True, Decision.APPROVED, id="last age under 70 with clearance"),
        pytest.param(70, False, Decision.DECLINED, id="first age of 70 without clearance"),
        pytest.param(70, True, Decision.APPROVED, id="first age of 70 with clearance"),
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


@pytest.mark.parametrize(
    ("trip_days", "age", "has_medical_clearance", "decision"),
    [
        pytest.param(90, 30, False, Decision.APPROVED, id="longest trip within the limit"),
        pytest.param(91, 30, False, Decision.MANUAL_REVIEW, id="shortest trip past the limit"),
        pytest.param(91, 75, False, Decision.MANUAL_REVIEW, id="past the limit for a senior without clearance"),
        pytest.param(91, 75, True, Decision.MANUAL_REVIEW, id="past the limit for a senior with clearance"),
    ],
)
def test_routes_trips_over_90_days_to_manual_review_regardless_of_age(
    trip_days, age, has_medical_clearance, decision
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
