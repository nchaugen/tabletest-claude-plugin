I wrote the tests in `Tests/SlopeTests/DayPassTests.swift`. `swift test` passes: 11 cases ran, and the age-67 case is recorded as a known issue. I didn't change `DayPass`.

It's one `@TableTest`, "Sets the day pass price from the age of the skier", and every row asserts `DayPass.price(for:)` equals the expected price in kroner.

| Age group | Ages tested | Price |
|---|---|---|
| Under 7 | 0, 6 | 0 |
| 7 to 15 | 7, 15 | 250 |
| 16 to 19 | 16, 19 | 380 |
| 20 and up | 20, 66 | 520 |
| Senior at 67 | 67 | 380 |
| Senior above 67 | 68, 100 | 380 |

Each group is tested at its first and last age, so the 6/7, 15/16 and 19/20 boundaries are tested on both sides.

**The age-67 fault.** The senior row for 67 states the correct price, 380. A `// @known-issue: SKI-212, …` comment sits directly above it. The code returns 520 today, so that case is reported as a known issue and the run stays green. When SKI-212 is fixed, that case will pass and the test run will fail with a message to remove the marker.

**Assumptions**
- I took the doc comment as the spec. In particular, "senior from 67" means 67 itself is a senior.
- Ages are non-negative. The doc comment says nothing about negative ages, so I didn't test them.
- I added the "Senior above 67" row (68 and 100) on purpose. Without it, the senior price would only be tested by the case that currently fails.
- The code has an off-by-one: `case ...67` should be `..<67`. This is the cause of the fault. I left it alone as you asked.