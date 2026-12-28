I wrote the table-driven tests in `src/test/java/com/example/cinema/TicketPricerTest.java`. They compile, and all 12 generated cases fail because the stub throws `UnsupportedOperationException`. I left `TicketPricer` unimplemented.

I also added `testImplementation 'org.tabletest:tabletest-junit:1.3.0'` to `build.gradle` and removed the empty `.gitkeep` from `src/test/java`.

**What the tests cover**
- **Regular price by age:** one table with the matinee flag off. Ages 0 and 11 cost 8, ages 12 and 64 cost 14, and ages 65 and 100 cost 10. Each group lists its first and last age, so both sides of the 11/12 and 64/65 boundaries are checked.
- **Matinee discount:** a second table with the matinee flag on. The same age groups cost 6, 12 and 8, and a visible "Matinee Discount (EUR)" column shows the 2 euros off.

**Assumptions**
- Ages are whole, non-negative years. Negative ages aren't specified, so I didn't test them. This is noted in the first table's `@Description`.
- "Under 12" means ages 0 to 11, and "65 and over" starts at exactly 65.
- The matinee discount comes off the age-based price, and I assumed the price can't go below zero.
- `priceInEuros` returns only the final price, so the discount is checked through it and not in a separate table. The second table's `@Description` says so.