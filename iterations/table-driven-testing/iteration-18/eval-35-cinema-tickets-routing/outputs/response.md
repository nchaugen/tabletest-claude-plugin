I wrote the table-driven tests in `src/test/java/com/example/cinema/TicketPricerTest.java`. They compile and fail as intended: all 9 cases fail with `UnsupportedOperationException` from the unimplemented stub, which I left unchanged.

I split the tests into two tables, one per rule:
1. **Age band at a regular screening.** Ages 0 and 11 cost 8 euros, 12 and 64 cost 14, and 65 and 100 cost 10. Each band lists its first and last age, so the 11/12 and 64/65 boundaries are covered from both sides.
2. **Matinee discount.** One age per band at a matinee: a child (8) pays 6, an adult (30) pays 12, and a senior (70) pays 8. The matinee table doesn't repeat the boundary ages, because the first table already pins them.

I also added `org.tabletest:tabletest-junit:1.2.3` to `build.gradle`. That version comes from the skill's template, so check it is the one you want.

I assumed two things, and the first is noted in the test's `@Description`:
- Ages are whole years and non-negative. Negative ages aren't covered because the rules don't say what should happen.
- The matinee discount doesn't move the age boundaries. If it should, the matinee table needs boundary rows too.

I also deleted the empty `src/test/java/.gitkeep`.