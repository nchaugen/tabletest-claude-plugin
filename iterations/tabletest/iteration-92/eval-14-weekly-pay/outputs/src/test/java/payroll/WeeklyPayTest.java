package payroll;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.math.BigDecimal;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.function.Executable;
import org.tabletest.junit.Description;
import org.tabletest.junit.TableTest;

class WeeklyPayTest {

    @DisplayName("Pays weekday hours past the overtime threshold at time-and-a-half")
    @Description("""
        Money and hours are compared by numeric value, so 815 and 815.00 are equal.
        """)
    @TableTest("""
        Scenario                 | Weekday Hours | Overtime Threshold (Hours) | Hourly Rate | Weekday Pay?
        No hours worked          | 0             | 40                         | 20          | 0
        Short week               | 8             | 40                         | 20          | 160
        Exactly at the threshold | 40            | 40                         | 20          | 800
        Half an hour past        | 40.5          | 40                         | 20          | 815
        One hour past            | 41            | 40                         | 20          | 830
        Two hours past           | 42            | 40                         | 20          | 860
        Fractional rate past     | 41            | 40                         | 18.50       | 767.75
        """)
    void paysWeekdayOvertimeAtTimeAndAHalf(
            BigDecimal weekdayHours, BigDecimal overtimeThreshold, BigDecimal hourlyRate, BigDecimal weekdayPay) {
        // The threshold is fixed inside the calculation; the column states the boundary the rows straddle.
        assertSameAmount(weekdayPay, WeeklyPay.weekdayPay(weekdayHours, hourlyRate));
    }

    @DisplayName("Pays Sunday and holiday hours at double time")
    @Description("""
        Weekday hours are held at zero in every row. Sunday and holiday hours past 40 stay at
        double time. Hours are never raised to a higher rate.
        """)
    @TableTest("""
        Scenario                       | Sunday Hours | Holiday Hours | Hourly Rate | Total Pay?
        Sunday shift                   | 4            | 0             | 20          | 160
        Longer Sunday shift            | 8            | 0             | 20          | 320
        Sunday hours past 40           | 45           | 0             | 20          | 1800
        Holiday shift                  | 0            | 4             | 20          | 160
        Longer holiday shift           | 0            | 8             | 20          | 320
        Holiday hours past 40          | 0            | 45            | 20          | 1800
        Sunday and holiday in one week | 8            | 4             | 20          | 480
        """)
    void paysSundayAndHolidayHoursAtDoubleTime(
            BigDecimal sundayHours, BigDecimal holidayHours, BigDecimal hourlyRate, BigDecimal totalPay) {
        assertSameAmount(totalPay, WeeklyPay.calculate(BigDecimal.ZERO, sundayHours, holidayHours, hourlyRate));
    }

    @DisplayName("Keeps Sunday and holiday hours out of the weekday overtime count")
    @Description("""
        This table covers only the interaction: whether premium hours count toward the weekday
        overtime threshold of 40. The single-rule tables above establish each rate.
        """)
    @TableTest("""
        Scenario                                 | Weekday Hours | Sunday Hours | Holiday Hours | Hourly Rate | Total Pay?
        Sunday hours take the week past 40       | 30            | 20           | 0             | 20          | 1400
        Holiday hours take the week past 40      | 30            | 0            | 20            | 20          | 1400
        Weekday overtime alongside premium hours | 41            | 8            | 8             | 20          | 1470
        """)
    void countsOnlyWeekdayHoursTowardOvertime(
            BigDecimal weekdayHours,
            BigDecimal sundayHours,
            BigDecimal holidayHours,
            BigDecimal hourlyRate,
            BigDecimal totalPay) {
        assertSameAmount(totalPay, WeeklyPay.calculate(weekdayHours, sundayHours, holidayHours, hourlyRate));
    }

    @DisplayName("Floors total pay at zero")
    @Description("""
        Assumption: the spec only rejects negative rates, so negative hours (corrections or
        deductions) are accepted, and are the only way total pay can go below zero.
        The floor applies to the total, not to each kind of hours separately.
        """)
    @TableTest("""
        Scenario                          | Weekday Hours | Sunday Hours | Holiday Hours | Hourly Rate | Total Pay?
        Negative weekday hours only       | -5            | 0            | 0             | 20          | 0
        Sunday deduction exceeds weekday  | 10            | -8           | 0             | 20          | 0
        Holiday deduction exceeds weekday | 10            | 0            | -8            | 20          | 0
        Deduction exactly cancels pay     | 8             | -4           | 0             | 20          | 0
        Deduction partly offsets pay      | 10            | -2           | 0             | 20          | 120
        """)
    void floorsTotalPayAtZero(
            BigDecimal weekdayHours,
            BigDecimal sundayHours,
            BigDecimal holidayHours,
            BigDecimal hourlyRate,
            BigDecimal totalPay) {
        assertSameAmount(totalPay, WeeklyPay.calculate(weekdayHours, sundayHours, holidayHours, hourlyRate));
    }

    @DisplayName("Rejects a negative hourly rate")
    @Description("""
        Hours are held at 10 weekday, 0 Sunday and 0 holiday; the rate alone decides acceptance.
        Assumption: a zero rate is valid (unpaid), only below zero is rejected.
        """)
    @TableTest("""
        Scenario             | Hourly Rate | Throws?
        Zero rate            | 0           |
        Just below zero rate | -0.01       | java.lang.IllegalArgumentException
        """)
    void rejectsNegativeHourlyRate(BigDecimal hourlyRate, Class<? extends Throwable> throws_) {
        assertEquals(throws_, thrownBy(() -> WeeklyPay.calculate(
                new BigDecimal("10"), BigDecimal.ZERO, BigDecimal.ZERO, hourlyRate)));
    }

    private static void assertSameAmount(BigDecimal expected, BigDecimal actual) {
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
