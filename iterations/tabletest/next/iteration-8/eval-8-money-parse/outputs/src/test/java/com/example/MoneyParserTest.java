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

    @DisplayName("Parses a decimal amount into money, and no input into no money")
    @Description("""
        Amounts are written with two decimal places and are compared with their scale,
        so 10.00 is expected as 10.00. A blank Input is a null input.
        Open: whether zero (0.00) is a valid amount is not specified and is not covered.
        """)
    @TableTest("""
        Scenario        | Input | Parsed?
        Whole amount    | 10.00 | 10.00
        Smallest amount | 0.01  | 0.01
        No input at all |       |
        """)
    void parsesAmountIntoMoney(String input, Money parsed) {
        assertEquals(parsed, parser.parse(input));
    }

    @DisplayName("Rejects input that is not a non-negative amount")
    @TableTest("""
        Scenario        | Input | Throws?
        Nothing typed   | ''    | java.lang.IllegalArgumentException
        Letters only    | abc   | java.lang.IllegalArgumentException
        Negative amount | -5.00 | java.lang.IllegalArgumentException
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
