package payroll;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.math.BigDecimal;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.function.Executable;
import org.tabletest.junit.Description;
import org.tabletest.junit.TableTest;

public class WeeklyPayTest {

    @DisplayName("Pays weekday hours past the overtime threshold at time-and-a-half")
    @Description("""
        Only weekday hours are in play; Sunday and holiday hours are zero in every row.
        Hours may be fractional.
        """)
    @TableTest("""
        Scenario                   | Weekday Hours | Overtime Threshold (Hours) | Hourly Rate | Weekly Pay?
        No hours worked            | 0             | 40                         | 20          | 0
        Well below the threshold   | 25            | 40                         | 20          | 500
        Last hour at the base rate | 40            | 40                         | 20          | 800
        Part of an hour past it    | 40.5          | 40                         | 20          | 815
        First full hour past it    | 41            | 40                         | 20          | 830
        Second hour past it        | 42            | 40                         | 20          | 860
        """)
    void paysWeekdayOvertimeAtTimeAndAHalf(
            BigDecimal weekdayHours, int overtimeThreshold, BigDecimal hourlyRate, BigDecimal weeklyPay) {
        assertPay(weeklyPay, WeeklyPay.calculate(weekdayHours, BigDecimal.ZERO, BigDecimal.ZERO, hourlyRate));
    }

    @DisplayName("Pays Sunday and holiday hours at double time whatever the weekday hours")
    @Description("""
        Sunday and holiday hours do not count toward the weekday overtime threshold of 40 hours,
        and weekday overtime is unchanged by them.
        """)
    @TableTest("""
        Scenario                            | Weekday Hours | Sunday Hours | Holiday Hours | Hourly Rate | Weekly Pay?
        Sunday hours only                   | 0             | 8            | 0             | 20          | 320
        Holiday hours only                  | 0             | 0            | 8             | 20          | 320
        Sunday and holiday in the same week | 0             | 4            | 4             | 20          | 320
        Part of an hour on Sunday           | 0             | 0.5          | 0             | 20          | 20
        Weekday hours plus Sunday below 40  | 30            | 20           | 0             | 20          | 1400
        Weekday overtime plus premium hours | 45            | 8            | 8             | 20          | 1590
        """)
    void paysSundayAndHolidayHoursAtDoubleTime(
            BigDecimal weekdayHours,
            BigDecimal sundayHours,
            BigDecimal holidayHours,
            BigDecimal hourlyRate,
            BigDecimal weeklyPay) {
        assertPay(weeklyPay, WeeklyPay.calculate(weekdayHours, sundayHours, holidayHours, hourlyRate));
    }

    @DisplayName("Floors weekly pay at the minimum pay")
    @Description("""
        Assumption: negative hours are accepted as corrections to a week's hours (the spec only
        rejects a negative rate), so the computed total can fall below zero and is raised to the
        minimum. Open: should negative hours be rejected instead?
        """)
    @TableTest("""
        Scenario                           | Weekday Hours | Sunday Hours | Holiday Hours | Hourly Rate | Minimum Pay | Weekly Pay?
        Correction leaves a positive total | 10            | -2           | 0             | 20          | 0           | 120
        Correction cancels the whole total | 10            | -5           | 0             | 20          | 0           | 0
        Correction exceeds the total       | 10            | -6           | 0             | 20          | 0           | 0
        Negative holiday hours alone       | 0             | 0            | -1            | 20          | 0           | 0
        Negative weekday hours alone       | -10           | 0            | 0             | 20          | 0           | 0
        Zero hourly rate                   | 10            | 5            | 5             | 0           | 0           | 0
        """)
    void floorsWeeklyPayAtZero(
            BigDecimal weekdayHours,
            BigDecimal sundayHours,
            BigDecimal holidayHours,
            BigDecimal hourlyRate,
            BigDecimal minimumPay,
            BigDecimal weeklyPay) {
        assertPay(weeklyPay, WeeklyPay.calculate(weekdayHours, sundayHours, holidayHours, hourlyRate));
    }

    @DisplayName("Rejects a negative hourly rate")
    @Description("""
        Weekday hours are held at 8 in every row; the rate alone decides acceptance.
        A zero rate is accepted.
        """)
    @TableTest("""
        Scenario        | Hourly Rate | Throws?
        Zero rate       | 0           |
        Just below zero | -0.01       | java.lang.IllegalArgumentException
        """)
    void rejectsNegativeHourlyRate(BigDecimal hourlyRate, Class<? extends Throwable> throws_) {
        assertEquals(
                throws_,
                thrownBy(() -> WeeklyPay.calculate(
                        new BigDecimal("8"), BigDecimal.ZERO, BigDecimal.ZERO, hourlyRate)));
    }

    private static void assertPay(BigDecimal expected, BigDecimal actual) {
        assertEquals(0, expected.compareTo(actual), "expected " + expected + " but was " + actual);
    }

    private static Class<? extends Throwable> thrownBy(Executable action) {
        try {
            action.execute();
            return null;
        } catch (Throwable thrown) {
            return thrown.getClass();
        }
    }
}
