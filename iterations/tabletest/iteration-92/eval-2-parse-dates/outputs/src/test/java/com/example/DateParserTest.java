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
        Assumptions: slash dates are day first (dd/MM/yyyy); short-year dates are
        year first (yy-MM-dd) and read as 20yy. "24-01-15" is also readable as
        24 January 2015 - the row fixes the year-first reading.
        Open: how two-digit years are placed in a century is not specified; only 20yy is pinned.
        """)
    @TableTest("""
        Scenario                | Input      | Parsed Date?
        ISO format              | 2024-01-15 | 2024-01-15
        Slash format            | 15/01/2024 | 2024-01-15
        Slash format, day first | 05/01/2024 | 2024-01-05
        Short year              | 24-01-15   | 2024-01-15
        No input                |            |
        """)
    void parsesDateInSupportedFormat(String input, LocalDate parsedDate) {
        assertEquals(parsedDate, parser.parseDate(input));
    }

    @DisplayName("Rejects an empty input")
    @TableTest("""
        Scenario     | Input | Throws?
        Empty string | ''    | java.lang.IllegalArgumentException
        """)
    void rejectsEmptyInput(String input, Class<? extends Throwable> throwsType) {
        assertEquals(throwsType, thrownBy(() -> parser.parseDate(input)));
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
