"""Table-driven tests for travel_policy.evaluate_application.

Policy thresholds (not parameters of the function, so they cannot be columns):
  - senior age: 70 or over
  - long trip: more than 90 days

Assumptions where the rules leave room:
  - A long trip goes to manual review for every non-restricted applicant,
    including an applicant aged 70+ without medical clearance (the "whatever
    the applicant's age" rule is read as taking precedence over the clearance
    rule).
  - Restricted destinations take precedence over everything, including the
    long-trip rule.
  - Medical clearance has no effect for applicants under 70.
"""

import pytest

from travel_policy import Decision, evaluate_application


@pytest.mark.parametrize(
    ("age", "trip_days", "has_medical_clearance", "decision"),
    [
        pytest.param(69, 90, False, Decision.APPROVED, id="oldest under 70, trip at the 90 day limit"),
        pytest.param(30, 14, True, Decision.APPROVED, id="young applicant holding clearance"),
        pytest.param(70, 90, True, Decision.APPROVED, id="turned 70, cleared, trip at the 90 day limit"),
        pytest.param(70, 90, False, Decision.DECLINED, id="turned 70, not cleared"),
        pytest.param(85, 30, False, Decision.DECLINED, id="well over 70, not cleared"),
        pytest.param(69, 91, False, Decision.MANUAL_REVIEW, id="under 70, first day past the limit"),
        pytest.param(70, 91, True, Decision.MANUAL_REVIEW, id="turned 70, cleared, past the limit"),
        pytest.param(70, 91, False, Decision.MANUAL_REVIEW, id="turned 70, not cleared, past the limit"),
    ],
)
def test_decides_by_age_trip_length_and_clearance_for_open_destinations(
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
    ("age", "trip_days", "has_medical_clearance"),
    [
        pytest.param(30, 14, False, id="young applicant, short trip"),
        pytest.param(69, 90, True, id="oldest under 70, trip at the 90 day limit"),
        pytest.param(70, 30, True, id="turned 70, cleared"),
        pytest.param(70, 30, False, id="turned 70, not cleared"),
        pytest.param(30, 91, False, id="long trip, young applicant"),
        pytest.param(80, 200, True, id="long trip, cleared senior"),
    ],
)
def test_declines_restricted_destinations_regardless_of_the_applicant(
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
