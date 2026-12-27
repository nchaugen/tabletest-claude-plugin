package com.example;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.time.LocalDate;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.function.Executable;
import org.tabletest.junit.Description;
import org.tabletest.junit.TableTest;

public class DateParserTest {

    private final DateParser parser = new DateParser();

    @DisplayName("Parses a date written in a supported format")
    @Description("""
        Slash dates are day first (dd/MM/yyyy). Assumption: a two-digit year is
        read as year-month-day in the 2000s. A null input yields null.
        """)
    @TableTest("""
        Scenario     | Input      | Date?
        ISO format   | 2024-01-15 | 2024-01-15
        Slash format | 15/01/2024 | 2024-01-15
        Short year   | 24-01-15   | 2024-01-15
        No input     |            |
        """)
    void parsesDate(String input, LocalDate date) {
        assertEquals(date, parser.parseDate(input));
    }

    @DisplayName("Rejects an empty input")
    @TableTest("""
        Scenario     | Input | Throws?
        Empty string | ''    | java.lang.IllegalArgumentException
        """)
    void rejectsEmptyInput(String input, Class<? extends Throwable> throws_) {
        assertEquals(throws_, thrownBy(() -> parser.parseDate(input)));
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
