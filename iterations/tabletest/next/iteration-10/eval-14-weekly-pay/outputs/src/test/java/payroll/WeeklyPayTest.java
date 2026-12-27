package payroll;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.math.BigDecimal;
import java.util.Map;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.function.Executable;
import org.tabletest.junit.Description;
import org.tabletest.junit.TableTest;
import org.tabletest.junit.TypeConverter;

/**
 * Amounts are compared by value, so 40 and 40.00 are the same. Hours are decimal (40.5 is forty and a half).
 */
public class WeeklyPayTest {

    @DisplayName("Splits weekday hours into base-rate and overtime hours")
    @TableTest("""
        Scenario              | Weekday Hours | Overtime Threshold (Policy) | Regular Hours? | Overtime Hours?
        No hours worked       | 0             | 40                          | 0              | 0
        Part week             | 32            | 40                          | 32             | 0
        Last hour at the base | 40            | 40                          | 40             | 0
        First overtime moment | 40.5          | 40                          | 40             | 0.5
        """)
    void splitsWeekdayHours(BigDecimal weekdayHours, BigDecimal overtimeThreshold,
                            BigDecimal regularHours, BigDecimal overtimeHours) {
        WeekdayHours split = WeeklyPay.splitWeekdayHours(weekdayHours);
        assertSameAmount(regularHours, split.regular());
        assertSameAmount(overtimeHours, split.overtime());
    }

    @DisplayName("Pays each kind of hour at its own multiple of the hourly rate")
    @Description("""
        Hours are already classified here; the cell lists only the kinds worked (missing kinds are zero).
        Multipliers are not inputs of the calculation, so they show in the pay at a rate of 20:
        base-rate hours 20 each, overtime 30, Sunday 40, holiday 40.
        """)
    @TableTest("""
        Scenario               | Hours Worked                                      | Hourly Rate | Gross Pay?
        No hours worked        | [:]                                               | 20          | 0
        Base-rate hours        | [regular: 40]                                     | 20          | 800
        Hours beyond 40        | [overtime: 10]                                    | 20          | 300
        Sunday work            | [sunday: 8]                                       | 20          | 320
        Holiday work           | [holiday: 8]                                      | 20          | 320
        Fractional rate        | [overtime: 2]                                     | 15.75       | 47.25
        Every kind in one week | [regular: 40, overtime: 5, sunday: 8, holiday: 4] | 20          | 1430
        """)
    void paysEachKindOfHourAtItsMultiplier(PaidHours hoursWorked, BigDecimal hourlyRate, BigDecimal grossPay) {
        assertSameAmount(grossPay, WeeklyPay.grossPay(hoursWorked, hourlyRate));
    }

    @DisplayName("Counts only weekday hours toward the overtime threshold")
    @Description("""
        Assumption: Sunday and holiday hours never count toward the 40 weekday hours.
        """)
    @TableTest("""
        Scenario                            | Weekday Hours | Sunday Hours | Holiday Hours | Hourly Rate | Weekly Pay?
        Full weekday week plus weekend work | 40            | 8            | 8             | 20          | 1440
        Overtime alongside weekend work     | 45            | 8            | 4             | 20          | 1430
        """)
    void countsOnlyWeekdayHoursTowardOvertime(BigDecimal weekdayHours, BigDecimal sundayHours,
                                              BigDecimal holidayHours, BigDecimal hourlyRate,
                                              BigDecimal weeklyPay) {
        assertSameAmount(weeklyPay, WeeklyPay.calculate(weekdayHours, sundayHours, holidayHours, hourlyRate));
    }

    @DisplayName("Floors weekly pay at zero")
    @Description("""
        Assumption: the only rejected input is a negative rate, so negative hours (corrections) are accepted
        and can net the week below zero.
        """)
    @TableTest("""
        Scenario                   | Weekday Hours | Sunday Hours | Holiday Hours | Hourly Rate | Weekly Pay?
        Corrections leave a credit | 10            | -4           | 0             | 20          | 40
        Corrections exceed hours   | 10            | -6           | 0             | 20          | 0
        """)
    void floorsWeeklyPayAtZero(BigDecimal weekdayHours, BigDecimal sundayHours, BigDecimal holidayHours,
                               BigDecimal hourlyRate, BigDecimal weeklyPay) {
        assertSameAmount(weeklyPay, WeeklyPay.calculate(weekdayHours, sundayHours, holidayHours, hourlyRate));
    }

    @DisplayName("Rejects a negative hourly rate")
    @Description("""
        Assumption: a rate of zero is valid; only a rate below zero is rejected.
        """)
    @TableTest("""
        Scenario        | Hourly Rate | Throws?
        Zero rate       | 0           |
        Just below zero | -0.01       | java.lang.IllegalArgumentException
        """)
    void rejectsNegativeHourlyRate(BigDecimal hourlyRate, Class<? extends Throwable> throws_) {
        assertEquals(throws_, thrownBy(() -> WeeklyPay.calculate(
                BigDecimal.TEN, BigDecimal.ZERO, BigDecimal.ZERO, hourlyRate)));
    }

    @TypeConverter
    public static PaidHours parsePaidHours(Map<String, String> hours) {
        return new PaidHours(
                amount(hours, "regular"), amount(hours, "overtime"),
                amount(hours, "sunday"), amount(hours, "holiday"));
    }

    private static BigDecimal amount(Map<String, String> hours, String kind) {
        return new BigDecimal(hours.getOrDefault(kind, "0"));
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
