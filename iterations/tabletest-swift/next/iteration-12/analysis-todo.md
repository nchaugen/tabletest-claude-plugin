# Analysis to-do — tabletest-swift variant=next, iteration 12

Compared against **official (iterations 26, 25, 24, 23, 22, 21, 20, 19, 18, 17, 16, 15, 14, 13, 12, 11, 10, 9, 8, 7, 6, 5, 4, 3, 2, 1 merged)**, grading claude-sonnet-5-5/default.

**10 of 10 evals comparable.**

**3 assertion verdicts moved. 2 have a stable prior; 1 moves on its own and is not read.**

These are deltas, not attributions. Before explaining any of them, read the generated
output for that eval and its narration — a grader justification can name the right
assertion and still name the wrong cause, and graders do misfire outright. Fill in the
cause line from the artefact, not from the justification.

Do not start the next iteration until every line below has a cause. A slot whose prior
holds both P and F, or one draw, has its cause filled in: "Moves on its own; not read."
(AGENTS.md, Analysing a variant outcome).

## LOST `rejection-stays-its-own-test` — eval-36-bowling-lanes-convert

Grader said: _Rejection became a @TableTest with "Rejected?" column and errorThrown helper, not #expect(throws:)_

- Output: `eval-36-bowling-lanes-convert/outputs/`
- Narration: `eval-36-bowling-lanes-convert/narration.md`
- Raw transcript: `eval-36-bowling-lanes-convert/conversation.jsonl` (gitignored, trimmed each cycle — mine it now)
- Prior: PPP — stable. Read it if it is a target or a sentinel; otherwise draw the eval once more.
- Cause (from artefact): Read: a target of the change (field item 4). The single rejection is a table 'Rejects a booking without hours' with a `Rejected?` column and two rows: 'One hour is enough' (blank) and 'No hours at all | {0, -1} | noHours'. The new sentence 'a rule that a reader of the report needs is a table, also with one or two rows' fired; the slot asks for a plain `@Test` with `#expect(throws:)`, which *Expressing a Rejection* still says. The skill now holds both instructions.

## LOST `scenario-names-describe-conditions` — eval-40-parcel-locker-rules

Grader said: _'Parcel blocked earlier' sits beside a Result? cell of 'blocked', so the name repeats the expected value._

- Output: `eval-40-parcel-locker-rules/outputs/`
- Narration: `eval-40-parcel-locker-rules/narration.md`
- Raw transcript: `eval-40-parcel-locker-rules/conversation.jsonl` (gitignored, trimmed each cycle — mine it now)
- Prior: PPFPP
- Cause (from artefact): Moves on its own; not read.

## LOST `exception-case-separated` — eval-41-hotel-cancellation-routing

Grader said: _Separate func uses #expect(throws: rejected) via a TableTest with a Rejected? column, not #expect(throws:) with a literal in a plain @Test_

- Output: `eval-41-hotel-cancellation-routing/outputs/`
- Narration: `eval-41-hotel-cancellation-routing/narration.md`
- Raw transcript: `eval-41-hotel-cancellation-routing/conversation.jsonl` (gitignored, trimmed each cycle — mine it now)
- Prior: PPP — stable. Read it if it is a target or a sentinel; otherwise draw the eval once more.
- Cause (from artefact): Read: same cause as eval-36. The narration: 'weighing whether a single rejected case justifies a full table or just a plain test, and I'm leaning toward one table row'. The table has one row with `Rejected?` = `stayAlreadyStarted` and a value set of booking values; it has no accepted row, so its outcome column is constant. Two evals moved the same way on one draw, both PPP before.
