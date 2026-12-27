package com.example.bikeshare;

import org.tabletest.junit.TableTest;

import static org.junit.jupiter.api.Assertions.assertEquals;

class TripFeeTest {

    @TableTest("""
        Scenario                      | Trip (minutes) | Fee (kr)?
        Inside the free time          | {0, 29}        | 0
        // @known-issue: BIKE-417, a trip of 30 minutes costs 25 kroner
        Last free minute              | 30             | 0
        First hour                    | {31, 60}       | 25
        Second hour                   | {61, 120}      | 50
        Hour that reaches the maximum | {301, 360}     | 150
        Past the maximum              | {361, 1440}    | 150
        """)
    void chargesATripByItsLength(int minutes, int fee) {
        assertEquals(fee, TripFee.forMinutes(minutes));
    }
}
