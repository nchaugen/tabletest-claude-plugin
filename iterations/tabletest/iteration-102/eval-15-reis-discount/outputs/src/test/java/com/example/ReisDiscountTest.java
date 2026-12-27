package com.example;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.tabletest.junit.Description;
import org.tabletest.junit.TableTest;
import org.tabletest.junit.TypeConverter;

public class ReisDiscountTest {

    private static final LocalDateTime PURCHASE_TIME = LocalDateTime.of(2026, 12, 27, 12, 0);

    @DisplayName("Steps the discount up every fifth ticket in the window, to a maximum")
    @Description("""
        Ticket Number counts the new ticket itself: with four earlier tickets in the window,
        the new one is number 5. Assumed: the ladder rises 5 percentage points per five tickets
        and stays at the maximum beyond ticket 40. Ticket numbers in a set are the edges of
        their step.
        """)
    @TableTest("""
        Scenario                  | Ticket Number | Discount?
        Before the first discount | {1, 4}        | 0%
        First step                | {5, 9}        | 5%
        Second step               | {10, 14}      | 10%
        Third step                | {15, 19}      | 15%
        Fourth step               | {20, 24}      | 20%
        Fifth step                | {25, 29}      | 25%
        Sixth step                | {30, 34}      | 30%
        Seventh step              | {35, 39}      | 35%
        Top of the ladder         | {40, 41}      | 40%
        """)
    void stepsUpTheDiscountEveryFifthTicket(int ticketNumber, DiscountPercentage discount) {
        assertEquals(discount, ReisDiscount.ladderDiscount(ticketNumber));
    }

    @DisplayName("Numbers the new ticket by the traveler's own single tickets in the last 30 days")
    @Description("""
        Hours Ago is measured from the purchase time. Window (Hours) is 30 days. Zone is not
        read by this rule, so it varies across the purchases of a row.
        Assumptions: a purchase exactly 720 hours ago has left the window; tickets bought for
        children do not count towards an adult's or senior's own number; only SINGLE tickets
        count. Traveler defaults to ADULT, ticket type to SINGLE and zone to ZONE_1.
        """)
    @TableTest("""
        Scenario                      | Window (Hours) | Earlier Purchases                                                                                            | Ticket Number?
        No earlier purchases          | 720            | []                                                                                                           | 1
        Several in the window         | 720            | [[hoursAgo: 1, zone: ZONE_1], [hoursAgo: 48, traveler: SENIOR, zone: ZONE_2], [hoursAgo: 300, zone: ZONE_3]] | 4
        Last hour inside the window   | 720            | [[hoursAgo: 719]]                                                                                            | 2
        First hour outside the window | 720            | [[hoursAgo: 720]]                                                                                            | 1
        Period tickets                | 720            | [[hoursAgo: 1, ticket: WEEKLY], [hoursAgo: 2, ticket: MONTHLY]]                                              | 1
        Ticket bought for a child     | 720            | [[hoursAgo: 1, traveler: CHILD]]                                                                             | 1
        """)
    void numbersTheNewTicketWithinTheWindow(int windowHours, List<PastPurchase> earlierPurchases, int ticketNumber) {
        assertEquals(ticketNumber, ReisDiscount.ticketNumber(earlierPurchases, PURCHASE_TIME));
    }

    @DisplayName("Gives children a flat discount and adults and seniors the ladder")
    @TableTest("""
        Scenario                   | Traveler Category | Ticket Number | Discount?
        Child at any ticket number | CHILD             | {1, 5, 40}    | 20%
        Just before the first step | {ADULT, SENIOR}   | 4             | 0%
        On the first step          | {ADULT, SENIOR}   | 5             | 5%
        """)
    void appliesChildFlatDiscountOrTheLadder(
            TravelerCategory travelerCategory, int ticketNumber, DiscountPercentage discount) {
        assertEquals(discount, ReisDiscount.discountFor(travelerCategory, ticketNumber));
    }

    @Test
    @DisplayName("Reads the purchase history from the repository when pricing a ticket")
    void readsPurchaseHistoryFromTheRepository() {
        PurchaseHistoryRepository repository = () -> List.of(
                purchase(1), purchase(24), purchase(100), purchase(500));
        ReisDiscount reis = new ReisDiscount(repository);

        assertEquals(new DiscountPercentage(5), reis.discountFor(TravelerCategory.ADULT, PURCHASE_TIME));
    }

    @TypeConverter
    public static DiscountPercentage parseDiscountPercentage(String input) {
        return new DiscountPercentage(Integer.parseInt(input.replace("%", "")));
    }

    @TypeConverter
    public static PastPurchase parsePastPurchase(Map<String, String> fields) {
        return new PastPurchase(
                PURCHASE_TIME.minusHours(Long.parseLong(fields.get("hoursAgo"))),
                TravelerCategory.valueOf(fields.getOrDefault("traveler", "ADULT")),
                TicketType.valueOf(fields.getOrDefault("ticket", "SINGLE")),
                ZoneValidity.valueOf(fields.getOrDefault("zone", "ZONE_1")));
    }

    private static PastPurchase purchase(long hoursAgo) {
        return new PastPurchase(PURCHASE_TIME.minusHours(hoursAgo),
                TravelerCategory.ADULT, TicketType.SINGLE, ZoneValidity.ZONE_1);
    }
}
