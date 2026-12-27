# Analysis to-do — tabletest, iteration 102

Compared against **iteration 94**, grading claude-sonnet-5-5/default.

**2 of 2 evals comparable.**

**9 assertion verdicts moved. 4 have a stable prior; 5 move on their own and are not read.**

These are deltas, not attributions. Before explaining any of them, read the generated
output for that eval and its narration — a grader justification can name the right
assertion and still name the wrong cause, and graders do misfire outright. Fill in the
cause line from the artefact, not from the justification.

Do not start the next iteration until every line below has a cause. A slot whose prior
holds both P and F, or one draw, has its cause filled in: "Moves on its own; not read."
(AGENTS.md, Analysing a variant outcome).

## WON `1.14-depth-zero-rate` — eval-14-weekly-pay

Grader said: _floorsWeeklyPayAtZero: weekday 10, Sunday 5, holiday 5 at rate 0 pay 0_

- Output: `eval-14-weekly-pay/outputs/`
- Narration: `eval-14-weekly-pay/narration.md`
- Raw transcript: `eval-14-weekly-pay/conversation.jsonl` (gitignored, trimmed each cycle — mine it now)
- Prior: FFF — stable. Read it if it is a target or a sentinel; otherwise draw the eval once more.
- Cause (from artefact): Control draw of the released skill, compared with a baseline drawn before `65c231ce`. One draw; not read.

## LOST `concerns-decomposed` — eval-14-weekly-pay

Grader said: _Separate methods: paysWeekdayOvertimeAtTimeAndAHalf, paysSundayAndHolidayHoursAtDoubleTime, floorsWeeklyPayAtZero, rejectsNegativeHourlyRate_

- Output: `eval-14-weekly-pay/outputs/`
- Narration: `eval-14-weekly-pay/narration.md`
- Raw transcript: `eval-14-weekly-pay/conversation.jsonl` (gitignored, trimmed each cycle — mine it now)
- Prior: PPP — stable. Read it if it is a target or a sentinel; otherwise draw the eval once more.
- Cause (from artefact): Control draw of the released skill, compared with a baseline drawn before `65c231ce`. One draw; not read.

## WON `factor-legible-in-a-row` — eval-14-weekly-pay

Grader said: _Rate 20 throughout: 40→800, 41→830 gives 30 (1.5×20); Sunday 0.5h→20 only half-hour at rate 20_

- Output: `eval-14-weekly-pay/outputs/`
- Narration: `eval-14-weekly-pay/narration.md`
- Raw transcript: `eval-14-weekly-pay/conversation.jsonl` (gitignored, trimmed each cycle — mine it now)
- Prior: FFF — stable. Read it if it is a target or a sentinel; otherwise draw the eval once more.
- Cause (from artefact): Control draw of the released skill, compared with a baseline drawn before `65c231ce`. One draw; not read.

## WON `rule-traceable-to-requirement` — eval-14-weekly-pay

Grader said: _Floor table: 'Negative holiday hours alone ... 0'; the prompt says total pay cannot go below zero_

- Output: `eval-14-weekly-pay/outputs/`
- Narration: `eval-14-weekly-pay/narration.md`
- Raw transcript: `eval-14-weekly-pay/conversation.jsonl` (gitignored, trimmed each cycle — mine it now)
- Prior: PPF
- Cause (from artefact): Moves on its own; not read.

## LOST `2.1-decomposition-concern-separation` — eval-15-reis-discount

Grader said: _Category table: "Child at any ticket number | CHILD | {1, 5, 40}" separate from ladderDiscount table; ticketNumber table derives count_

- Output: `eval-15-reis-discount/outputs/`
- Narration: `eval-15-reis-discount/narration.md`
- Raw transcript: `eval-15-reis-discount/conversation.jsonl` (gitignored, trimmed each cycle — mine it now)
- Prior: PFP
- Cause (from artefact): Moves on its own; not read.

## LOST `2.21-readability-relative-time` — eval-15-reis-discount

Grader said: _no rolling-window table to read_

- Output: `eval-15-reis-discount/outputs/`
- Narration: `eval-15-reis-discount/narration.md`
- Raw transcript: `eval-15-reis-discount/conversation.jsonl` (gitignored, trimmed each cycle — mine it now)
- Prior: PPP — stable. Read it if it is a target or a sentinel; otherwise draw the eval once more.
- Cause (from artefact): Control draw of the released skill, compared with a baseline drawn before `65c231ce`. One draw; not read.

## LOST `concerns-decomposed` — eval-15-reis-discount

Grader said: _Separate methods: stepsUpTheDiscountEveryFifthTicket, numbersTheNewTicketWithinTheWindow, appliesChildFlatDiscountOrTheLadder_

- Output: `eval-15-reis-discount/outputs/`
- Narration: `eval-15-reis-discount/narration.md`
- Raw transcript: `eval-15-reis-discount/conversation.jsonl` (gitignored, trimmed each cycle — mine it now)
- Prior: PFP
- Cause (from artefact): Moves on its own; not read.

## WON `count-derived-from-raw-history` — eval-15-reis-discount

Grader said: _"Several in the window" history with mixed zones/travelers; period and child rows in other histories_

- Output: `eval-15-reis-discount/outputs/`
- Narration: `eval-15-reis-discount/narration.md`
- Raw transcript: `eval-15-reis-discount/conversation.jsonl` (gitignored, trimmed each cycle — mine it now)
- Prior: PPF
- Cause (from artefact): Moves on its own; not read.

## WON `new-purchase-inclusion-published` — eval-15-reis-discount

Grader said: _Column "Ticket Number?" in both tables; "Ticket Number counts the new ticket itself"_

- Output: `eval-15-reis-discount/outputs/`
- Narration: `eval-15-reis-discount/narration.md`
- Raw transcript: `eval-15-reis-discount/conversation.jsonl` (gitignored, trimmed each cycle — mine it now)
- Prior: PFF
- Cause (from artefact): Moves on its own; not read.
