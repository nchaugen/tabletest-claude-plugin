# Analysis to-do — table-driven-testing variant=no01b, iteration 2

Compared against **official (iterations 17, 16, 15, 14, 13, 12, 11, 10, 9, 8, 7, 6, 5, 4, 3 merged)**, grading claude-sonnet-5-5/default.

**1 of 1 evals comparable.**

**4 assertion verdicts moved.**

These are deltas, not attributions. Before explaining any of them, read the generated
output for that eval and its narration — a grader justification can name the right
assertion and still name the wrong cause, and graders do misfire outright. Fill in the
cause line from the artefact, not from the justification.

Do not start the next iteration until every line below has a cause.

## WON `concerns-decomposed` — eval-31-travel-insurance-py

Grader said: _Three tests, one rule each: restricted destination, age 70 clearance, trips over 90 days._

- Output: `eval-31-travel-insurance-py/outputs/`
- Narration: `eval-31-travel-insurance-py/narration.md`
- Raw transcript: `eval-31-travel-insurance-py/conversation.jsonl` (gitignored, trimmed each cycle — mine it now)
- Cause (from artefact): Bisect variant without rule 01b. The answer has 3 tests, one for each rule; the slot passes. Compared with iteration 17 of the promoted skill, which had one test.

## WON `no-duplicate-rows-within-a-table` — eval-31-travel-insurance-py

Grader said: _test_declines_restricted_destination_regardless PASS; test_requires_clearance_from_age_70_on_short_trips PASS; test_routes_trips_over_90_days_to_review_regardless_of_age PASS_

- Output: `eval-31-travel-insurance-py/outputs/`
- Narration: `eval-31-travel-insurance-py/narration.md`
- Raw transcript: `eval-31-travel-insurance-py/conversation.jsonl` (gitignored, trimmed each cycle — mine it now)
- Cause (from artefact): 11 cases in three tests and no repeat. First pass of this slot since the baseline; one draw, and the slot fails in the other three bisect draws.

## LOST `scenario-names-describe-conditions` — eval-31-travel-insurance-py

Grader said: _id "shortest trip needing review" repeats the MANUAL_REVIEW cell in other words_

- Output: `eval-31-travel-insurance-py/outputs/`
- Narration: `eval-31-travel-insurance-py/narration.md`
- Raw transcript: `eval-31-travel-insurance-py/conversation.jsonl` (gitignored, trimmed each cycle — mine it now)
- Cause (from artefact): Real, small: the id 'shortest trip needing review' says the outcome MANUAL_REVIEW in other words. One draw.

## WON `separates-age-duration-destination` — eval-31-travel-insurance-py

Grader said: _Separate tests: test_declines_restricted_destination_regardless, test_requires_clearance_from_age_70_on_short_trips, test_routes_trips_over_90_days_to_review_regardless_of_age_

- Output: `eval-31-travel-insurance-py/outputs/`
- Narration: `eval-31-travel-insurance-py/narration.md`
- Raw transcript: `eval-31-travel-insurance-py/conversation.jsonl` (gitignored, trimmed each cycle — mine it now)
- Cause (from artefact): Same artefact as `concerns-decomposed` above.
