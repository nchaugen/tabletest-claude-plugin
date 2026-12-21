# Analysis to-do — tabletest-swift variant=next, iteration 8

Compared against **official (iterations 22, 21, 20, 19, 18, 17, 16, 15, 14, 13, 12, 11, 10, 9, 8, 7, 6, 5, 4, 3, 2, 1 merged)**, grading claude-sonnet-5-5/default.

**7 of 7 evals comparable.**

**2 assertion verdicts moved.**

These are deltas, not attributions. Before explaining any of them, read the generated
output for that eval and its narration — a grader justification can name the right
assertion and still name the wrong cause, and graders do misfire outright. Fill in the
cause line from the artefact, not from the justification.

Do not start the next iteration until every line below has a cause.

## WON `irrelevant-input-is-a-value-set` — eval-39-playlist-screen-columns

Grader said: _Order is '{recentlyAdded, artist}' in the library table; unread rules '{0, 1}' where irrelevant_

- Output: `eval-39-playlist-screen-columns/outputs/`
- Narration: `eval-39-playlist-screen-columns/narration.md`
- Raw transcript: `eval-39-playlist-screen-columns/conversation.jsonl` (gitignored, trimmed each cycle — mine it now)
- Cause (from artefact): Real. The library table holds `Order` as `{recentlyAdded, artist}` in all 4 rows and the playlist table holds `Unread Rules` as `{0, 1}` in 2 rows. Prior FF. The table also has the crossing row 'Playlist left without a rule'. The agent crossed the two input columns of rule 01b; one draw, so not credited to an edit.

## LOST `scenario-names-describe-conditions` — eval-40-parcel-locker-rules

Grader said: _'Already blocked, any code typed' sits beside a Result? cell of `blocked`; the name repeats that value_

- Output: `eval-40-parcel-locker-rules/outputs/`
- Narration: `eval-40-parcel-locker-rules/narration.md`
- Raw transcript: `eval-40-parcel-locker-rules/conversation.jsonl` (gitignored, trimmed each cycle — mine it now)
- Cause (from artefact): Real fault, the first of the three in rule 12. The name 'Already blocked, any code typed' has the word 'blocked' beside a `Result?` cell of `blocked`; the word describes the state the row starts in. The narration says the names 'describe the situation rather than the expected result', so the agent applied the rule and did not see the start state as a fault. Prior PP. Sentinel lost once: redrawn as iteration 9.
