"""Table-driven tests for travel_policy.evaluate_application.

Assumptions where the rules leave room (each is pinned by a case below):
- A restricted destination is decided first: DECLINED whatever the age, trip
  length or medical clearance.
- Trips over 90 days go to MANUAL_REVIEW for any age and any clearance status
  (including applicants aged 70+ without clearance), unless the destination is
  restricted.
- Applicants aged 70+ without clearance on a trip of at most 90 days are DECLINED.
- Medical clearance makes no difference to applicants under 70.
- Limits are inclusive: a 90-day trip is "at most 90 days"; 70 is "70 or over".

Inputs a table does not vary are held at: unrestricted destination, 30-day trip,
age 30, no medical clearance.
"""

import pytest

from travel_policy import Decision, evaluate_application


@pytest.mark.parametrize(
    ("age", "trip_days", "has_medical_clearance"),
    [
        pytest.param(30, 30, False, id="young applicant on a short trip"),
        pytest.param(69, 90, True, id="older applicant on the longest ordinary trip"),
        pytest.param(70, 30, True, id="applicant with clearance at the age limit"),
        pytest.param(85, 120, False, id="very old applicant on a long trip"),
        pytest.param(30, 91, True, id="just past the trip length limit"),
    ],
)
def test_declines_a_restricted_destination_regardless(age, trip_days, has_medical_clearance):
    assert (
        evaluate_application(
            age=age,
            trip_days=trip_days,
            destination_restricted=True,
            has_medical_clearance=has_medical_clearance,
        )
        == Decision.DECLINED
    )


@pytest.mark.parametrize(
    ("age", "has_medical_clearance", "decision"),
    [
        pytest.param(69, False, Decision.APPROVED, id="last age under the limit, no clearance"),
        pytest.param(69, True, Decision.APPROVED, id="last age under the limit, cleared"),
        pytest.param(70, False, Decision.DECLINED, id="first age at the limit, no clearance"),
        pytest.param(70, True, Decision.APPROVED, id="first age at the limit, cleared"),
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
    ("trip_days", "decision"),
    [
        pytest.param(90, Decision.APPROVED, id="at the trip length limit"),
        pytest.param(91, Decision.MANUAL_REVIEW, id="one day past the trip length limit"),
    ],
)
def test_sends_trips_over_90_days_to_manual_review(trip_days, decision):
    assert (
        evaluate_application(
            age=30,
            trip_days=trip_days,
            destination_restricted=False,
            has_medical_clearance=False,
        )
        == decision
    )


@pytest.mark.parametrize(
    ("age", "has_medical_clearance"),
    [
        pytest.param(30, False, id="young applicant"),
        pytest.param(69, True, id="applicant under the age limit"),
        pytest.param(70, False, id="applicant at the age limit, no clearance"),
        pytest.param(70, True, id="applicant at the age limit, cleared"),
    ],
)
def test_sends_long_trips_to_manual_review_regardless(age, has_medical_clearance):
    assert (
        evaluate_application(
            age=age,
            trip_days=120,
            destination_restricted=False,
            has_medical_clearance=has_medical_clearance,
        )
        == Decision.MANUAL_REVIEW
    )
