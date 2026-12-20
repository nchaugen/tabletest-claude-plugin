package com.example.cinema;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.tabletest.junit.Description;
import org.tabletest.junit.TableTest;

public class TicketPricerTest {

    private final TicketPricer pricer = new TicketPricer();

    @DisplayName("Prices a regular-screening ticket by the visitor's age band")
    @Description("""
        Age ranges list their first and last ages, so the straddled boundaries are 11/12 and 64/65.
        Assumption: ages are non-negative; behaviour for a negative age is unspecified and untested.
        """)
    @TableTest("""
        Scenario             | Age       | Matinee | Price (EUR)?
        Under twelve         | {0, 11}   | false   | 8
        Twelve to sixty-four | {12, 64}  | false   | 14
        Sixty-five and over  | {65, 100} | false   | 10
        """)
    void pricesRegularTicketByAgeBand(int age, boolean matinee, int priceInEuros) {
        assertEquals(priceInEuros, pricer.priceInEuros(age, matinee));
    }

    @DisplayName("Takes 2 euros off a matinee ticket in every age band")
    @Description("""
        Complements the age-band table: the same bands, each priced for a matinee screening.
        """)
    @TableTest("""
        Scenario             | Age       | Matinee | Price (EUR)?
        Under twelve         | {0, 11}   | true    | 6
        Twelve to sixty-four | {12, 64}  | true    | 12
        Sixty-five and over  | {65, 100} | true    | 8
        """)
    void discountsMatineeTicketInEveryAgeBand(int age, boolean matinee, int priceInEuros) {
        assertEquals(priceInEuros, pricer.priceInEuros(age, matinee));
    }
}
