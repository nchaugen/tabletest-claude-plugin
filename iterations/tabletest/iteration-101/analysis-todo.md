# Analysis to-do — tabletest, iteration 101

Compared against **iteration 100**, grading claude-sonnet-5-5/default.

**1 of 1 evals comparable.**

**1 assertion verdict moved. 0 have a stable prior; 1 moves on its own and is not read.**

These are deltas, not attributions. Before explaining any of them, read the generated
output for that eval and its narration — a grader justification can name the right
assertion and still name the wrong cause, and graders do misfire outright. Fill in the
cause line from the artefact, not from the justification.

Do not start the next iteration until every line below has a cause. A slot whose prior
holds both P and F, or one draw, has its cause filled in: "Moves on its own; not read."
(AGENTS.md, Analysing a variant outcome).

## WON `free-time-both-sides` — eval-54-bike-share-fee

Grader said: _30 appears only in the tripwire table with 25; 31 in {31, 60}. Row for 30 is in a separate table_

- Output: `eval-54-bike-share-fee/outputs/`
- Narration: `eval-54-bike-share-fee/narration.md`
- Raw transcript: `eval-54-bike-share-fee/conversation.jsonl` (gitignored, trimmed each cycle — mine it now)
- Prior: F
- Cause (from artefact): Moves on its own; not read.
