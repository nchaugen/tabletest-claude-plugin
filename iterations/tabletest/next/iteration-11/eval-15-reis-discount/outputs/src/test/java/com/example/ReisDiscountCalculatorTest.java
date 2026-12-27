package com.example;

import org.junit.jupiter.api.DisplayName;
import org.tabletest.junit.Description;
import org.tabletest.junit.TableTest;
import org.tabletest.junit.TypeConverterSources;

import java.time.Clock;
import java.time.ZoneOffset;
import java.util.List;

import static com.example.PurchaseConverters.NOW;
import static org.junit.jupiter.api.Assertions.assertEquals;

@TypeConverterSources(PurchaseConverters.class)
public class ReisDiscountCalculatorTest {

    @DisplayName("Applies the discount that fits traveler category and ticket type")
    @Description("""
        Each past purchase is written as [hoursAgo: n], a single bought for the same traveler inside the
        last 30 days. The ladder steps and the window edge are specified in their own tables; these rows
        show only which rule applies: a flat child discount, the history-based adult and senior ladder
        (including the new ticket as the fifth), and no Reis discount on period tickets.
        Assumption: Reis applies only to single tickets; a child gets 20% on singles only.
        """)
    @TableTest("""
        Scenario                           | Traveler Category      | Ticket Type       | Past Purchases                                                    | Discount (%)?
        Child with no history              | CHILD                  | SINGLE            | []                                                                | 20
        Child with a history worth a step  | CHILD                  | SINGLE            | [[hoursAgo: 1], [hoursAgo: 24], [hoursAgo: 100], [hoursAgo: 500]] | 20
        First ticket of an adult or senior | {ADULT, SENIOR}        | SINGLE            | []                                                                | 0
        Fifth ticket of an adult or senior | {ADULT, SENIOR}        | SINGLE            | [[hoursAgo: 1], [hoursAgo: 24], [hoursAgo: 100], [hoursAgo: 500]] | 5
        Period ticket                      | {CHILD, ADULT, SENIOR} | {WEEKLY, MONTHLY} | [[hoursAgo: 1], [hoursAgo: 24], [hoursAgo: 100], [hoursAgo: 500]] | 0
        """)
    void appliesTheDiscountForCategoryAndTicketType(TravelerCategory travelerCategory, TicketType ticketType,
                                                    List<PastPurchase> pastPurchases, int discount) {
        var calculator = new ReisDiscountCalculator(() -> pastPurchases, Clock.fixed(NOW.toInstant(ZoneOffset.UTC), ZoneOffset.UTC));
        assertEquals(discount, calculator.discountFor(travelerCategory, ticketType).value());
    }
}
