package com.example.bikeshare;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.tabletest.junit.Description;
import org.tabletest.junit.TableTest;

class TripFeeTest {

    @DisplayName("Charges each started hour of a trip past the free period")
    @Description("""
        A trip of exactly 30 minutes is free by the rules but is not in this table: it is the known
        fault BIKE-417, pinned by chargesAFullHourAtTheFreeLimitUntilBike417IsFixed below.
        Negative durations are not specified and are not tested.
        """)
    @TableTest("""
        Scenario               | Trip Minutes | Free Up To (min) | Rate Per Started Hour (kr) | Fee (kr)?
        Inside the free period | {0, 29}      | 30               | 25                         | 0
        Within the first hour  | {31, 60}     | 30               | 25                         | 25
        Within the second hour | {61, 120}    | 30               | 25                         | 50
        Within the third hour  | {121, 180}   | 30               | 25                         | 75
        Within the fourth hour | {181, 240}   | 30               | 25                         | 100
        Within the fifth hour  | {241, 300}   | 30               | 25                         | 125
        """)
    void chargesEachStartedHourPastTheFreePeriod(
            int tripMinutes, int freeUpToMinutes, int ratePerStartedHour, int fee) {
        assertEquals(fee, TripFee.forMinutes(tripMinutes));
    }

    @DisplayName("Caps the fee of a long trip")
    @TableTest("""
        Scenario                         | Trip Minutes | Rate Per Started Hour (kr) | Fee Cap (kr) | Fee (kr)?
        Fifth hour just ended            | 300          | 25                         | 150          | 125
        Sixth hour, fee reaches the cap  | {301, 360}   | 25                         | 150          | 150
        Seventh hour, fee would pass cap | 361          | 25                         | 150          | 150
        """)
    void capsTheFeeOfALongTrip(
            int tripMinutes, int ratePerStartedHour, int feeCap, int fee) {
        assertEquals(fee, TripFee.forMinutes(tripMinutes));
    }

    /**
     * Known fault BIKE-417: by the rules a trip of exactly 30 minutes is free (0 kr), but today it
     * costs 25 kr. This test pins today's behaviour so the build stays green, and fails as soon as
     * the fix lands. When it does: delete this test and add 30 to the free-period row above.
     */
    @Test
    void chargesAFullHourAtTheFreeLimitUntilBike417IsFixed() {
        assertEquals(25, TripFee.forMinutes(30),
                "BIKE-417 appears to be fixed: a 30 minute trip no longer costs 25 kr. "
                        + "Delete this test and add 30 to the free-period row (fee 0) in "
                        + "chargesEachStartedHourPastTheFreePeriod.");
    }
}
