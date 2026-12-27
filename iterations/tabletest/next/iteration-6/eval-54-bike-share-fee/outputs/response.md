I wrote `src/test/java/com/example/bikeshare/TripFeeTest.java`, and the build is green. `gradle test --offline` ran 17 cases: 16 passed, 1 was skipped, and 0 failed. The skipped case is the 30-minute row, which is the known fault.

**Test.** It is a single `@TableTest` that covers the whole fee rule, with these rows:
- **Free trips:** lengths 0 and 29 cost 0.
- **30 minutes:** it should cost 0 and is marked `// @known-issue: BIKE-417`. The row states the correct result (0), not the wrong 25. It runs but is skipped while `TripFee` still returns 25. Once BIKE-417 is fixed, the row passes, so the test fails and tells the team to remove the marker.
- **Hourly ladder:** each started hour has one row with its first and last minute (31 and 60 cost 25, 61 and 120 cost 50, and so on up to 301 and 360 at 150).
- **Cap:** 361 and 1440 minutes both cost 150.

The free limit (30), hourly rate (25) and max fee (150) are columns so the table shows where the boundaries sit. `forMinutes` takes only the minutes, so the test doesn't pass those columns to it.

**Build change.** `build.gradle` had `tabletest-junit:1.2.3`, which would treat the `@known-issue` line as a plain comment and fail the row. I raised it to `1.3.0`, the first version that supports the marker. `TripFee` is untouched.

**Assumptions:**
- "Up to 30 minutes is free" means exactly 30 is free, so the 30-minute fee should be 0.
- A trip of 0 minutes is valid and free.
- 1440 minutes (a full day) is an arbitrary "very long trip" value for the cap.

The first two are recorded in the `@Description`.