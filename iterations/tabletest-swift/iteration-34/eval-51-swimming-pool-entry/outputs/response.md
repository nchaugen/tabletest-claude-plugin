I added the entry-price table to `PoolTests` in `Tests/PoolTests/PoolTests.swift`, and `swift test` passes. The new table runs as 16 cases and the existing lane test still passes.

**Table design**
- **One table.** Age and hour both feed a single price, so they sit in one table and the rows show them combining.
- **Rows.** The four rows are child or adult, before the evening or in it. Each age and hour cell is a value set whose members are the edges of its tier: ages 0 and 15 for a child, 16 and 99 for an adult, hours 0 and 18 before the evening, and 19 and 23 in it.
- **Boundaries.** Those edges mean age 15 against 16 and hour 18 against 19 are each tested from both sides, in every combination.
- **Expected prices.** They are 40, 20, 90 and 70 kr.
- **Report title.** "Sets the entry price from the age of the guest and the hour of the day", so the pool manager sees it in the report as a rule.

**Assumptions**
- **Age 99.** The code has no upper age limit, so I used 99 as the oldest-guest value.
- **Hours.** Hour 0 and hour 23 are the ends of the day.
- **Limits in the doc comment.** The age limit (under 16) and the evening start (19:00) are not constants `Entry` exposes. The test can't check them against code, so I put them in the doc comment above the table rather than in columns. If you expose them as constants, I'd move them into columns that the test asserts.

I ran the repo's table formatter, which realigned the table columns.