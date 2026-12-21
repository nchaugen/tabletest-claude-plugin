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
        A null input is not an error: it yields no Money (a blank Input cell is null).
        Assumption: amounts are written with a decimal point, and the parsed amount
        keeps the scale of the input text.
        """)
    @TableTest("""
        Scenario      | Input | Parsed?
        Whole amount  | 10.00 | 10.00
        Smallest cent | 0.01  | 0.01
        Absent input  |       |
        """)
    void parsesAmountIntoMoney(String input, Money parsed) {
        assertEquals(parsed, parser.parse(input));
    }

    @DisplayName("Rejects input that is not a non-negative amount")
    @TableTest("""
        Scenario       | Input | Throws?
        Empty text     | ''    | java.lang.IllegalArgumentException
        Letters only   | abc   | java.lang.IllegalArgumentException
        Negative value | -5.00 | java.lang.IllegalArgumentException
        """)
    void rejectsInvalidAmount(String input, Class<? extends Throwable> throwsType) {
        assertEquals(throwsType, thrownBy(() -> parser.parse(input)));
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
