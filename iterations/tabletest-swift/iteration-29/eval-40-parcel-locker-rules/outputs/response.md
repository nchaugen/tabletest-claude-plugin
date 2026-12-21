I wrote the tests in `Tests/ParcelLockerTests/PickupTests.swift`. They compile, and every case currently fails with `NotImplemented()`, as intended. The `Locker.pickUp` stub is untouched.

There are two tables, one per rule:

- **`countsWrongCodesTowardsBlockingTheParcel`** (parcel delivered 24 hours ago):
  - A right code opens the locker, whether 0, 1 or 2 wrong codes came before it.
  - Wrong codes give `wrongCode(attemptsLeft: 2)`, then `1`, then `blocked`.
  - A parcel with 3 wrong codes on record stays blocked, for the right code and for a wrong one.
  - The wrong-code rows each cover three kinds of wrong code: one digit off, too short and too long.
- **`returnsTheParcelToTheDepotAfterSeventyTwoHours`**:
  - At 72 hours the right code still opens the locker.
  - At 73 hours the result is `returnedToDepot` for the right and the wrong code, with 0 to 3 wrong codes on record.

I made two changes beyond the test file and some assumptions you should check:

- **`Codable` on `PickupResult`:** I added it to the enum in `Pickup.swift`. TableTest needs it to read results like `wrongCode(attemptsLeft: 2)` from a cell. It adds no behaviour.
- **Third wrong code:** I assumed it returns `blocked`, not `wrongCode(attemptsLeft: 0)`.
- **Expired and blocked:** I assumed `returnedToDepot` wins over `blocked`, because you said the locker says so "whatever code is typed". If you want blocked parcels to stay `blocked` after 72 hours, change the `{0, 1, 2, 3}` cell in the second table.
- **Counting hours:** `hoursSinceDelivery` is whole hours, so 72 is in the window and 73 is past it.
- **72-hour limit:** The limit has no constant in the code, so it appears in the function name and the doc comment rather than as a column.