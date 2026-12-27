package com.example;

import org.junit.jupiter.api.DisplayName;
import org.tabletest.junit.Description;
import org.tabletest.junit.TableTest;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class ReisLadderTest {

    @DisplayName("Raises the discount five points for every fifth single ticket in the window")
    @Description("""
        Ticket Number counts the ticket being bought, so ticket 5 is bought with four earlier singles
        in the last 30 days. Discount is in percent of the standard single ticket price.
        """)
    @TableTest("""
        Scenario           | Ticket Number | Max Discount (%) | Discount (%)?
        Before the first   | {1, 4}        | 40               | 0
        First step         | {5, 9}        | 40               | 5
        Second step        | {10, 14}      | 40               | 10
        Third step         | {15, 19}      | 40               | 15
        Fourth step        | {20, 24}      | 40               | 20
        Fifth step         | {25, 29}      | 40               | 25
        Sixth step         | {30, 34}      | 40               | 30
        Seventh step       | {35, 39}      | 40               | 35
        Beyond the maximum | {40, 41, 200} | 40               | 40
        """)
    void raisesDiscountInStepsOfFivePercent(int ticketNumber, int maxDiscount, int discount) {
        // Max Discount is policy fixed inside the ladder; the rows at 39/40 pin it.
        assertEquals(discount, ReisLadder.discountForTicketNumber(ticketNumber).value());
    }
}
