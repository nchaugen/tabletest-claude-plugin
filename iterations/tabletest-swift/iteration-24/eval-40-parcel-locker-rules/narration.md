# Narration — 40

The agent's visible narration, thinking cost and file writes, in order, distilled from
`conversation.jsonl`. Thinking text appears when the run asked the CLI for a summary
(`thinking_display: "summarized"`); the per-block token counts appear either way.

_[~183 thinking tokens (16 deltas)]_

> (thinking) I need to pull up the table design reference in the skill's references folder and read it all the way through.

_[~2,004 thinking tokens (242 deltas)]_

> (thinking) I'm working out the rules for wrong codes: with zero wrong in a row, two attempts are left; with one, one is left; and a second wrong one blocks. A right code opens it and resets the count. Next I need to figure out how the blocked state is represented.
> 
> I'm settling on the expiry rule next: up to 72 hours is pickup-able, and from 73 on the parcel goes back to the depot regardless of the code. Where expiry and a block overlap, I'm leaning toward expiry winning, since the parcel is no longer in the locker, and I want to note that in a table row to make the precedence explicit.
> 
> I'm now laying out the test table for the code check, with the pickup code as a column and a right and a wrong code as inputs. Each row pairs the count of wrong codes in a row with the typed code, so the right code opens it from zero, one, or two prior wrongs, the first and second wrong codes leave one and then no attempts, and a third wrong code blocks it. I'll add a separate table for the blocked state, where a count of three stays blocked whatever code is typed.
> 
> Next I'm setting up the expiry table with hours since delivery and the code as its inputs.
> 
> I'm now deciding the expiry table's threshold: hours up to and including 72 stay pickup-able with the right code, and a typed code at 73 hours or later sends the parcel back to the depot. I'll show the 72-hour limit as a visible column rather than a hidden constant.
> 
> I'm weighing whether to keep an unused pickup-period column in the expiry table so the 72-hour limit stays visible, or to leave it out and document it in a comment instead. A column the code never reads feels odd, so I'm leaning toward the comment approach.
> 
> I'm now writing the final table for the case where a parcel is past its pickup window and also blocked, and I'm treating the expired result as taking precedence, so I'll add rows for a third wrong code typed after 72 hours and a blocked parcel past the period.
> 
> I'm weighing whether the test fixture can build a Parcel and call the pickup function directly, and I'm checking whether the result enum needs to be Codable so the table cells can be turned into expected values.
> 
> Now I'm settling the scenario names and the first table's columns: pickup code, code typed, wrong codes in a row, and the result.
> 
> Now I'm filling in the first table's remaining rows: a right code after earlier misses, then the first and second wrong codes, and a third miss that blocks the parcel.
> 
> I'm laying out the second table for the expiry rule, with a pickup period column set to 72 hours and the hours since delivery as the other input. The first row covers a right code within the period, and the next one checks a typed code at 73 hours, where the parcel goes back to the depot.
> 
> I'm settling the third table for the case where a parcel is both past its window and blocked, and I'm planning that tie-breaking rows go in it. I'm also deciding to keep the pickup period as an unused parameter so the 72-hour limit stays visible in the test.

I wrote the tests in `Tests/ParcelLockerTests/PickupTests.swift`. They compile, and they fail as expected because `Locker.pickUp` still throws `NotImplemented`. The run shows 15 failing cases across the three tables and no passes.

**The tests**
- **`answersATypedCodeFromTheWrongCodesSoFar`** covers the wrong-code rules:
  - The right code opens the locker whether 0, 1 or 2 wrong codes came before.
  - The first wrong code leaves 2 attempts, and the second leaves 1.
  - The third wrong code blocks the parcel.
  - A parcel that already has 3 wrong codes stays blocked, for the right code and for a wrong one.
- **`sendsAParcelBackToTheDepotAfterThePickupPeriod`** covers the 72-hour rule:
  - At 0 and 72 hours the right code opens the locker.
  - At 73 hours the parcel goes back to the depot for the right code and for a wrong one.
  - The 72-hour limit is a `Pickup Period (hours)` column so it shows in the table. `Locker.pickUp` doesn't take it, so the test ignores it.
- **`sendsAnExpiredParcelBackWhateverItsAttempts`** covers a parcel that is both blocked or nearly blocked and past 72 hours.

**One change to the stub:** I added `Codable` to `PickupResult` in `Pickup.swift`. That lets a table cell read `wrongCode(attemptsLeft: 2)` directly. It adds no behaviour, and `Locker.pickUp` is untouched.

**Assumptions** (also in the doc comment on `PickupTests`)
- `wrongCodesInARow` is the number of wrong codes given before the code being typed now. So 2 plus another wrong code gives `blocked`, and 3 means already blocked.
- "Up to 72 hours" includes hour 72, and hour 73 is the first one past it. `hoursSinceDelivery` is in whole hours, so the exact edge inside hour 72 isn't testable.
- If a parcel is past 72 hours and also blocked, the locker says `returnedToDepot`. Your rules say it does so "whatever code is typed", and the parcel has left the locker by then. This is a judgement call, and the third table pins it down. If you want `blocked` to win instead, change the two expected values there.
- I left out codes that aren't six digits, because the rules don't say whether they count as a wrong attempt.

I also ran the project's table formatter, which realigned the tables.

