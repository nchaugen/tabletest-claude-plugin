I wrote the Reis tests before the logic. They compile against stubs that throw `UnsupportedOperationException`, so all 38 test cases currently fail. That is expected for tests written first. I haven't implemented any logic.

I also added `org.tabletest:tabletest-junit:1.3.0` to `build.gradle`, because the tests use TableTest tables.

**New code in `src/main/java/com/example`** (stubs only):
- `ReisLadder.discountForTicketNumber(int)` returns the discount for the Nth single ticket in the window, counting the one being bought.
- `SingleTicketHistory.countInLast30Days(history, now)` counts the past single tickets inside the window.
- `ReisDiscountCalculator(PurchaseHistoryRepository, Clock).discountFor(category, ticketType)` is the entry point.

**Tests in `src/test/java/com/example`:**
- **`ReisLadderTest`:** one row per step, 0% through 40%. Each row uses its first and last ticket number, so every boundary is covered from both sides. A final row checks the 40% cap.
- **`SingleTicketHistoryTest`:**
  - Checks the window edge, with a purchase 719 hours ago counted and one 720 hours ago not.
  - Checks that weekly and monthly tickets are ignored.
  - Checks that purchases count across all zones and categories.
- **`ReisDiscountCalculatorTest`:**
  - A child gets a flat 20%, whatever the history.
  - An adult or senior gets 0% on the first ticket and 5% on the fifth.
  - Period tickets get no Reis discount.
- `PurchaseConverters` is a shared test helper that turns `[hoursAgo: n, type: …]` cells into `PastPurchase` objects.

**Assumptions I made, also recorded in the test descriptions:**
- A purchase exactly 30 days (720 hours) old is outside the window.
- Every single ticket in the history counts toward the discount, whatever its category or zone. I assumed the history belongs to one account, so a child's past tickets count toward an adult's discount.
- Reis applies only to single tickets, so children get 20% on singles only and period tickets get 0%.
- The discount is 5% times the number of full fives, where the count includes the ticket being bought, capped at 40%.