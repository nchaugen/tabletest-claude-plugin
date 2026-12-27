Write tests for `DayPass.price(for:)` in `Tests/SlopeTests/DayPassTests.swift`. Its doc comment has the rules. The package already depends on TableTest.

We know of one fault: a skier of 67 pays the adult price today. The fix is planned as SKI-212, so do not change `DayPass` now. Until then the test run must stay green, and it must tell us when the fix is in.
