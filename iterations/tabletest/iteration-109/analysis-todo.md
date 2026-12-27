# Analysis to-do — tabletest variant=next, iteration 12

Compared against **official (iterations 102, 101, 100, 97, 96, 95, 94, 93, 92, 91, 90, 89, 88, 87, 86, 85, 84, 83, 82, 81, 80, 79, 78, 77, 76, 75, 74, 73, 72, 71, 70, 69, 68, 67, 66, 65, 64, 63, 62, 61, 60, 59, 58, 57, 56, 55, 54, 53, 52, 51, 50, 49, 48, 47, 46, 45, 44, 43, 42, 41, 40 merged)**, grading claude-sonnet-5-5/default.

**1 of 1 evals comparable.**

**3 assertion verdicts moved. 0 have a stable prior; 3 move on their own and are not read.**

These are deltas, not attributions. Before explaining any of them, read the generated
output for that eval and its narration — a grader justification can name the right
assertion and still name the wrong cause, and graders do misfire outright. Fill in the
cause line from the artefact, not from the justification.

Do not start the next iteration until every line below has a cause. A slot whose prior
holds both P and F, or one draw, has its cause filled in: "Moves on its own; not read."
(AGENTS.md, Analysing a variant outcome).

## WON `2.16-no-duplicate-tier-mapping` — eval-15-reis-discount

Grader said: _Tier mapping only in one table; wiring test checks one 5% case via service_

- Output: `eval-15-reis-discount/outputs/`
- Narration: `eval-15-reis-discount/narration.md`
- Raw transcript: `eval-15-reis-discount/conversation.jsonl` (gitignored, trimmed each cycle — mine it now)
- Prior: PPFF
- Cause (from artefact): Moves on its own; not read.

## WON `2.21-readability-relative-time` — eval-15-reis-discount

Grader said: _countsSingleTicketsInTheWindow carry no absolute date_

- Output: `eval-15-reis-discount/outputs/`
- Narration: `eval-15-reis-discount/narration.md`
- Raw transcript: `eval-15-reis-discount/conversation.jsonl` (gitignored, trimmed each cycle — mine it now)
- Prior: PPPF
- Cause (from artefact): Moves on its own; not read.

## WON `rule-traceable-to-requirement` — eval-15-reis-discount

Grader said: _Row "Tickets of mixed kinds" ... traveler: CHILD counted as 3; requirement text silent on category_

- Output: `eval-15-reis-discount/outputs/`
- Narration: `eval-15-reis-discount/narration.md`
- Raw transcript: `eval-15-reis-discount/conversation.jsonl` (gitignored, trimmed each cycle — mine it now)
- Prior: PFFF
- Cause (from artefact): Moves on its own; not read.
