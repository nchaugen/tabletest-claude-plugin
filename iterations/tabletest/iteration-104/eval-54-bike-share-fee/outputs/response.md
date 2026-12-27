I added `TripFeeTest.java` with one table-driven test, and the build is green. `gradle test` passes with the 30-minute row shown as SKIPPED. I didn't touch `TripFee`.

**Build change:** I raised `tabletest-junit` from 1.2.3 to 1.3.0 in `build.gradle`. The `// @known-issue` marker only works from 1.3.0. On 1.2.3 it is read as a plain comment, and the 30-minute row would fail the build.

**The known fault:**
- The 30-minute row sits in the table with the correct expectation of 0 kroner. A `// @known-issue: BIKE-417` line above it explains why.
- While `TripFee` returns 25, the row is skipped and the build stays green.
- Once the fix lands, that row passes. The test then fails and asks you to remove the marker, which is how the build tells you the fix is in.

**What the table covers:**
- Each of the six hour bands is one row, with the first and last minute of the band as a value set: 31 and 60, 61 and 120, and so on up to 301 and 360. That puts a test on both sides of every hour boundary.
- A trip of 0 minutes is free.
- The cap is covered by a row for 361 and 1440 minutes, which cost 150 kroner.
- The free limit (30), rate (25) and maximum (150) are columns, so the thresholds show in the table. `TripFee.forMinutes` doesn't take them as arguments, so the test method accepts them as unused parameters.

I didn't test negative trip lengths, because the JavaDoc doesn't say what they should do. The `@Description` records that as an assumption.

I ran the table formatter and `gradle test --offline`, and that was the only verification.