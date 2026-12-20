package com.example;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.tabletest.junit.TableTest;

class DiscountServiceTest {

    private final DiscountService discountService = new DiscountService();

    @DisplayName("Calculates the discount from the customer tier")
    @TableTest("""
        Scenario    | Tier   | Amount | Discount?
        Top tier    | GOLD   | 100    | 20
        Middle tier | SILVER | 100    | 10
        Lowest tier | BRONZE | 100    | 0
        """)
    void calculatesDiscountFromTier(String tier, int amount, int discount) {
        assertEquals(discount, discountService.calculate(tier, amount));
    }
}
