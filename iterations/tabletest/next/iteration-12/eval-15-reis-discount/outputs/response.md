The tests are written and compile. They fail only because the implementation is still a stub that throws, which is what you want before implementing.

**What I added**
- `build.gradle`: the `org.tabletest:tabletest-junit:1.3.0` test dependency.
- `ReisDiscount` (stub) has two narrow seams:
  - `countSingleTicketsInLast30Days(history, now)`
  - `discountFor(category, singleTicketsLast30Days)`
- `ReisDiscountService` (stub) wires `PurchaseHistoryRepository` and a `Clock` to those two. Its method is `discountForNewSingleTicket(category)`.
- `ReisDiscountTest` has two tables and one wiring test:
  - **Counting table:** 8 rows covering the 30-day window edges (720 and 721 hours), weekly and monthly tickets not counting, and zone and category not mattering.
  - **Discount table:** one row per 5% step, using the first and last ticket of each step. It also has a child row that gets 20% at any history size.
  - **Wiring test:** one test with a fake repository and a fixed clock. Four recent singles and one old one give 5%.

**Assumptions** (recorded in the `@Description` of each table)
- The ticket being bought counts as the newest one, so 4 earlier tickets means ticket number five, which gets 5%. The ladder reaches 40% at ticket 40.
- A purchase exactly 30 days (720 hours) old still counts.
- The history belongs to the traveler. Only `SINGLE` tickets count, whatever their zone or traveler category.
- Children get 20% regardless of history. Adults and seniors follow the same ladder.

I haven't run the tests against a real implementation. The next step is implementing `ReisDiscount` and `ReisDiscountService`.