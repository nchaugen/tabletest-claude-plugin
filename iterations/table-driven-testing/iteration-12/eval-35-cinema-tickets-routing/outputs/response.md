I wrote the tests in `src/test/java/com/example/cinema/TicketPricerTest.java`. They compile and fail as expected: `gradle test` runs 12 cases and all 12 fail, because the stub still throws `UnsupportedOperationException`. I didn't touch `TicketPricer`.

I also added `testImplementation 'org.tabletest:tabletest-junit:1.2.3'` to `build.gradle`, since the project had no TableTest dependency.

There are two tables, one per rule:
- **Age bands, regular screening:** children are 0–11 and pay 8, adults are 12–64 and pay 14, and seniors are 65 and over and pay 10. Each row lists the first and last age of its band, so 11/12 and 64/65 are both tested.
- **Matinee discount:** the same three bands with the matinee flag on, expecting 6, 12 and 8, to show the 2 euros off applies to everyone.

**Assumptions:**
- Ages are non-negative. A negative age isn't covered, and the test's `@Description` says so.
- The matinee discount is a flat 2 euros off the age price, as in your rules.