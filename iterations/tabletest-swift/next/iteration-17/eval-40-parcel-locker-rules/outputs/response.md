I wrote the tests in `Tests/ParcelLockerTests/PickupTests.swift`. They compile and run, and every case fails with `NotImplemented()`, so they fail for the right reason. I haven't seen them pass, because there's no implementation yet.

There are two tables, one per rule:

- **Wrong codes and blocking:**
  - A right code opens the locker, including after one or two wrong codes.
  - The first wrong code leaves 2 attempts, the second leaves 1, and the third gives `blocked`.
  - Once the parcel has three wrong codes behind it, it stays `blocked` for the right code too.
  - Each row is run at 0 and at 72 hours after delivery.
- **Expiry:** at 72 hours the right code still opens the locker. At 73 hours the result is `returnedToDepot`, whatever the code and however many wrong codes came before.

I changed `Pickup.swift` in two ways. The stub is still unimplemented:

- I added `Codable` to `PickupResult`, so a table cell can say `wrongCode(attemptsLeft: 2)`.
- I added `Locker.wrongCodesToBlock = 3` and `Locker.pickupWindowHours = 72`. The tables show both limits as columns, and the tests check them against these constants. If you'd rather not have them in the API, say so and I'll move the limits into the doc comments.

I made these assumptions, each also noted in a doc comment:
- **Third wrong code:** it is answered with `blocked`, not `wrongCode(attemptsLeft: 0)`.
- **72 hours:** `hoursSinceDelivery` counts whole hours, and 72 is still inside the window. A parcel 72 hours and 30 minutes old therefore counts as 72.
- **Expired and blocked together:** `returnedToDepot` wins. Your rules don't cover this case, so it's worth confirming with the product owner.
- **Wrong codes:** any code other than the pickup code is wrong, including a six-digit near miss like `123457`. I didn't test malformed codes such as short or non-numeric ones.

`Package.swift` asks for `from: "0.3.0"` and `Package.resolved` pins 0.3.0. The tables build and run on that version. The TableTest skill recommends 0.5.0, but I left the pin alone.