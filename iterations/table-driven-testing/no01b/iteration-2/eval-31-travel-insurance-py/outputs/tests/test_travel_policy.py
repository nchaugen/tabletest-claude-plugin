"""Table-driven tests for travel_policy.evaluate_application.

Assumptions where the rules are silent:
- Precedence: restricted destination > trip over 90 days > age/clearance.
- Applicants aged 70+ without medical clearance are DECLINED (not sent to
  manual review) on trips of at most 90 days.
- On trips over 90 days, manual review applies even to applicants aged 70+
  without clearance; clearance is only consulted for trips of at most 90 days.
- Age 70 and trip length 90 days are the thresholds (70+ is "older", >90 is
  "long"); the function does not take them as parameters, so they are stated
  here rather than as columns.
- Each test holds inputs owned by other rules at an obviously valid value:
  an unrestricted destination, and (where not under test) a 30-day trip, age 40.
"""

import pytest

from travel_policy import Decision, evaluate_application


@pytest.mark.parametrize(
    ("age", "trip_days", "has_medical_clearance"),
    [
        pytest.param(40, 30, True, id="would otherwise be approved"),
        pytest.param(40, 120, False, id="would otherwise go to review"),
        pytest.param(75, 30, False, id="would otherwise be declined for age"),
    ],
)
def test_declines_restricted_destination_regardless(
    age, trip_days, has_medical_clearance
):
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
        pytest.param(69, False, Decision.APPROVED, id="last age under 70, no clearance"),
        pytest.param(69, True, Decision.APPROVED, id="last age under 70, with clearance"),
        pytest.param(70, True, Decision.APPROVED, id="first age of 70, with clearance"),
        pytest.param(70, False, Decision.DECLINED, id="first age of 70, no clearance"),
    ],
)
def test_requires_clearance_from_age_70_on_short_trips(
    age, has_medical_clearance, decision
):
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
        pytest.param(90, 40, False, Decision.APPROVED, id="longest trip not needing review"),
        pytest.param(91, 40, False, Decision.MANUAL_REVIEW, id="shortest trip needing review"),
        pytest.param(91, 70, False, Decision.MANUAL_REVIEW, id="long trip, older, no clearance"),
        pytest.param(91, 85, True, Decision.MANUAL_REVIEW, id="long trip, older, with clearance"),
    ],
)
def test_routes_trips_over_90_days_to_review_regardless_of_age(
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
