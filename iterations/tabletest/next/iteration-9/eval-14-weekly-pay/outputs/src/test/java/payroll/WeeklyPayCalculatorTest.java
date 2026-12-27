package payroll;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.math.BigDecimal;
import org.junit.jupiter.api.DisplayName;
import org.tabletest.junit.Description;
import org.tabletest.junit.TableTest;

class WeeklyPayCalculatorTest {

    @DisplayName("Pays weekday hours beyond the overtime threshold at time-and-a-half")
    @Description("""
        Sunday and holiday hours are zero in every row. Hours may be fractional, so the
        threshold is straddled at half an hour.
        """)
    @TableTest("""
        Scenario                      | Weekday Hours | Overtime Threshold (hours) | Hourly Rate | Weekly Pay?
        Well under the threshold      | 32            | 40                         | 20          | 640
        At the threshold              | 40            | 40                         | 20          | 800
        Half an hour past             | 40.5          | 40                         | 20          | 815
        Hour past                     | 41            | 40                         | 20          | 830
        Fractional rate with overtime | 50            | 40                         | 15.50       | 852.50
        """)
    void paysWeekdayOvertimeAtTimeAndAHalf(
            BigDecimal weekdayHours, BigDecimal overtimeThreshold, BigDecimal hourlyRate, BigDecimal weeklyPay) {
        // The threshold is fixed inside the calculator; the column states where the rows straddle it.
        assertPay(weeklyPay, WeeklyPayCalculator.calculate(
                weekdayHours, BigDecimal.ZERO, BigDecimal.ZERO, hourlyRate));
    }

    @DisplayName("Pays Sunday and holiday hours at double time")
    @Description("""
        Weekday hours are zero in every row. Long premium weeks show that double time
        never turns into anything higher.
        """)
    @TableTest("""
        Scenario                    | Sunday Hours | Holiday Hours | Hourly Rate | Weekly Pay?
        Sunday shift                | 8            | 0             | 20          | 320
        Holiday shift               | 0            | 8             | 20          | 320
        Sunday and holiday together | 8            | 8             | 20          | 640
        Sunday beyond 40 hours      | 45           | 0             | 20          | 1800
        Holiday beyond 40 hours     | 0            | 45            | 20          | 1800
        Premium hours totalling 50  | 25           | 25            | 20          | 2000
        """)
    void paysSundayAndHolidayHoursAtDoubleTime(
            BigDecimal sundayHours, BigDecimal holidayHours, BigDecimal hourlyRate, BigDecimal weeklyPay) {
        assertPay(weeklyPay, WeeklyPayCalculator.calculate(
                BigDecimal.ZERO, sundayHours, holidayHours, hourlyRate));
    }

    @DisplayName("Counts only weekday hours toward the overtime threshold")
    @Description("""
        Assumption: Sunday and holiday hours are paid on their own and never count toward the
        weekday threshold, so they neither trigger nor increase weekday overtime. Open: confirm
        with payroll policy.
        """)
    @TableTest("""
        Scenario                              | Weekday Hours | Sunday Hours | Holiday Hours | Hourly Rate | Weekly Pay?
        Full weekday week plus premium shifts | 40            | 8            | 8             | 20          | 1440
        Weekday overtime plus a Sunday shift  | 41            | 8            | 0             | 20          | 1150
        """)
    void keepsPremiumHoursOutOfTheOvertimeThreshold(
            BigDecimal weekdayHours, BigDecimal sundayHours, BigDecimal holidayHours,
            BigDecimal hourlyRate, BigDecimal weeklyPay) {
        assertPay(weeklyPay, WeeklyPayCalculator.calculate(
                weekdayHours, sundayHours, holidayHours, hourlyRate));
    }

    @DisplayName("Floors total pay at zero")
    @Description("""
        Assumption: hours may be negative (payroll corrections for hours overpaid in an earlier
        week), which is the only way total pay can fall below zero. The floor applies to the
        weekly total, not to each kind of hours separately.
        """)
    @TableTest("""
        Scenario                          | Weekday Hours | Sunday Hours | Holiday Hours | Hourly Rate | Weekly Pay?
        Only a correction                 | -5            | 0            | 0             | 20          | 0
        Correction outweighs earnings     | 5             | -10          | 0             | 20          | 0
        Correction cancels earnings       | 10            | -5           | 0             | 20          | 0
        Earnings just outweigh correction | 10            | -4           | 0             | 20          | 40
        Holiday correction outweighs pay  | 5             | 0            | -10           | 20          | 0
        """)
    void floorsTotalPayAtZero(
            BigDecimal weekdayHours, BigDecimal sundayHours, BigDecimal holidayHours,
            BigDecimal hourlyRate, BigDecimal weeklyPay) {
        assertPay(weeklyPay, WeeklyPayCalculator.calculate(
                weekdayHours, sundayHours, holidayHours, hourlyRate));
    }

    @DisplayName("Rejects a negative hourly rate")
    @Description("A weekday-only week of 40 hours is used in every row.")
    @TableTest("""
        Scenario             | Hourly Rate | Throws?
        Zero rate            | 0           |
        Just below zero rate | -0.01       | java.lang.IllegalArgumentException
        """)
    void rejectsNegativeHourlyRate(BigDecimal hourlyRate, Class<? extends Throwable> throwsType) {
        assertEquals(throwsType, thrownBy(() -> WeeklyPayCalculator.calculate(
                new BigDecimal("40"), BigDecimal.ZERO, BigDecimal.ZERO, hourlyRate)));
    }

    // helpers

    private static void assertPay(BigDecimal expected, BigDecimal actual) {
        assertEquals(0, expected.compareTo(actual), "expected pay " + expected + " but was " + actual);
    }

    private static Class<? extends Throwable> thrownBy(org.junit.jupiter.api.function.Executable action) {
        try {
            action.execute();
            return null;
        } catch (Throwable thrown) {
            return thrown.getClass();
        }
    }
}
