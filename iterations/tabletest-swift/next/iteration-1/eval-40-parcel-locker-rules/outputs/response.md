The tests are in `Tests/ParcelLockerTests/PickupTests.swift`. They compile, and all 17 cases fail with `NotImplemented()`, as intended.

The stub `Locker.pickUp` still throws. I made one change to `Pickup.swift`: `PickupResult` now conforms to `Codable`, so a table cell can say `wrongCode(attemptsLeft: 2)`. It adds no behaviour.

There are three `@TableTest` tables:
- **`refusesAWrongCodeAndCountsTheAttemptsLeft`** (6 cases):
  - The right code opens the locker with 0 or 2 earlier wrong codes.
  - A wrong code at 0 and at 1 earlier wrong codes gives `attemptsLeft` 2 and 1.
  - A wrong code at 2 earlier wrong codes gives `blocked`.
  - A five-digit code counts as a wrong code.
- **`keepsABlockedParcelBlocked`** (2 cases): at 3 wrong codes in a row, both the right code and a wrong code give `blocked`.
- **`closesThePickupWindow72HoursAfterDelivery`** (9 cases): a right code at 72 hours opens. At 73 hours the result is `returnedToDepot` for every code and every count of earlier wrong codes (0 to 3), blocked parcels included.

The spec didn't settle four points, so I assumed:
- **Counting attempts:** `wrongCodesInARow` is the count before this attempt. The third wrong code returns `blocked`, not `wrongCode(attemptsLeft: 0)`.
- **72 hours:** it is inclusive. A parcel at 72 whole hours can still be picked up, and 73 is expired.
- **Expired and blocked:** an expired parcel returns `returnedToDepot` even if it was also blocked.
- **Bad codes:** any code that isn't the pickup code, including a short one, is a wrong code.

These assumptions are in the doc comment on `PickupTests`. If any of them is wrong, the table cells to change are the `blocked` row, the 72/73 rows and the `returnedToDepot` row.

The window table has a "Pickup Window (hours)" column of 72 so the limit is visible. `pickUp` isn't given the window, so the tests don't assert it.