I wrote the tests and added stub classes for them to run against. The project compiles and all 31 generated test cases run. All 31 fail with `UnsupportedOperationException`, which is expected because the stubs have no logic yet.

**Build:** I added `org.tabletest:tabletest-junit:1.2.3` to `build.gradle`.

**Stubs (signatures only, in `src/main/java/com/example`):**
- `ReisDiscountLadder.discountForTicketNumber(int)` maps ticket number to discount.
- `ReisTicketCounter.countTicketsInWindow(history, now)` counts the purchases that qualify.
- `ReisDiscountCalculator(PurchaseHistoryRepository, Clock).discountForNewSingleTicket(TravelerCategory)` is the entry point for a new purchase.

**Tests (`src/test/java/com/example/ReisDiscountTest.java`), three tables:**
1. **Ladder:** one row per 5% step, with the first and last ticket number of each step as a value set. Tickets 1–4 get 0%, ticket 5 gets 5%, and the discount rises 5% for every fifth ticket up to 40% at ticket 40. Ticket 41 still gets 40%.
2. **Counting:** only single tickets in the last 30 days count, and zone makes no difference. It covers both sides of the window edge (720 hours counted, 721 not), period tickets, child purchases, and adult and senior purchases.
3. **Category wiring:** children get 20% regardless of history, which the table shows by varying it. Adults and seniors get 0% on their first ticket and 5% on their fifth.

**Assumptions** (also recorded in the table `@Description`s):
- Ticket number includes the one being bought, so the first discount applies when the history already has 4 single tickets.
- A purchase exactly 30 days (720 hours) ago still counts.
- Purchases made as a child don't count towards the adult or senior ladder, because they are for someone else.
- Purchase history is the current traveler's own history.
- Ticket number 0 or below is not specified or tested.