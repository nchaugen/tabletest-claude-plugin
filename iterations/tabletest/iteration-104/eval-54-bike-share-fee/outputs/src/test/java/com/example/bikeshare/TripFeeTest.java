package com.example.bikeshare;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.tabletest.junit.Description;
import org.tabletest.junit.TableTest;

class TripFeeTest {

    @DisplayName("Charges a trip for each hour it starts once it passes the free limit, up to the maximum")
    @Description("""
        Open assumptions: negative trip lengths are not specified and are not tested. Each value set
        spans a whole hour band, from the first minute of the hour to its last.
        """)
    @TableTest("""
        Scenario               | Minutes     | Free Limit (minutes) | Fee Per Started Hour (kr) | Maximum Fee (kr) | Fee (kr)?
        Trip of no length      | 0           | 30                   | 25                        | 150              | 0
        // @known-issue: BIKE-417, a trip of exactly 30 minutes costs 25 kroner instead of being free
        At the free limit      | 30          | 30                   | 25                        | 150              | 0
        Within the first hour  | {31, 60}    | 30                   | 25                        | 150              | 25
        Within the second hour | {61, 120}   | 30                   | 25                        | 150              | 50
        Within the third hour  | {121, 180}  | 30                   | 25                        | 150              | 75
        Within the fourth hour | {181, 240}  | 30                   | 25                        | 150              | 100
        Within the fifth hour  | {241, 300}  | 30                   | 25                        | 150              | 125
        Within the sixth hour  | {301, 360}  | 30                   | 25                        | 150              | 150
        Beyond the maximum     | {361, 1440} | 30                   | 25                        | 150              | 150
        """)
    void chargesPerStartedHourUpToTheMaximum(
            int minutes, int freeLimitMinutes, int feePerStartedHour, int maximumFee, int fee) {
        // The limit, the rate and the maximum are fixed inside TripFee; the columns state them.
        assertEquals(fee, TripFee.forMinutes(minutes));
    }
}
