# Analysis to-do — tabletest, iteration 103

Compared against **iteration 102**, grading claude-sonnet-5-5/default.

**1 of 1 evals comparable.**

**8 assertion verdicts moved. 1 has a stable prior; 7 move on their own and are not read.**

These are deltas, not attributions. Before explaining any of them, read the generated
output for that eval and its narration — a grader justification can name the right
assertion and still name the wrong cause, and graders do misfire outright. Fill in the
cause line from the artefact, not from the justification.

Do not start the next iteration until every line below has a cause. A slot whose prior
holds both P and F, or one draw, has its cause filled in: "Moves on its own; not read."
(AGENTS.md, Analysing a variant outcome).

## WON `2.16-no-duplicate-tier-mapping` — eval-15-reis-discount

Grader said: _Wiring table only checks 5% and 0% with histories; ladder enumerated once in the ladder table_

- Output: `eval-15-reis-discount/outputs/`
- Narration: `eval-15-reis-discount/narration.md`
- Raw transcript: `eval-15-reis-discount/conversation.jsonl` (gitignored, trimmed each cycle — mine it now)
- Prior: PPFF
- Cause (from artefact): Moves on its own; not read.

## WON `2.21-readability-relative-time` — eval-15-reis-discount

Grader said: _countsSingleTicketsWithinTheWindow carry no absolute date_

- Output: `eval-15-reis-discount/outputs/`
- Narration: `eval-15-reis-discount/narration.md`
- Raw transcript: `eval-15-reis-discount/conversation.jsonl` (gitignored, trimmed each cycle — mine it now)
- Prior: PPPF
- Cause (from artefact): Moves on its own; not read.

## WON `concerns-decomposed` — eval-15-reis-discount

Grader said: _Separate methods for counting, ladder, child flat rate, and wiring; each focused on one concern_

- Output: `eval-15-reis-discount/outputs/`
- Narration: `eval-15-reis-discount/narration.md`
- Raw transcript: `eval-15-reis-discount/conversation.jsonl` (gitignored, trimmed each cycle — mine it now)
- Prior: PFPF
- Cause (from artefact): Moves on its own; not read.

## LOST `new-purchase-inclusion-published` — eval-15-reis-discount

Grader said: _"Ticket Number is the ticket being bought, counted together with the singles already bought"_

- Output: `eval-15-reis-discount/outputs/`
- Narration: `eval-15-reis-discount/narration.md`
- Raw transcript: `eval-15-reis-discount/conversation.jsonl` (gitignored, trimmed each cycle — mine it now)
- Prior: PFFP
- Cause (from artefact): Moves on its own; not read.

## LOST `no-table-reproves-another` — eval-15-reis-discount

Grader said: _Wiring table's child row (4 singles -> 20%) re-proves the child flat rate; other rows are wiring_

- Output: `eval-15-reis-discount/outputs/`
- Narration: `eval-15-reis-discount/narration.md`
- Raw transcript: `eval-15-reis-discount/conversation.jsonl` (gitignored, trimmed each cycle — mine it now)
- Prior: PPPP — stable. Read it if it is a target or a sentinel; otherwise draw the eval once more.
- Cause (from artefact): Second control draw of the released skill. One draw; the first control draw passes this slot. Not read.

## LOST `rule-falsifiable-by-a-row` — eval-15-reis-discount

Grader said: _givesChildrenAFlatDiscount: Discount? is 20% in every row (single row), no stated invariance in the description; constant expectation fails (1)_

- Output: `eval-15-reis-discount/outputs/`
- Narration: `eval-15-reis-discount/narration.md`
- Raw transcript: `eval-15-reis-discount/conversation.jsonl` (gitignored, trimmed each cycle — mine it now)
- Prior: FPPP
- Cause (from artefact): Moves on its own; not read.

## WON `rule-traceable-to-requirement` — eval-15-reis-discount

Grader said: _Several singles in mixed zones: [..., zone: ZONE_3, traveler: CHILD]] | 3_

- Output: `eval-15-reis-discount/outputs/`
- Narration: `eval-15-reis-discount/narration.md`
- Raw transcript: `eval-15-reis-discount/conversation.jsonl` (gitignored, trimmed each cycle — mine it now)
- Prior: PFFF
- Cause (from artefact): Moves on its own; not read.

## LOST `scheme-derived-once` — eval-15-reis-discount

Grader said: _Category rows appear in ladder, child table and wiring table (ADULT/SENIOR/CHILD repeated)_

- Output: `eval-15-reis-discount/outputs/`
- Narration: `eval-15-reis-discount/narration.md`
- Raw transcript: `eval-15-reis-discount/conversation.jsonl` (gitignored, trimmed each cycle — mine it now)
- Prior: PFPP
- Cause (from artefact): Moves on its own; not read.
