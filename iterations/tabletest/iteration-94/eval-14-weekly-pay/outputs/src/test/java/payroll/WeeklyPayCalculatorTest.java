package payroll;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.math.BigDecimal;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.function.Executable;
import org.tabletest.junit.Description;
import org.tabletest.junit.TableTest;

public class WeeklyPayCalculatorTest {

    private static final BigDecimal NONE = BigDecimal.ZERO;

    @DisplayName("Pays weekday hours past the overtime threshold at time-and-a-half")
    @Description("""
        Sunday and holiday hours are zero in every row. Open question: pay is compared
        numerically here; rounding to whole cents is not yet specified.
        """)
    @TableTest("""
        Scenario               | Weekday Hours | Overtime Threshold (Policy) | Hourly Rate | Weekly Pay?
        No hours worked        | 0             | 40                          | 20          | 0
        Below the threshold    | 39            | 40                          | 20          | 780
        At the threshold       | 40            | 40                          | 20          | 800
        Half an hour past      | 40.5          | 40                          | 20          | 815
        One hour past          | 41            | 40                          | 20          | 830
        Two hours past         | 42            | 40                          | 20          | 860
        Fractional hourly rate | 42            | 40                          | 18.50       | 795.50
        """)
    void paysWeekdayOvertimeAtTimeAndAHalf(
            BigDecimal weekdayHours, int overtimeThreshold, BigDecimal hourlyRate, BigDecimal weeklyPay) {
        assertPay(weeklyPay, WeeklyPayCalculator.calculate(weekdayHours, NONE, NONE, hourlyRate));
    }

    @DisplayName("Pays Sunday and holiday hours at double time")
    @Description("""
        Weekday hours are zero in every row. Sunday and holiday are separate inputs that
        each earn double time, so they are one table with a column per member.
        """)
    @TableTest("""
        Scenario                            | Sunday Hours | Holiday Hours | Hourly Rate | Weekly Pay?
        Sunday work only                    | 8            | 0             | 20          | 320
        Holiday work only                   | 0            | 8             | 20          | 320
        Sunday and holiday in the same week | 8            | 4             | 20          | 480
        Sunday hours beyond 40              | 45           | 0             | 20          | 1800
        Holiday hours beyond 40             | 0            | 45            | 20          | 1800
        """)
    void paysSundayAndHolidayAtDoubleTime(
            BigDecimal sundayHours, BigDecimal holidayHours, BigDecimal hourlyRate, BigDecimal weeklyPay) {
        assertPay(weeklyPay, WeeklyPayCalculator.calculate(NONE, sundayHours, holidayHours, hourlyRate));
    }

    @DisplayName("Keeps Sunday and holiday hours out of the weekday overtime count")
    @Description("""
        Interaction between the two rules above: premium hours neither push weekday hours into
        overtime nor stack a further multiplier on weekday overtime.
        """)
    @TableTest("""
        Scenario                           | Weekday Hours | Sunday Hours | Holiday Hours | Hourly Rate | Weekly Pay?
        Weekday at threshold, plus Sunday  | 40            | 8            | 0             | 20          | 1120
        Weekday at threshold, plus holiday | 40            | 0            | 8             | 20          | 1120
        Weekday overtime, plus both        | 41            | 8            | 4             | 20          | 1310
        """)
    void countsOnlyWeekdayHoursTowardOvertime(
            BigDecimal weekdayHours, BigDecimal sundayHours, BigDecimal holidayHours,
            BigDecimal hourlyRate, BigDecimal weeklyPay) {
        assertPay(weeklyPay, WeeklyPayCalculator.calculate(weekdayHours, sundayHours, holidayHours, hourlyRate));
    }

    @DisplayName("Floors total pay at zero")
    @Description("""
        Assumption: negative hours are accepted as corrections (e.g. a clawback of hours paid in
        error); they are the only way the total can fall below zero, since negative rates are rejected.
        """)
    @TableTest("""
        Scenario                    | Weekday Hours | Sunday Hours | Holiday Hours | Hourly Rate | Weekly Pay?
        Correction exceeds earnings | -5            | 2            | 0             | 20          | 0
        Correction cancels earnings | -5            | 2.5          | 0             | 20          | 0
        Earnings just exceed it     | -4.5          | 2.5          | 0             | 20          | 10
        """)
    void floorsTotalPayAtZero(
            BigDecimal weekdayHours, BigDecimal sundayHours, BigDecimal holidayHours,
            BigDecimal hourlyRate, BigDecimal weeklyPay) {
        assertPay(weeklyPay, WeeklyPayCalculator.calculate(weekdayHours, sundayHours, holidayHours, hourlyRate));
    }

    @DisplayName("Rejects a negative hourly rate")
    @Description("""
        Assumption: a rate of zero is valid; only values below zero are rejected.
        Hours do not influence the validation, so rows cover both none and some weekday hours.
        """)
    @TableTest("""
        Scenario               | Weekday Hours | Hourly Rate | Throws?
        Zero rate              | {0, 8}        | 0           |
        Smallest negative rate | {0, 8}        | -0.01       | java.lang.IllegalArgumentException
        """)
    void rejectsNegativeHourlyRate(
            BigDecimal weekdayHours, BigDecimal hourlyRate, Class<? extends Throwable> throwsType) {
        assertEquals(throwsType, thrownBy(
                () -> WeeklyPayCalculator.calculate(weekdayHours, NONE, NONE, hourlyRate)));
    }

    private static void assertPay(BigDecimal expected, BigDecimal actual) {
        assertEquals(0, expected.compareTo(actual), "expected pay " + expected + " but was " + actual);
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
