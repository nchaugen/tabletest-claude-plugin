I wrote the tests and stubs for Reis, and the project compiles. All 32 tests currently fail with `UnsupportedOperationException`, which is expected until the logic exists. The test report shows no table-parsing or conversion errors.

**What I added**
- **Dependency:** `build.gradle` now has `org.tabletest:tabletest-junit:1.2.3`.
- **Stub:** `src/main/java/com/example/ReisDiscount.java` has signatures only, all throwing `UnsupportedOperationException`. It has four methods:
  - `ladderDiscount(int)` maps a ticket number to a discount on the ladder.
  - `ticketNumber(history, purchaseTime)` works out the new ticket's number from the purchase history.
  - `discountFor(category, int ticketNumber)` applies the child rate or the ladder.
  - `discountFor(category, purchaseTime)` is the entry point. It reads `PurchaseHistoryRepository`.
- **Tests:** `src/test/java/com/example/ReisDiscountTest.java` has three tables and one plain test. The tables are formatted with the TableTest formatter script.

**What the tests cover**
1. **The ladder:** 0% for tickets 1–4, then 5% for tickets 5–9, 10% for tickets 10–14, and so on up to 40% from ticket 40. The rows cover every step and both edges of each. Ticket 41 shows the maximum holds.
2. **Ticket number:** the new ticket's number is the count of earlier qualifying tickets plus one. The rows cover:
   - no history
   - several tickets with different zones
   - a purchase 719 hours ago (counts) and 720 hours ago (doesn't)
   - weekly and monthly tickets
   - a child's ticket
3. **Category:** a child gets 20% at any ticket number. Adults and seniors get the ladder.
4. **Wiring:** one plain test checks that `discountFor` reads the repository. Four earlier tickets and an adult buyer give 5%.

**Assumptions to confirm** (also written into the test descriptions)
- The new ticket counts toward its own number, so four earlier tickets make it ticket 5, which gets the first 5% discount.
- The discount is 5% per five tickets, and it stops at 40% from ticket 40.
- A purchase exactly 30 days (720 hours) old no longer counts.
- Only single tickets count. Weekly and monthly tickets don't.
- Tickets bought as `CHILD` don't count toward an adult's or senior's number.
- Zone doesn't affect the discount.
- Children get 20% whatever their history.

The split of `ReisDiscount` into several methods, and the stub signatures, are my design. The tests drive the narrower methods directly, so change those signatures if you want a different shape.