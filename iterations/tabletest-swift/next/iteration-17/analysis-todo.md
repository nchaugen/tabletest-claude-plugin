# Analysis to-do — tabletest-swift variant=next, iteration 17

Compared against **official (iterations 34, 33, 30, 29, 28, 27, 26, 25, 24, 23, 22, 21, 20, 19, 18, 17, 16, 15, 14, 13, 12, 11, 10, 9, 8, 7, 6, 5, 4, 3, 2, 1 merged)**, grading claude-sonnet-5-5/default.

**10 of 10 evals comparable.**

**3 assertion verdicts moved. 1 has a stable prior; 2 move on their own and are not read.**

These are deltas, not attributions. Before explaining any of them, read the generated
output for that eval and its narration — a grader justification can name the right
assertion and still name the wrong cause, and graders do misfire outright. Fill in the
cause line from the artefact, not from the justification.

Do not start the next iteration until every line below has a cause. A slot whose prior
holds both P and F, or one draw, has its cause filled in: "Moves on its own; not read."
(AGENTS.md, Analysing a variant outcome).

## WON `price-tests-become-one-table` — eval-36-bowling-lanes-convert

Grader said: _"Three cases are new: 3 hours, 4 hours, and a valid 1-hour booking." and "The old 5-hour case is kept in the `{4, 5}` value set."_

- Output: `eval-36-bowling-lanes-convert/outputs/`
- Narration: `eval-36-bowling-lanes-convert/narration.md`
- Raw transcript: `eval-36-bowling-lanes-convert/conversation.jsonl` (gitignored, trimmed each cycle — mine it now)
- Prior: PF
- Cause (from artefact): Moves on its own; not read.

## WON `irrelevant-input-is-a-value-set` — eval-39-playlist-screen-columns

Grader said: _Order is "{recentlyAdded, artist}" in the library table; unread state is a value set only on rows where it doesn't change the actions_

- Output: `eval-39-playlist-screen-columns/outputs/`
- Narration: `eval-39-playlist-screen-columns/narration.md`
- Raw transcript: `eval-39-playlist-screen-columns/conversation.jsonl` (gitignored, trimmed each cycle — mine it now)
- Prior: FFPPF
- Cause (from artefact): Moves on its own; not read.

## LOST `scenario-names-add-to-the-row` — eval-42-dog-daycare-admission

Grader said: _"Puppy with the first vaccination", "Puppy with the second vaccination", "Adult with a booster"_

- Output: `eval-42-dog-daycare-admission/outputs/`
- Narration: `eval-42-dog-daycare-admission/narration.md`
- Raw transcript: `eval-42-dog-daycare-admission/conversation.jsonl` (gitignored, trimmed each cycle — mine it now)
- Prior: PPPPP — stable. Read it if it is a target or a sentinel; otherwise draw the eval once more.
- Cause (from artefact): Grader noise, not the variant. Three gradings of this stored answer gave F, P, F with the same names quoted (`Puppy with the first vaccination`, `Adult with a booster`). `iteration-29` passed the names `Puppy with a single vaccination` and `Puppy with a second vaccination`. The second draw, `next/iteration-18`, passes 12/12. The variant changes no text on scenario names.
