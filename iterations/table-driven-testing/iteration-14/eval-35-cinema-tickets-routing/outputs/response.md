I wrote the table-driven tests in `src/test/java/com/example/cinema/TicketPricerTest.java`. They compile, and all 9 cases fail with `UnsupportedOperationException` from the stub, as expected. I left `TicketPricer` untouched. I also added `org.tabletest:tabletest-junit:1.2.3` to `build.gradle` and removed the empty `.gitkeep` from `src/test/java`.

**Test design** (the tests use TableTest, a JUnit 5 library for table-driven tests)
- **Age groups:** `pricesTicketByAgeGroup` has one row per group at a regular screening. Each row lists the group's first and last age, so the boundaries are covered from both sides:
  - Under 12: ages 0 and 11, price 8.
  - 12 to 64: ages 12 and 64, price 14.
  - 65 and over: ages 65 and 120, price 10.
- **Matinee:** `discountsMatineeTickets` has one row per group at a matinee, with prices 6, 12 and 8. Every group gets the same 2-euro discount.

**Assumptions** (also recorded in the `@Description` of the tests)
- The spec doesn't say how to price a negative age, so I didn't test it.
- Children are ages 0 to 11.
- I used 120 as the oldest plausible visitor.
- Matinee is a separate input to `priceInEuros(age, matinee)`, and the discount applies to the age-group price.

I added the TableTest dependency version `1.2.3` from the skill's instructions. If your repository needs a different version, change it in `build.gradle`.