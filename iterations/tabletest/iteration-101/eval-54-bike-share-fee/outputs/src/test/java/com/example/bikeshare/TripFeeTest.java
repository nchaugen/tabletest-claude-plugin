package com.example.bikeshare;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.tabletest.junit.Description;
import org.tabletest.junit.TableTest;

class TripFeeTest {

    @DisplayName("Charges nothing for a trip below the free limit")
    @Description("""
        A trip of exactly the free limit is not in this table: it is the known fault BIKE-417,
        pinned in its own table below.
        """)
    @TableTest("""
        Scenario                 | Minutes | Free Limit (minutes) | Fee (kroner)?
        Anywhere below the limit | {0, 29} | 30                   | 0
        """)
    void chargesNothingBelowTheFreeLimit(int minutes, int freeLimitMinutes, int fee) {
        assertEquals(fee, TripFee.forMinutes(minutes));
    }

    @DisplayName("Charges 25 kroner for each hour a longer trip starts")
    @Description("""
        Hours are counted from the start of the trip, so minute 31 starts the first hour and
        minute 61 starts the second. The 25 kroner rate is held for all rows.
        """)
    @TableTest("""
        Scenario            | Minutes    | Started Hours | Fee (kroner)?
        Inside the 1st hour | {31, 60}   | 1             | 25
        Inside the 2nd hour | {61, 120}  | 2             | 50
        Inside the 3rd hour | {121, 180} | 3             | 75
        Inside the 4th hour | {181, 240} | 4             | 100
        Inside the 5th hour | {241, 300} | 5             | 125
        Inside the 6th hour | {301, 360} | 6             | 150
        """)
    void chargesForEachStartedHour(int minutes, int startedHours, int fee) {
        assertEquals(fee, TripFee.forMinutes(minutes));
    }

    @DisplayName("Caps the fee of a long trip")
    @Description("""
        The 7th started hour would cost 175 kroner uncapped. The last minute of the 6th hour
        (360) is in the table above and straddles the cap with the first row here.
        """)
    @TableTest("""
        Scenario        | Minutes    | Fee Cap (kroner) | Fee (kroner)?
        Past the cap    | {361, 420} | 150              | 150
        A day-long trip | 1440       | 150              | 150
        """)
    void capsTheFee(int minutes, int feeCap, int fee) {
        assertEquals(fee, TripFee.forMinutes(minutes));
    }

    @DisplayName("KNOWN FAULT BIKE-417: charges 25 kroner for a trip of exactly the free limit")
    @Description("""
        Per the rules a trip of up to 30 minutes is free, so 30 minutes should cost 0 kroner. Today
        it costs 25. This table pins the faulty behaviour so the build stays green until BIKE-417
        lands, and it FAILS once the fix is in. When it does: delete this method and add 30 to
        the Minutes value set of the free-limit table (0, 29 becomes 0, 30).
        """)
    @TableTest("""
        Scenario             | Minutes | Free Limit (minutes) | Fee Today (kroner)?
        Exactly at the limit | 30      | 30                   | 25
        """)
    void pinsBike417UntilItIsFixed(int minutes, int freeLimitMinutes, int feeToday) {
        assertEquals(feeToday, TripFee.forMinutes(minutes),
                "BIKE-417 appears to be fixed: a trip of 30 minutes no longer costs 25 kroner. "
                        + "Delete this test and add 30 to the free-limit table.");
    }
}
