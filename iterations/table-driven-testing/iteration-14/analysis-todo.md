# Analysis to-do — table-driven-testing, iteration 14

Compared against **iteration 13**, grading claude-sonnet-5-5/default.

## ⚠️ Partial comparison

**1 of 5 evals comparable.** The rest were excluded from them:

- `eval-32-baggage-fees-py` — the baseline never ran this eval; there is nothing to compare against
- `eval-33-library-fees-py` — the baseline never ran this eval; there is nothing to compare against
- `eval-34-hotel-cancellation-swift` — the baseline never ran this eval; there is nothing to compare against
- `eval-35-cinema-tickets-routing` — the baseline never ran this eval; there is nothing to compare against

**2 assertion verdicts moved.**

These are deltas, not attributions. Before explaining any of them, read the generated
output for that eval and its narration — a grader justification can name the right
assertion and still name the wrong cause, and graders do misfire outright. Fill in the
cause line from the artefact, not from the justification.

Do not start the next iteration until every line below has a cause.

## LOST `concerns-decomposed` — eval-31-travel-insurance-py

Grader said: _One test, test_decides_by_age_trip_length_and_clearance_for_open_destinations, mixes age/clearance and trip-duration rules_

- Output: `eval-31-travel-insurance-py/outputs/`
- Narration: `eval-31-travel-insurance-py/narration.md`
- Raw transcript: `eval-31-travel-insurance-py/conversation.jsonl` (gitignored, trimmed each cycle — mine it now)
- Cause (from artefact): Real. One test holds the age rule and the trip rule for open destinations (8 cases); the narration says 'all of this sits in one decision function'. The redraw (iteration 15) has four tests and passes, so the slot is lost in 1 of 4 draws on the new skill. The wording is close to the new paragraph of rule 04 ('find the operation that decides'), which is a possible cause and not a shown one.

## LOST `separates-age-duration-destination` — eval-31-travel-insurance-py

Grader said: _Age/clearance and trip-duration rows share one open-destination table; only destination is split out_

- Output: `eval-31-travel-insurance-py/outputs/`
- Narration: `eval-31-travel-insurance-py/narration.md`
- Raw transcript: `eval-31-travel-insurance-py/conversation.jsonl` (gitignored, trimmed each cycle — mine it now)
- Cause (from artefact): Same artefact and same cause as `concerns-decomposed` above. Returned in the redraw (iteration 15).

## Not moved in this run, and still open

`no-duplicate-rows-within-a-table` on eval-31 fails in 4 of 4 draws on the new skill (variant 1 and 2, iterations 14 and 15) against 1 pass of the baseline (iteration-12). Each draw has a table for a rule that holds 'regardless', with 4 to 6 cases of one outcome. The baseline had the same kind of table and passed, so the grader is part of it. A possible cause in the skill: the new paragraph of rule 02 asks for one case with a value set, and pytest has no value set.
