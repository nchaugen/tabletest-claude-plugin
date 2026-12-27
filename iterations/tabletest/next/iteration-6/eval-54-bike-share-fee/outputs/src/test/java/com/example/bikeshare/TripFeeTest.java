package com.example.bikeshare;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.tabletest.junit.Description;
import org.tabletest.junit.TableTest;
import org.junit.jupiter.api.DisplayName;

class TripFeeTest {

    @DisplayName("Charges 25 kroner for each started hour of a trip longer than 30 minutes, up to 150 kroner")
    @Description("""
        Free Up To, Hourly Rate and Max Fee are the policy values the rows straddle. TripFee.forMinutes
        takes only the trip length and has these values built in, so the test passes them nowhere;
        a row fails if the code disagrees with the column.
        Assumption: a trip of exactly 30 minutes is free ("up to 30 minutes"). TripFee currently
        charges 25 kroner for it (BIKE-417).
        """)
    @TableTest("""
        Scenario            | Trip Length (min) | Free Up To (min) | Hourly Rate (kr) | Max Fee (kr) | Fee (kr)?
        Short trip          | {0, 29}           | 30               | 25               | 150          | 0
        // @known-issue: BIKE-417, a trip of exactly 30 minutes is charged 25 kroner instead of being free
        On the free limit   | 30                | 30               | 25               | 150          | 0
        First hour started  | {31, 60}          | 30               | 25               | 150          | 25
        Second hour started | {61, 120}         | 30               | 25               | 150          | 50
        Third hour started  | {121, 180}        | 30               | 25               | 150          | 75
        Fourth hour started | {181, 240}        | 30               | 25               | 150          | 100
        Fifth hour started  | {241, 300}        | 30               | 25               | 150          | 125
        Sixth hour started  | {301, 360}        | 30               | 25               | 150          | 150
        Beyond six hours    | {361, 1440}       | 30               | 25               | 150          | 150
        """)
    void chargesForEachStartedHourUpToTheMaximum(
            int tripMinutes, int freeUpToMinutes, int hourlyRate, int maxFee, int fee) {
        assertEquals(fee, TripFee.forMinutes(tripMinutes));
    }
}
