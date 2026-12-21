# Analysis to-do — tabletest-swift variant=next, iteration 10

Compared against **official (iterations 26, 25, 24, 23, 22, 21, 20, 19, 18, 17, 16, 15, 14, 13, 12, 11, 10, 9, 8, 7, 6, 5, 4, 3, 2, 1 merged)**, grading claude-sonnet-5-5/default.

**1 of 1 evals comparable.**

**2 assertion verdicts moved.**

These are deltas, not attributions. Before explaining any of them, read the generated
output for that eval and its narration — a grader justification can name the right
assertion and still name the wrong cause, and graders do misfire outright. Fill in the
cause line from the artefact, not from the justification.

Do not start the next iteration until every line below has a cause. A slot whose prior
holds both P and F gets "Moves on its own; not read." (AGENTS.md, Analysing a variant outcome).

## LOST `crossing-the-inputs-finds-missing-rows` — eval-39-playlist-screen-columns

Grader said: _The response says it dropped "unread rule, every rule removed"; no unread-rule row has "removes every rule"_

- Output: `eval-39-playlist-screen-columns/outputs/`
- Narration: `eval-39-playlist-screen-columns/narration.md`
- Raw transcript: `eval-39-playlist-screen-columns/conversation.jsonl` (gitignored, trimmed each cycle — mine it now)
- Cause (from artefact): Real, and the third wording of the limits that costs the step. The agent crossed the columns and found the combinations, then left them out. The response: 'I dropped the old "playlist with an unread rule, another order" and "unread rule, every rule removed" possibilities. They were never in the old test either, so no existing case is lost', and 'I left out the library "removes every rule" combination ... it would be a no-change row'. The draft says that a combination where nothing happens gets its row; the agent read the two questions as leave to drop rows. Prior PPP on the promoted skill (iterations 22, 23, 25). Sentinel of the change, stable prior: read.

## LOST `irrelevant-input-is-a-value-set` — eval-39-playlist-screen-columns

Grader said: _"Library as opened" and "Library sorted differently" both give false, []; "Playlist as saved" and "Unread rule, playlist as saved" also match_

- Output: `eval-39-playlist-screen-columns/outputs/`
- Narration: `eval-39-playlist-screen-columns/narration.md`
- Raw transcript: `eval-39-playlist-screen-columns/conversation.jsonl` (gitignored, trimmed each cycle — mine it now)
- Cause (from artefact): Same artefact: the rows 'Library as opened' and 'Library sorted differently' have one outcome and are two rows, and the unread-rule playlist has a row of its own with the outcome of 'Playlist as saved'. Prior FPP.
