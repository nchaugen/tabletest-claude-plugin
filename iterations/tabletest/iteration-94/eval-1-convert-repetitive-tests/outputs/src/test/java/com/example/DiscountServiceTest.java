package com.example;

import org.junit.jupiter.api.DisplayName;
import org.tabletest.junit.TableTest;

import static org.junit.jupiter.api.Assertions.assertEquals;

class DiscountServiceTest {

    private final DiscountService discountService = new DiscountService();

    @DisplayName("Sets the discount from the customer tier")
    @TableTest("""
        Scenario    | Customer Tier | Amount | Discount?
        Top tier    | GOLD          | 100    | 20
        Middle tier | SILVER        | 100    | 10
        Lowest tier | BRONZE        | 100    | 0
        """)
    void setsDiscountFromCustomerTier(String customerTier, int amount, int discount) {
        assertEquals(discount, discountService.calculate(customerTier, amount));
    }
}
