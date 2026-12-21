"""Table-driven tests for the travel insurance application decision.

Assumptions (the rules leave these open):
- Applicants aged 70+ without medical clearance on an in-limit trip are
  DECLINED ("approved only if" is read as "otherwise not approved").
- A trip over 90 days goes to MANUAL_REVIEW whatever the age *and* whatever
  the medical clearance (clearance is not consulted for long trips).
- A restricted destination is DECLINED before anything else is considered,
  including trips over 90 days.
- Trip length of exactly 90 days is "at most 90", so not a long trip.
- Age 70 is the first age needing clearance; 69 is the last that does not.

Each test varies one concern; inputs owned by other concerns are held at an
obviously valid value (non-restricted destination, 30-day trip, etc.).
"""

import pytest

from travel_policy import Decision, evaluate_application


@pytest.mark.parametrize(
    ("age", "has_medical_clearance", "decision"),
    [
        pytest.param(18, False, Decision.APPROVED, id="young adult without clearance"),
        pytest.param(69, False, Decision.APPROVED, id="last age below the limit"),
        pytest.param(69, True, Decision.APPROVED, id="clearance held below the limit"),
        pytest.param(70, False, Decision.DECLINED, id="first age at the limit, no clearance"),
        pytest.param(70, True, Decision.APPROVED, id="first age at the limit, cleared"),
        pytest.param(85, False, Decision.DECLINED, id="elderly, no clearance"),
        pytest.param(85, True, Decision.APPROVED, id="elderly, cleared"),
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
        pytest.param(1, 30, False, Decision.APPROVED, id="short trip"),
        pytest.param(90, 30, False, Decision.APPROVED, id="at the day limit"),
        pytest.param(91, 30, False, Decision.MANUAL_REVIEW, id="first day past the limit"),
        pytest.param(91, 69, True, Decision.MANUAL_REVIEW, id="past the limit, last age below 70"),
        pytest.param(91, 70, True, Decision.MANUAL_REVIEW, id="past the limit, age 70 cleared"),
        pytest.param(91, 70, False, Decision.MANUAL_REVIEW, id="past the limit, age 70 uncleared"),
        pytest.param(365, 80, False, Decision.MANUAL_REVIEW, id="year-long trip, elderly"),
    ],
)
def test_refers_trips_over_90_days_to_manual_review(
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


@pytest.mark.parametrize(
    ("age", "trip_days", "has_medical_clearance"),
    [
        pytest.param(30, 30, False, id="otherwise approvable"),
        pytest.param(70, 30, True, id="cleared elderly applicant"),
        pytest.param(85, 30, False, id="uncleared elderly applicant"),
        pytest.param(30, 91, False, id="long trip, young applicant"),
        pytest.param(75, 120, True, id="long trip, cleared elderly applicant"),
    ],
)
def test_declines_restricted_destinations_regardless(age, trip_days, has_medical_clearance):
    assert (
        evaluate_application(
            age=age,
            trip_days=trip_days,
            destination_restricted=True,
            has_medical_clearance=has_medical_clearance,
        )
        == Decision.DECLINED
    )
