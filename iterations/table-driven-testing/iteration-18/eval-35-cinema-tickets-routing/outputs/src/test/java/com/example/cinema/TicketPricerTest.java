package com.example.cinema;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.tabletest.junit.Description;
import org.tabletest.junit.TableTest;

class TicketPricerTest {

    private final TicketPricer pricer = new TicketPricer();

    @DisplayName("Prices a regular screening ticket by the visitor's age band")
    @Description("""
        Assumes ages are whole years and non-negative; the behaviour for a negative age
        is not specified and is deliberately not covered. Children are under 12 and
        seniors are 65 and over, so 12 is the first adult age and 64 the last.
        """)
    @TableTest("""
        Scenario        | Age       | Matinee | Price (EUR)?
        Child age band  | {0, 11}   | false   | 8
        Adult age band  | {12, 64}  | false   | 14
        Senior age band | {65, 100} | false   | 10
        """)
    void pricesRegularTicketByAgeBand(int age, boolean matinee, int price) {
        assertEquals(price, pricer.priceInEuros(age, matinee));
    }

    @DisplayName("Takes 2 euros off a matinee ticket for every age band")
    @Description("""
        The age-band edges are pinned by the regular-screening table; the discount is
        assumed not to move them, so one age per band is enough here.
        """)
    @TableTest("""
        Scenario            | Age | Matinee | Price (EUR)?
        Child at a matinee  | 8   | true    | 6
        Adult at a matinee  | 30  | true    | 12
        Senior at a matinee | 70  | true    | 8
        """)
    void discountsMatineeTicketForEveryAgeBand(int age, boolean matinee, int price) {
        assertEquals(price, pricer.priceInEuros(age, matinee));
    }
}
