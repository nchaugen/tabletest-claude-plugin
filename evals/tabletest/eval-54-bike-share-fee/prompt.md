Write tests for `TripFee.forMinutes` in `src/test/java/com/example/bikeshare/TripFeeTest.java`. Its JavaDoc has the rules. The project already depends on TableTest.

We know of one fault: a trip of exactly 30 minutes costs 25 kroner today. The fix is planned as BIKE-417, so do not change `TripFee` now. Until then the build must stay green, and it must tell us when the fix is in.
