package com.example;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.math.BigDecimal;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.function.Executable;
import org.tabletest.junit.Description;
import org.tabletest.junit.TableTest;
import org.tabletest.junit.TypeConverter;

public class MoneyParserTest {

    private final MoneyParser parser = new MoneyParser();

    @DisplayName("Parses a decimal amount into Money")
    @Description("""
        A blank input is a null input, and a blank Money is null.
        Assumption: the amount keeps the scale it was written with ("10.00" is 10.00, not 10).
        """)
    @TableTest("""
        Scenario                | Input | Money?
        Whole amount with cents | 10.00 | 10.00
        Smallest amount         | 0.01  | 0.01
        Absent input            |       |
        """)
    void parsesDecimalAmount(String input, Money money) {
        assertEquals(money, parser.parse(input));
    }

    @DisplayName("Rejects input that is not a non-negative decimal amount")
    @Description("""
        Assumption: zero is not covered by the requirements and is left untested here.
        """)
    @TableTest("""
        Scenario       | Input | Throws?
        Empty string   | ''    | java.lang.IllegalArgumentException
        Letters only   | abc   | java.lang.IllegalArgumentException
        Negative value | -5.00 | java.lang.IllegalArgumentException
        """)
    void rejectsInvalidAmount(String input, Class<? extends Throwable> throws_) {
        assertEquals(throws_, thrownBy(() -> parser.parse(input)));
    }

    @TypeConverter
    public static Money parseMoney(String amount) {
        return new Money(new BigDecimal(amount));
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
