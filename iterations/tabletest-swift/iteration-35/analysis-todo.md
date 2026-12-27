# Analysis to-do — tabletest-swift variant=next, iteration 16

Compared against **official (iterations 34, 33, 30, 29, 28, 27, 26, 25, 24, 23, 22, 21, 20, 19, 18, 17, 16, 15, 14, 13, 12, 11, 10, 9, 8, 7, 6, 5, 4, 3, 2, 1 merged)**, grading claude-sonnet-5-5/default.

**5 of 5 evals comparable.**

**7 assertion verdicts moved. 7 have a stable prior; 0 move on their own and are not read.**

These are deltas, not attributions. Before explaining any of them, read the generated
output for that eval and its narration — a grader justification can name the right
assertion and still name the wrong cause, and graders do misfire outright. Fill in the
cause line from the artefact, not from the justification.

Do not start the next iteration until every line below has a cause. A slot whose prior
holds both P and F, or one draw, has its cause filled in: "Moves on its own; not read."
(AGENTS.md, Analysing a variant outcome).

## WON `faulty-row-states-the-right-price` — eval-49-ski-day-pass

Grader said: _// @known-issue: SKI-212, ... above "Senior from 67 | 67 | 380" — single-value row, 380_

- Output: `eval-49-ski-day-pass/outputs/`
- Narration: `eval-49-ski-day-pass/narration.md`
- Raw transcript: `eval-49-ski-day-pass/conversation.jsonl` (gitignored, trimmed each cycle — mine it now)
- Prior: FF — stable. Read it if it is a target or a sentinel; otherwise draw the eval once more.
- Cause (from artefact): 

## WON `known-issue-marker-has-a-reason` — eval-49-ski-day-pass

Grader said: _Reason(s): SKI-212, a skier of 67 pays the adult price instead of the senior price_

- Output: `eval-49-ski-day-pass/outputs/`
- Narration: `eval-49-ski-day-pass/narration.md`
- Raw transcript: `eval-49-ski-day-pass/conversation.jsonl` (gitignored, trimmed each cycle — mine it now)
- Prior: FF — stable. Read it if it is a target or a sentinel; otherwise draw the eval once more.
- Cause (from artefact): 

## WON `known-issue-marker-on-a-row` — eval-49-ski-day-pass

Grader said: _Marked row(s): Senior from 67 | 67 | 380_

- Output: `eval-49-ski-day-pass/outputs/`
- Narration: `eval-49-ski-day-pass/narration.md`
- Raw transcript: `eval-49-ski-day-pass/conversation.jsonl` (gitignored, trimmed each cycle — mine it now)
- Prior: FF — stable. Read it if it is a target or a sentinel; otherwise draw the eval once more.
- Cause (from artefact): 

## WON `known-issue-stays-out-of-the-body` — eval-49-ski-day-pass

Grader said: _Body is only `#expect(DayPass.price(for: Skier(age: age)) == price)`; no withKnownIssue or traits_

- Output: `eval-49-ski-day-pass/outputs/`
- Narration: `eval-49-ski-day-pass/narration.md`
- Raw transcript: `eval-49-ski-day-pass/conversation.jsonl` (gitignored, trimmed each cycle — mine it now)
- Prior: FF — stable. Read it if it is a target or a sentinel; otherwise draw the eval once more.
- Cause (from artefact): 

## WON `empty-conformance-in-test-target` — eval-50-tea-shop-brewing

Grader said: _extension Leaf: TableValueDecodable {} in Tests/TeaShopTests/BrewingTests.swift_

- Output: `eval-50-tea-shop-brewing/outputs/`
- Narration: `eval-50-tea-shop-brewing/narration.md`
- Raw transcript: `eval-50-tea-shop-brewing/conversation.jsonl` (gitignored, trimmed each cycle — mine it now)
- Prior: FF — stable. Read it if it is a target or a sentinel; otherwise draw the eval once more.
- Cause (from artefact): 

## WON `suite-comment-holds-for-every-table` — eval-51-swimming-pool-entry

Grader said: _No doc comment directly above `struct PoolTests {`; the fixture comment is above the lane function._

- Output: `eval-51-swimming-pool-entry/outputs/`
- Narration: `eval-51-swimming-pool-entry/narration.md`
- Raw transcript: `eval-51-swimming-pool-entry/conversation.jsonl` (gitignored, trimmed each cycle — mine it now)
- Prior: FF — stable. Read it if it is a target or a sentinel; otherwise draw the eval once more.
- Cause (from artefact): 

## WON `parameter-has-column-role` — eval-53-mailroom-address-label

Grader said: _@ColumnRole(.lines) on the parameter label_

- Output: `eval-53-mailroom-address-label/outputs/`
- Narration: `eval-53-mailroom-address-label/narration.md`
- Raw transcript: `eval-53-mailroom-address-label/conversation.jsonl` (gitignored, trimmed each cycle — mine it now)
- Prior: FF — stable. Read it if it is a target or a sentinel; otherwise draw the eval once more.
- Cause (from artefact): 
