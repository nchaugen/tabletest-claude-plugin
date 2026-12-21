# Analysis to-do — table-driven-testing, iteration 18

Compared against **iteration 17**, grading claude-sonnet-5-5/default.

## ⚠️ Partial comparison

**1 of 5 evals comparable.** The rest were excluded from them:

- `eval-32-baggage-fees-py` — the baseline never ran this eval; there is nothing to compare against
- `eval-33-library-fees-py` — the baseline never ran this eval; there is nothing to compare against
- `eval-34-hotel-cancellation-swift` — the baseline never ran this eval; there is nothing to compare against
- `eval-35-cinema-tickets-routing` — the baseline never ran this eval; there is nothing to compare against

**3 assertion verdicts moved.**

These are deltas, not attributions. Before explaining any of them, read the generated
output for that eval and its narration — a grader justification can name the right
assertion and still name the wrong cause, and graders do misfire outright. Fill in the
cause line from the artefact, not from the justification.

Do not start the next iteration until every line below has a cause.

## WON `concerns-decomposed` — eval-31-travel-insurance-py

Grader said: _Four tests, one each for restricted destination, trip-limit routing, long-trip precedence and age/clearance._

- Output: `eval-31-travel-insurance-py/outputs/`
- Narration: `eval-31-travel-insurance-py/narration.md`
- Raw transcript: `eval-31-travel-insurance-py/conversation.jsonl` (gitignored, trimmed each cycle — mine it now)
- Cause (from artefact): Repair check (skill `65c231ce`, without the rule 04 paragraph). Four tests, one for each rule. With iteration 19 the rules are apart in 2 of 2 draws, against 2 of 5 before the repair.

## WON `separates-age-duration-destination` — eval-31-travel-insurance-py

Grader said: _Separate tests: test_declines_restricted_destination..., test_routes_trips_past_the_limit..., test_requires_medical_clearance..._

- Output: `eval-31-travel-insurance-py/outputs/`
- Narration: `eval-31-travel-insurance-py/narration.md`
- Raw transcript: `eval-31-travel-insurance-py/conversation.jsonl` (gitignored, trimmed each cycle — mine it now)
- Cause (from artefact): Same artefact as `concerns-decomposed` above.

## WON `threshold-as-column` — eval-31-travel-insurance-py

Grader said: _Trip table has `max_trip_days` (90) and the age table has `age_limit` (70) beside the actual values._

- Output: `eval-31-travel-insurance-py/outputs/`
- Narration: `eval-31-travel-insurance-py/narration.md`
- Raw transcript: `eval-31-travel-insurance-py/conversation.jsonl` (gitignored, trimmed each cycle — mine it now)
- Cause (from artefact): One draw: a limit column in the trip table. Lost again in iteration 19, so the slot moves on its own. Not a target.
