"""Table-driven tests for the travel insurance application decision.

Assumptions (the rules leave these open):
- Precedence: restricted destination > trip over 90 days > age/clearance.
  So a long trip by an applicant aged 70+ without clearance goes to manual
  review, not decline.
- An applicant aged 70+ without medical clearance on a trip of at most
  90 days is DECLINED ("approved only if" implies not approved; the rules
  name no other outcome for this case).
- Limits are inclusive as stated: 69 is under 70; 90 days is "at most 90".
"""

import pytest

from travel_policy import Decision, evaluate_application


@pytest.mark.parametrize(
    ("age", "trip_days", "has_medical_clearance"),
    [
        pytest.param(30, 7, False, id="short trip by young applicant"),
        pytest.param(30, 7, True, id="short trip with clearance"),
        pytest.param(75, 7, True, id="older applicant with clearance"),
        pytest.param(75, 7, False, id="older applicant without clearance"),
        pytest.param(30, 120, False, id="long trip by young applicant"),
        pytest.param(75, 120, True, id="long trip by older applicant"),
    ],
)
def test_declines_restricted_destination_regardless_of_other_inputs(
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
    ("trip_days", "decision"),
    [
        pytest.param(1, Decision.APPROVED, id="shortest trip"),
        pytest.param(90, Decision.APPROVED, id="at the trip limit"),
        pytest.param(91, Decision.MANUAL_REVIEW, id="just past the trip limit"),
    ],
)
def test_routes_trips_over_ninety_days_to_manual_review(trip_days, decision):
    # Applicant held at a valid young age, unrestricted destination.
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
        pytest.param(69, True, id="oldest applicant under the age limit"),
        pytest.param(70, False, id="at the age limit without clearance"),
        pytest.param(70, True, id="at the age limit with clearance"),
        pytest.param(95, False, id="very old applicant without clearance"),
    ],
)
def test_routes_long_trips_to_manual_review_regardless_of_age(
    age, has_medical_clearance
):
    assert (
        evaluate_application(
            age=age,
            trip_days=91,
            destination_restricted=False,
            has_medical_clearance=has_medical_clearance,
        )
        == Decision.MANUAL_REVIEW
    )


@pytest.mark.parametrize(
    ("age", "has_medical_clearance", "decision"),
    [
        pytest.param(69, False, Decision.APPROVED, id="just under the age limit"),
        pytest.param(69, True, Decision.APPROVED, id="under the age limit with clearance"),
        pytest.param(70, False, Decision.DECLINED, id="at the age limit without clearance"),
        pytest.param(70, True, Decision.APPROVED, id="at the age limit with clearance"),
        pytest.param(85, False, Decision.DECLINED, id="well over the age limit without clearance"),
        pytest.param(85, True, Decision.APPROVED, id="well over the age limit with clearance"),
    ],
)
def test_requires_medical_clearance_from_age_seventy(
    age, has_medical_clearance, decision
):
    # Trip held at 7 days (within the limit), unrestricted destination.
    assert (
        evaluate_application(
            age=age,
            trip_days=7,
            destination_restricted=False,
            has_medical_clearance=has_medical_clearance,
        )
        == decision
    )
