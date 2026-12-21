# Analysis to-do — tabletest-swift variant=next, iteration 13

Compared against **official (iterations 26, 25, 24, 23, 22, 21, 20, 19, 18, 17, 16, 15, 14, 13, 12, 11, 10, 9, 8, 7, 6, 5, 4, 3, 2, 1 merged)**, grading claude-sonnet-5-5/default.

**3 of 3 evals comparable.**

**2 assertion verdicts moved. 0 have a stable prior; 2 move on their own and are not read.**

These are deltas, not attributions. Before explaining any of them, read the generated
output for that eval and its narration — a grader justification can name the right
assertion and still name the wrong cause, and graders do misfire outright. Fill in the
cause line from the artefact, not from the justification.

Do not start the next iteration until every line below has a cause. A slot whose prior
holds both P and F, or one draw, has its cause filled in: "Moves on its own; not read."
(AGENTS.md, Analysing a variant outcome).

## WON `rejection-stays-its-own-test` — eval-36-bowling-lanes-convert

Grader said: _Separate @TableTest rejectsABookingWithoutHours: "Booking without hours ... | 0 | ... | noHours" and a blank Rejected? on the 1-hour row_

- Output: `eval-36-bowling-lanes-convert/outputs/`
- Narration: `eval-36-bowling-lanes-convert/narration.md`
- Raw transcript: `eval-36-bowling-lanes-convert/conversation.jsonl` (gitignored, trimmed each cycle — mine it now)
- Prior: F
- Cause (from artefact): Read: a target of the change (field item 4). The zero-hours case is the table 'rejectsABookingWithoutHours' with a `Rejected?` column and two rows: 'Shortest valid booking' (1 hour, blank) and 'Booking without hours' (0 hours, `noHours`). The narration: 'I made this its own table because a rejection is a separate rule. It has a 1-hour accepted row beside the 0-hour row'. The rewritten passage of *Expressing a Rejection* fired; the baseline kept a plain `@Test`.

## WON `exception-case-separated` — eval-41-hotel-cancellation-routing

Grader said: _Separate table with 'Rejected?' column: 'Day of check-in | 0 |' blank; '-1 | stayAlreadyStarted'_

- Output: `eval-41-hotel-cancellation-routing/outputs/`
- Narration: `eval-41-hotel-cancellation-routing/narration.md`
- Raw transcript: `eval-41-hotel-cancellation-routing/conversation.jsonl` (gitignored, trimmed each cycle — mine it now)
- Prior: F
- Cause (from artefact): Read: a target of the change (field item 4). The started-stay case is the table 'Rejects cancellation once the stay has started' with 'Day of check-in | 0 | (blank)' and 'Day after check-in | -1 | stayAlreadyStarted'. The narration: 'leaning toward a separate rejection table with a "Rejected?" column, placing the last accepted case beside the rejected one', which is the wording of the new passage. In iteration-12 the table had rejected rows only; the accepted row is new.
