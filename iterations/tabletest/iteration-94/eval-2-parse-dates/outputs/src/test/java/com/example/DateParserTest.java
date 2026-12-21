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
        Assumptions (open for confirmation): slash format is day/month/year, short year is
        yy-MM-dd, and a two-digit year belongs to the 2000s. A null input yields null.
        """)
    @TableTest("""
        Scenario                   | Input      | Parsed?
        ISO format                 | 2024-01-15 | 2024-01-15
        Slash format, day above 12 | 15/01/2024 | 2024-01-15
        Slash format, day below 13 | 05/01/2024 | 2024-01-05
        Short year                 | 24-01-15   | 2024-01-15
        No input                   |            |
        """)
    void parsesDate(String input, LocalDate parsed) {
        assertEquals(parsed, parser.parseDate(input));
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
