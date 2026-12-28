package com.example.cinema;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.tabletest.junit.Description;
import org.tabletest.junit.TableTest;

class TicketPricerTest {

    private final TicketPricer pricer = new TicketPricer();

    @DisplayName("Prices a regular screening ticket from the visitor's age")
    @Description("""
        Assumptions: ages are whole years and non-negative (negative ages are unspecified).
        Each age group row lists its first and last age, so both edges of every
        group boundary (11/12 and 64/65) are exercised.
        """)
    @TableTest("""
        Scenario             | Age       | Matinee | Price (EUR)?
        Under twelve         | {0, 11}   | false   | 8
        Twelve to sixty-four | {12, 64}  | false   | 14
        Sixty-five and over  | {65, 100} | false   | 10
        """)
    void pricesARegularTicketFromAge(int age, boolean matinee, int price) {
        assertEquals(price, pricer.priceInEuros(age, matinee));
    }

    @DisplayName("Takes the matinee discount off the ticket price for every age group")
    @Description("""
        Matinee takes 2 euros off the regular price of each age group.
        The public API exposes only the final price, so the discount is verified
        through it rather than in a table of its own.
        """)
    @TableTest("""
        Scenario            | Age       | Matinee | Matinee Discount (EUR) | Price (EUR)?
        Child at a matinee  | {0, 11}   | true    | 2                      | 6
        Adult at a matinee  | {12, 64}  | true    | 2                      | 12
        Senior at a matinee | {65, 100} | true    | 2                      | 8
        """)
    void discountsMatineeTicketsForEveryAgeGroup(int age, boolean matinee, int matineeDiscount, int price) {
        assertEquals(price, pricer.priceInEuros(age, matinee));
    }
}
