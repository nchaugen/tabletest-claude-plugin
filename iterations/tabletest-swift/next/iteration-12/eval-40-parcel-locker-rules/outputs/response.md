I wrote the tests in `Tests/ParcelLockerTests/PickupTests.swift`. They compile and parse, and they fail on `NotImplemented()` as intended. The stub is unchanged, and all 20 cases fail.

**The two tables**
- **`blocksTheParcelAfterThreeWrongCodes`** covers the code attempts for a parcel inside its window:
  - A right code opens the locker for 0, 1 or 2 earlier wrong codes.
  - The first wrong code leaves 2 attempts, the second leaves 1, and the third blocks the parcel.
  - A parcel with 3 earlier wrong codes stays blocked, for the right code too.
- **`returnsTheParcelToTheDepotAfter72Hours`** covers the 72-hour window:
  - At 72 hours a right code still opens the locker.
  - At 73 hours the result is `returnedToDepot`. This holds for a right or a wrong code, and for 0 to 3 earlier wrong codes, including a blocked parcel.

**Assumptions**
- **72-hour boundary:** `hoursSinceDelivery` counts whole hours. 72 is still inside the window, and 73 is the first hour past it.
- **Expired and blocked:** an expired parcel returns to the depot even if it was blocked. "Whatever code is typed" read to me as taking priority over the block.
- **Blocked state:** `wrongCodesInARow >= 3` means blocked. A right code resets the count, so it counts only wrong codes since the last right one.
- **Wrong codes:** I used two kinds, a different code and a near miss. Neither is checked for length or format.

**One change outside the test file:** I added `Codable` to `PickupResult` in `Pickup.swift`. TableTest needs it to read `wrongCode(attemptsLeft: 2)` from a table cell. It adds no behaviour.

The 72-hour limit appears in the second table's title and doc comment, not as a column. The code exposes no constant I could assert a column against.