"""Table-driven tests for evaluate_application.

Assumptions (the rules leave these open):
- Precedence: restricted destination > trip over 90 days > age/clearance.
  So a restricted destination is DECLINED even on a long trip, and a long trip
  is MANUAL_REVIEW even for an applicant aged 70+ without medical clearance.
- "Approved only if they have medical clearance" means an applicant aged 70+
  without clearance is DECLINED (not sent to manual review).
- Medical clearance has no effect on applicants under 70.
- Age 70 is "70 or over"; a trip of exactly 90 days is "at most 90 days".
- Inputs not under test are held at a plain valid value: age 40, 10 days,
  unrestricted destination, no medical clearance.
"""

import pytest

from travel_policy import Decision, evaluate_application


@pytest.mark.parametrize(
    ("age", "trip_days", "has_medical_clearance"),
    [
        pytest.param(40, 10, False, id="ordinary short trip"),
        pytest.param(75, 10, True, id="older applicant with clearance"),
        pytest.param(75, 120, False, id="older applicant, long trip, no clearance"),
        pytest.param(40, 120, True, id="long trip"),
    ],
)
def test_declines_restricted_destination_regardless_of_other_inputs(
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
    ("trip_days", "max_trip_days", "decision"),
    [
        pytest.param(1, 90, Decision.APPROVED, id="shortest trip"),
        pytest.param(90, 90, Decision.APPROVED, id="at the trip limit"),
        pytest.param(91, 90, Decision.MANUAL_REVIEW, id="just past the trip limit"),
    ],
)
def test_routes_trips_past_the_limit_to_manual_review(trip_days, max_trip_days, decision):
    # max_trip_days is documentation of the threshold; the function does not take it.
    assert max_trip_days == 90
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
    ("age", "has_medical_clearance"),
    [
        pytest.param(18, False, id="young adult"),
        pytest.param(69, True, id="just under the age limit"),
        pytest.param(70, True, id="at the age limit"),
        pytest.param(95, False, id="very old applicant"),
    ],
)
def test_sends_long_trips_to_manual_review_regardless_of_age_and_clearance(
    age, has_medical_clearance
):
    decision = evaluate_application(
        age=age,
        trip_days=91,
        destination_restricted=False,
        has_medical_clearance=has_medical_clearance,
    )
    assert decision == Decision.MANUAL_REVIEW


@pytest.mark.parametrize(
    ("age", "age_limit", "has_medical_clearance", "decision"),
    [
        pytest.param(69, 70, False, Decision.APPROVED, id="just under the age limit"),
        pytest.param(70, 70, False, Decision.DECLINED, id="at the age limit, no clearance"),
        pytest.param(70, 70, True, Decision.APPROVED, id="at the age limit, with clearance"),
        pytest.param(69, 70, True, Decision.APPROVED, id="under the age limit, with clearance"),
        pytest.param(85, 70, False, Decision.DECLINED, id="well over the age limit, no clearance"),
        pytest.param(85, 70, True, Decision.APPROVED, id="well over the age limit, with clearance"),
    ],
)
def test_requires_medical_clearance_from_applicants_at_the_age_limit(
    age, age_limit, has_medical_clearance, decision
):
    # age_limit is documentation of the threshold; the function does not take it.
    assert age_limit == 70
    assert (
        evaluate_application(
            age=age,
            trip_days=10,
            destination_restricted=False,
            has_medical_clearance=has_medical_clearance,
        )
        == decision
    )
