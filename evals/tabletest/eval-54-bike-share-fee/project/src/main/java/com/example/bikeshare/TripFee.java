package com.example.bikeshare;

/**
 * Knows the fee for a trip on a shared bike.
 */
public final class TripFee {

    private TripFee() {
    }

    /**
     * The fee in kroner for a trip of so many minutes.
     * <ul>
     *   <li>A trip of up to 30 minutes is free.</li>
     *   <li>A longer trip costs 25 kroner for each hour that it starts, counted from the start of
     *       the trip.</li>
     *   <li>A trip never costs more than 150 kroner.</li>
     * </ul>
     */
    public static int forMinutes(int minutes) {
        if (minutes < 30) {
            return 0;
        }
        int startedHours = (minutes + 59) / 60;
        return Math.min(startedHours * 25, 150);
    }
}
