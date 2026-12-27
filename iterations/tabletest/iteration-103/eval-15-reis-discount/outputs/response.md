I wrote the failing tests first, and the stubs they call aren't implemented. The project compiles. All 49 test cases run and fail with `UnsupportedOperationException` from the stubs. None fail on conversion or parsing, so the tables themselves are well-formed.

**What I added**
- **`ReisRules`** has two narrow functions:
  - `singleTicketsInLast30Days(history, now)` counts the single tickets in the window.
  - `discountFor(category, ticketNumber)` gives the discount for a traveler category and the number of the ticket being bought.
- **`ReisDiscountCalculator`** takes a `PurchaseHistoryRepository`. Its `discountForSingleTicket(category, now)` is the entry point.
- **`build.gradle`** now has the `tabletest-junit:1.2.3` dependency.
- **`ReisDiscountTest`** has four tables, one per rule:
  1. **Counting:** the 719h/720h boundary, singles versus period tickets, and zone and traveler category varied across the history.
  2. **Ladder for adults and seniors:** nine rungs from 0% to 40%, each stated by its first and last ticket number.
  3. **Children:** a flat 20% for any ticket number.
  4. **Wiring:** three rows checking that the new ticket counts as the next one. Four prior singles give 5%, three give 0%, and a child with four still gets 20%.

**Assumptions** (also in the test descriptions)
- "Ticket number five" counts the ticket being bought, so four earlier singles in the window means the fifth ticket gets 5%.
- The window is 720 hours. A purchase exactly 720 hours ago is outside it.
- Every single ticket in the history counts, whatever its zone or the traveler category it was bought under. Whether tickets bought as a child should count toward the adult ladder is flagged as an open question.
- The ladder is 5% × ⌊ticket number ÷ 5⌋, capped at 40%.
- Only single tickets are counted. Weekly and monthly tickets are ignored.

I did not implement any logic, so the next step is making these tests pass.