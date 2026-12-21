The tests are written in `Tests/ParcelLockerTests/PickupTests.swift`. They compile, and `swift test` fails them as expected. All 22 cases fail because `pickUp` throws `NotImplemented`.

There are two tables, one per rule:

- **Code and attempts:**
  - A right code opens the locker.
  - Misses 1 and 2 return `wrongCode(attemptsLeft: 2)` and `wrongCode(attemptsLeft: 1)`.
  - The third miss returns `blocked`.
  - A parcel already at three misses returns `blocked` for the right code and for a wrong one.
  - The first-miss row also covers codes that are too short, too long or not digits.
- **Pickup window:**
  - Hours 0 and 72 open with the right code.
  - Hour 73 returns `returnedToDepot` for the right or a wrong code, with 0, 1 or 2 earlier misses.
  - A parcel with three misses past the window also returns `returnedToDepot`.
  - The 72-hour limit is shown as a column but isn't passed to the locker.

I made one edit to the source. In `Pickup.swift` I added `Codable` to `PickupResult`. That lets a table cell write `wrongCode(attemptsLeft: 2)`. It adds no behaviour, and `pickUp` is still unimplemented.

I assumed these readings of the rules:
- **72-hour limit:** `hoursSinceDelivery` is whole hours, and hour 72 still counts as inside the window, so 73 is the first hour past it. If you want 72 to already be too late, move the boundary rows to 71 and 72.
- **Blocked and overdue:** an overdue parcel that was also blocked returns `returnedToDepot`, because the courier has taken it back.
- **Malformed codes:** a typed code that isn't exactly the pickup code counts as a wrong attempt.
- **Count after an attempt:** `pickUp` returns only the outcome, not the updated miss count. So the tests don't check that a right code resets the count.