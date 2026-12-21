package com.example.cinema;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.tabletest.junit.Description;
import org.tabletest.junit.TableTest;

class TicketPricerTest {

    private final TicketPricer pricer = new TicketPricer();

    @DisplayName("Prices a ticket by the visitor's age group")
    @Description("""
        Regular (non-matinee) screenings only; the matinee discount has its own table.
        Assumptions: children are 0-11, adults 12-64, seniors 65 and over; 120 is used
        as the oldest plausible visitor. Open: behaviour for negative ages is unspecified.
        """)
    @TableTest("""
        Scenario          | Age       | Matinee | Price (EUR)?
        Under 12          | {0, 11}   | false   | 8
        Between 12 and 64 | {12, 64}  | false   | 14
        65 and over       | {65, 120} | false   | 10
        """)
    void pricesTicketByAgeGroup(int age, boolean matinee, int priceInEuros) {
        assertEquals(priceInEuros, pricer.priceInEuros(age, matinee));
    }

    @DisplayName("Takes 2 euros off every age group at a matinee")
    @Description("""
        Each age group is shown once; its regular price is in the age-group table.
        """)
    @TableTest("""
        Scenario            | Age | Matinee | Price (EUR)?
        Child at a matinee  | 11  | true    | 6
        Adult at a matinee  | 12  | true    | 12
        Senior at a matinee | 65  | true    | 8
        """)
    void discountsMatineeTickets(int age, boolean matinee, int priceInEuros) {
        assertEquals(priceInEuros, pricer.priceInEuros(age, matinee));
    }
}
