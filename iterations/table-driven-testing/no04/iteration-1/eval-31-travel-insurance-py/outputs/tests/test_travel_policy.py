"""Table-driven tests for the travel insurance application decision.

Assumptions (the rules leave these open):
- An applicant aged 70 or over, on a trip of at most 90 days, without medical
  clearance is DECLINED ("approved only if" read as: otherwise not approved,
  and not sent to manual review).
- Precedence: restricted destination (DECLINED) beats the long-trip rule
  (MANUAL_REVIEW), which beats the age/clearance rule.
- The age limit is 70 (70 is "70 or over"); the trip limit is 90 days
  (90 is "at most 90 days", 91 is "longer").
- Restricted-destination cases are not repeated per rule: the restricted
  tests below are the only ones that set destination_restricted=True.
"""

import pytest

from travel_policy import Decision, evaluate_application


@pytest.mark.parametrize(
    ("age", "trip_days", "has_medical_clearance", "decision"),
    [
        pytest.param(69, 90, False, Decision.APPROVED, id="last age under 70, trip at the limit"),
        pytest.param(70, 90, True, Decision.APPROVED, id="first age of 70 or over, with clearance"),
        pytest.param(70, 90, False, Decision.DECLINED, id="first age of 70 or over, without clearance"),
        pytest.param(95, 1, False, Decision.DECLINED, id="much older, short trip, without clearance"),
    ],
)
def test_decides_by_age_and_clearance_for_trips_within_the_limit(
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
    ("age", "has_medical_clearance"),
    [(18, True), (69, False)],
)
def test_approves_under_70_regardless_of_medical_clearance(age, has_medical_clearance):
    assert (
        evaluate_application(
            age=age,
            trip_days=30,
            destination_restricted=False,
            has_medical_clearance=has_medical_clearance,
        )
        == Decision.APPROVED
    )


@pytest.mark.parametrize(
    ("trip_days", "age", "has_medical_clearance"),
    [
        pytest.param(91, 30, False, id="just past the trip limit, young"),
        pytest.param(91, 69, True, id="just past the trip limit, last age under 70"),
        pytest.param(91, 70, False, id="just past the trip limit, 70 without clearance"),
        pytest.param(365, 85, True, id="year-long trip, older with clearance"),
    ],
)
def test_sends_trips_over_90_days_to_manual_review_regardless_of_age(
    trip_days, age, has_medical_clearance
):
    assert (
        evaluate_application(
            age=age,
            trip_days=trip_days,
            destination_restricted=False,
            has_medical_clearance=has_medical_clearance,
        )
        == Decision.MANUAL_REVIEW
    )


@pytest.mark.parametrize(
    ("age", "trip_days", "has_medical_clearance"),
    [
        pytest.param(30, 10, False, id="young, short trip, no clearance"),
        pytest.param(75, 10, True, id="older with clearance, short trip"),
        pytest.param(40, 120, True, id="long trip"),
        pytest.param(80, 200, False, id="older without clearance, long trip"),
    ],
)
def test_declines_restricted_destinations_regardless_of_everything_else(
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
