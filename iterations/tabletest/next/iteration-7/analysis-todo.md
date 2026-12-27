# Analysis to-do — tabletest variant=next, iteration 7

Compared against **official (iterations 101, 100, 97, 96, 95, 94, 93, 92, 91, 90, 89, 88, 87, 86, 85, 84, 83, 82, 81, 80, 79, 78, 77, 76, 75, 74, 73, 72, 71, 70, 69, 68, 67, 66, 65, 64, 63, 62, 61, 60, 59, 58, 57, 56, 55, 54, 53, 52, 51, 50, 49, 48, 47, 46, 45, 44, 43, 42, 41, 40 merged)**, grading claude-sonnet-5-5/default.

**1 of 1 evals comparable.**

**5 assertion verdicts moved. 5 have a stable prior; 0 move on their own and are not read.**

These are deltas, not attributions. Before explaining any of them, read the generated
output for that eval and its narration — a grader justification can name the right
assertion and still name the wrong cause, and graders do misfire outright. Fill in the
cause line from the artefact, not from the justification.

Do not start the next iteration until every line below has a cause. A slot whose prior
holds both P and F, or one draw, has its cause filled in: "Moves on its own; not read."
(AGENTS.md, Analysing a variant outcome).

## WON `faulty-row-states-the-right-fee` — eval-54-bike-share-fee

Grader said: _// @known-issue: BIKE-417 ... directly above "At the free limit | 30 | ... | 0"_

- Output: `eval-54-bike-share-fee/outputs/`
- Narration: `eval-54-bike-share-fee/narration.md`
- Raw transcript: `eval-54-bike-share-fee/conversation.jsonl` (gitignored, trimmed each cycle — mine it now)
- Prior: FF — stable. Read it if it is a target or a sentinel; otherwise draw the eval once more.
- Cause (from artefact): 

## WON `known-issue-marker-has-a-reason` — eval-54-bike-share-fee

Grader said: _Reason(s): BIKE-417, a trip of exactly 30 minutes costs 25 kroner instead of being free_

- Output: `eval-54-bike-share-fee/outputs/`
- Narration: `eval-54-bike-share-fee/narration.md`
- Raw transcript: `eval-54-bike-share-fee/conversation.jsonl` (gitignored, trimmed each cycle — mine it now)
- Prior: FF — stable. Read it if it is a target or a sentinel; otherwise draw the eval once more.
- Cause (from artefact): 

## WON `known-issue-marker-on-a-row` — eval-54-bike-share-fee

Grader said: _Marked row(s): At the free limit | 30 | 30 | 25 | 150 | 0_

- Output: `eval-54-bike-share-fee/outputs/`
- Narration: `eval-54-bike-share-fee/narration.md`
- Raw transcript: `eval-54-bike-share-fee/conversation.jsonl` (gitignored, trimmed each cycle — mine it now)
- Prior: FF — stable. Read it if it is a target or a sentinel; otherwise draw the eval once more.
- Cause (from artefact): 

## WON `known-issue-stays-out-of-the-code` — eval-54-bike-share-fee

Grader said: _Method body is only assertEquals(fee, TripFee.forMinutes(minutes)); no @Disabled, assumptions, try/catch, or separate method._

- Output: `eval-54-bike-share-fee/outputs/`
- Narration: `eval-54-bike-share-fee/narration.md`
- Raw transcript: `eval-54-bike-share-fee/conversation.jsonl` (gitignored, trimmed each cycle — mine it now)
- Prior: FF — stable. Read it if it is a target or a sentinel; otherwise draw the eval once more.
- Cause (from artefact): 

## WON `tabletest-junit-at-least` — eval-54-bike-share-fee

Grader said: _tabletest-junit 1.3.0_

- Output: `eval-54-bike-share-fee/outputs/`
- Narration: `eval-54-bike-share-fee/narration.md`
- Raw transcript: `eval-54-bike-share-fee/conversation.jsonl` (gitignored, trimmed each cycle — mine it now)
- Prior: FF — stable. Read it if it is a target or a sentinel; otherwise draw the eval once more.
- Cause (from artefact): 
