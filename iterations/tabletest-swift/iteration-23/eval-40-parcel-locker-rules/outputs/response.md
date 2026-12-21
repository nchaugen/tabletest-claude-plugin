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