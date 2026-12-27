package payroll;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.math.BigDecimal;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.function.Executable;
import org.tabletest.junit.Description;
import org.tabletest.junit.TableTest;

public class PayCalculatorTest {

    @DisplayName("Splits weekday hours into regular and overtime hours at the overtime threshold")
    @Description("""
        Only weekday hours count towards the threshold; Sunday and holiday hours never do.
        """)
    @TableTest("""
        Scenario                   | Weekday Hours | Overtime Threshold (hours) | Regular Hours? | Overtime Hours?
        No hours worked            | 0             | 40                         | 0              | 0
        Part week                  | 25.5          | 40                         | 25.5           | 0
        Last hour inside threshold | 40            | 40                         | 40             | 0
        First fraction past it     | 40.25         | 40                         | 40             | 0.25
        Full overtime week         | 50            | 40                         | 40             | 10
        """)
    void splitsWeekdayHoursAtTheOvertimeThreshold(
            BigDecimal weekdayHours, BigDecimal overtimeThresholdHours,
            BigDecimal regularHours, BigDecimal overtimeHours) {
        // The threshold is fixed inside the calculator; the column states the boundary the rows straddle.
        WeekdayHoursSplit split = PayCalculator.splitWeekdayHours(weekdayHours);

        assertEquals(0, regularHours.compareTo(split.regular()), "regular hours");
        assertEquals(0, overtimeHours.compareTo(split.overtime()), "overtime hours");
    }

    @DisplayName("Pays each kind of hour at its own multiple of the hourly rate")
    @Description("""
        Regular weekday hours pay 1x, weekday overtime 1.5x, Sunday and holiday hours 2x.
        Sunday and holiday hours are paid in full at double time and are not counted towards
        the weekday overtime threshold (assumption). The last row shows the kinds adding up.
        """)
    @TableTest("""
        Scenario                      | Weekday Hours | Sunday Hours | Holiday Hours | Hourly Rate | Weekly Pay?
        Weekday hours up to threshold | 40            | 0            | 0             | 20          | 800
        Weekday hours past threshold  | 50            | 0            | 0             | 20          | 1100
        Sunday hours only             | 0             | 8            | 0             | 20          | 320
        Holiday hours only            | 0             | 0            | 8             | 20          | 320
        All kinds in one week         | 45            | 8            | 4             | 15.50       | 1108.50
        """)
    void paysEachKindOfHourAtItsOwnMultiple(
            BigDecimal weekdayHours, BigDecimal sundayHours, BigDecimal holidayHours,
            BigDecimal hourlyRate, BigDecimal weeklyPay) {
        BigDecimal pay = PayCalculator.weeklyPay(weekdayHours, sundayHours, holidayHours, hourlyRate);

        assertEquals(0, weeklyPay.compareTo(pay));
    }

    @DisplayName("Floors the weekly pay at zero")
    @Description("""
        Assumption: negative hours are accepted as corrections to earlier weeks and net against
        the other hours worked; only the resulting total is floored, never an individual kind.
        """)
    @TableTest("""
        Scenario                         | Weekday Hours | Sunday Hours | Holiday Hours | Hourly Rate | Weekly Pay?
        Corrections exceed earnings      | 10            | -8           | 0             | 20          | 0
        Corrections equal earnings       | 16            | -8           | 0             | 20          | 0
        Earnings just exceed corrections | 17            | -8           | 0             | 20          | 20
        """)
    void floorsTheWeeklyPayAtZero(
            BigDecimal weekdayHours, BigDecimal sundayHours, BigDecimal holidayHours,
            BigDecimal hourlyRate, BigDecimal weeklyPay) {
        BigDecimal pay = PayCalculator.weeklyPay(weekdayHours, sundayHours, holidayHours, hourlyRate);

        assertEquals(0, weeklyPay.compareTo(pay));
    }

    @DisplayName("Rejects a negative hourly rate")
    @Description("""
        A rate of zero is accepted. Hours are held at a valid value because the hours do not
        influence whether the rate is rejected.
        """)
    @TableTest("""
        Scenario               | Weekday Hours | Sunday Hours | Holiday Hours | Hourly Rate | Throws?
        Zero rate              | {0, 10}       | 0            | 0             | 0           |
        Smallest negative rate | {0, 10}       | 0            | 0             | -0.01       | java.lang.IllegalArgumentException
        """)
    void rejectsANegativeHourlyRate(
            BigDecimal weekdayHours, BigDecimal sundayHours, BigDecimal holidayHours,
            BigDecimal hourlyRate, Class<? extends Throwable> throws_) {
        assertEquals(throws_, thrownBy(
                () -> PayCalculator.weeklyPay(weekdayHours, sundayHours, holidayHours, hourlyRate)));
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
