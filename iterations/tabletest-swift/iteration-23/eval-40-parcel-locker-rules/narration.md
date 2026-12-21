# Narration — 40

The agent's visible narration, thinking cost and file writes, in order, distilled from
`conversation.jsonl`. Thinking text appears when the run asked the CLI for a summary
(`thinking_display: "summarized"`); the per-block token counts appear either way.

_[~183 thinking tokens (9 deltas)]_

> (thinking) I need to open the table-design reference at skills/tabletest-swift/references/table-design.md in the working directory and read it through.

_[~176 thinking tokens (7 deltas)]_

> (thinking) I'm checking whether a Tests file already exists, so I'll look at it first.

_[~2,313 thinking tokens (298 deltas)]_

> (thinking) I'm setting up the lockout rules. A wrong code with no prior misses moves to wrongCode(2), one miss moves to wrongCode(1), and a second miss blocks the account. Attempts left come from the wrong-in-a-row count plus one, subtracted from three. A right code is only accepted if the account isn't already blocked.
> 
> I'm working out how the blocked state fits in, and it looks like blocking happens once the wrong-in-a-row count reaches three. Next I need to settle what to do when a parcel is both expired and blocked, since the two rules seem to conflict.
> 
> I'm laying out a test table for the code check, with the pickup code fixed and the typed code and wrong-in-a-row count varied. A right code on a clean record or after two misses should open the parcel, and each wrong code should step the lockout forward until the third one blocks it.
> 
> I'm settling on one combined table for the code check, since a blocked parcel just keeps returning the block: a right code before the block opens it, and each wrong code steps the lockout forward until it blocks. Rows with the blocked state at three wrong codes in a row will show that typing either the right or a wrong code still leaves it blocked.
> 
> I'm weighing how the expiry window should be shown in a table, and whether a pickup-window column that the code never actually receives still belongs there. It reads as an unused parameter, so I'm leaning against it.
> 
> I'm weighing whether to keep the pickup-window threshold as a table column, since the code never receives it as a parameter and an unused column would mislead.
> 
> I'm laying out the expiry rows now: a just-delivered parcel and one at the end of the 72-hour window both open, while the first hour past the window returns it to the depot whatever code is typed.
> 
> I'm working through the expiry cases now: a parcel at 72 hours should still open and one at 73 hours goes back to the depot whatever code is typed. I'm also deciding that an expired parcel with a wrong code returns to the depot rather than just counting another miss.
> 
> I'm settling the precedence case: a parcel that is both expired and wrongly coded, or already blocked, should return to the depot rather than get a new lockout state. That makes the 73-hour rows a single table with its own rule. Adding Codable to the result enum will let the test compare it with the expected values, and the test functions will need to throw because pickUp does.
> 
> I'm now settling the test names and parameter types: the code values stay as plain strings so leading zeros survive, and the scenario names will describe the situation rather than the expected result.
> 
> I'm settling the test case names so they describe each situation instead of the expected result: a right code with no earlier mistakes, the first and second mistakes, and a right or wrong code after three mistakes. I'm also noting that the 24-hour delivery age is an input fixed by another rule, so I'll document it in the doc comment instead of adding a column for it.
> 
> I'm sorting out the remaining test columns: hours since delivery fixed at 24 as a shared column, and the pickup code in every table. For the wrong-code count in the expiry rows I'm weighing whether to hold it at zero in a column or just note it, and I'm leaning toward keeping it as a documented constant.
> 
> I'm dropping the wrong-code column from the expiry table and noting in the doc comment that the recipient has made no mistakes yet. The 24-hour delivery age gets the same treatment, documented rather than added as a column. I still need to decide on the pickup code column, since it stays constant across every row.
> 
> I'm writing the test body now: each case builds a parcel and checks the locker's result against the expected outcome.

I wrote the tests in `Tests/ParcelLockerTests/PickupTests.swift`. They compile, every table parses, and all 15 cases fail with `NotImplemented`, as you wanted. `Locker.pickUp` is still unimplemented.

I made one change to the stub file. `PickupResult` now conforms to `Codable`, so a table cell can read `wrongCode(attemptsLeft: 2)`. It adds no behaviour.

The three tables, all calling `Locker.pickUp(_:code:)` with a parcel whose pickup code is `482913`:

1. **`answersACodeFromTheRecipient`** covers the code rules on a parcel delivered 24 hours ago.
   - A right code opens the locker with 0, 1 or 2 earlier mistakes.
   - The first wrong code leaves 2 attempts, the second leaves 1, and the third blocks the parcel.
   - A blocked parcel stays blocked for both the right and a wrong code.
2. **`sendsAnOverdueParcelBackToTheDepot`** covers the 72-hour window with no earlier mistakes. At 72 hours the right code opens the locker. At 73 hours the result is `returnedToDepot` for both the right and a wrong code. The table has a "Pickup Window (hours)" column of 72, which the body doesn't use, because `pickUp` has no window parameter.
3. **`answersAnOverdueParcelBeforeCheckingTheCode`** covers a parcel that is both overdue and at 2 or 3 mistakes.

## Assumptions
- **Blocked state:** `Parcel` has no blocked flag, so I read `wrongCodesInARow >= 3` as blocked. The third wrong code is the call made with 2 earlier mistakes.
- **72-hour boundary:** `hoursSinceDelivery` is whole hours, and exactly 72 is still inside the window. A parcel 72 hours and 30 minutes old would show as 72 and still open. If that matters, `Parcel` needs a finer unit.
- **Blocked and overdue:** your rules don't say what a parcel gets when it is both. I assumed `returnedToDepot` wins, because the parcel is no longer in the locker. This is the only row that depends on that call, and it's in the third table. If you want `blocked` to win, flip that table.

I didn't add a test for malformed codes such as five digits, since the rules don't cover them.

