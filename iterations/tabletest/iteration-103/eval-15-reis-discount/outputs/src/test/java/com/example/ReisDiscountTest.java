package com.example;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.DisplayName;
import org.tabletest.junit.Description;
import org.tabletest.junit.TableTest;
import org.tabletest.junit.TypeConverter;

public class ReisDiscountTest {

    private static final LocalDateTime NOW = LocalDateTime.of(2026, 12, 27, 12, 0);

    @DisplayName("Counts the single tickets bought within the last 30 days")
    @Description("""
        Past purchases are written as [type, hoursAgo, zone, traveler] relative to the moment of
        the new purchase; zone defaults to ZONE_1 and traveler to ADULT where not stated.
        Assumptions: the history belongs to one traveler, so purchases made under any traveler
        category count. The window is 30 x 24 hours: a purchase exactly 720 hours ago is outside it.
        Open: should tickets bought as a child count towards the adult ladder?
        """)
    @TableTest("""
        Scenario                       | Past Purchases                                                                                                                                                       | Tickets In Window?
        No history                     | []                                                                                                                                                                   | 0
        Last hour of the window        | [[type: SINGLE, hoursAgo: 719]]                                                                                                                                      | 1
        Exactly 30 days ago            | [[type: SINGLE, hoursAgo: 720]]                                                                                                                                      | 0
        Old single beside a recent one | [[type: SINGLE, hoursAgo: 800], [type: SINGLE, hoursAgo: 5]]                                                                                                         | 1
        Several singles in mixed zones | [[type: SINGLE, hoursAgo: 1, zone: ZONE_1], [type: SINGLE, hoursAgo: 2, zone: ZONE_2, traveler: SENIOR], [type: SINGLE, hoursAgo: 3, zone: ZONE_3, traveler: CHILD]] | 3
        Period tickets beside a single | [[type: WEEKLY, hoursAgo: 1], [type: SINGLE, hoursAgo: 2], [type: MONTHLY, hoursAgo: 3]]                                                                             | 1
        """)
    void countsSingleTicketsWithinTheWindow(List<PastPurchase> pastPurchases, int ticketsInWindow) {
        assertEquals(ticketsInWindow, ReisRules.singleTicketsInLast30Days(pastPurchases, NOW));
    }

    @DisplayName("Raises the adult and senior discount by 5% for every fifth ticket in the window")
    @Description("""
        Ticket Number is the ticket being bought, counted together with the singles already bought
        in the last 30 days. Traveler category does not change the ladder for adults and seniors.
        """)
    @TableTest("""
        Scenario             | Traveler Category | Ticket Number | Discount?
        Below the first rung | {ADULT, SENIOR}   | {1, 4}        | 0%
        First rung           | {ADULT, SENIOR}   | {5, 9}        | 5%
        Second rung          | {ADULT, SENIOR}   | {10, 14}      | 10%
        Third rung           | {ADULT, SENIOR}   | {15, 19}      | 15%
        Fourth rung          | {ADULT, SENIOR}   | {20, 24}      | 20%
        Fifth rung           | {ADULT, SENIOR}   | {25, 29}      | 25%
        Sixth rung           | {ADULT, SENIOR}   | {30, 34}      | 30%
        Seventh rung         | {ADULT, SENIOR}   | {35, 39}      | 35%
        Beyond the top rung  | {ADULT, SENIOR}   | {40, 100}     | 40%
        """)
    void climbsTheLadderWithTicketsInTheWindow(
            TravelerCategory category, int ticketNumber, DiscountPercentage discount) {
        assertEquals(discount, ReisRules.discountFor(category, ticketNumber));
    }

    @DisplayName("Gives a child a flat discount whatever the travel pattern")
    @TableTest("""
        Scenario              | Traveler Category | Ticket Number   | Discount?
        Any number of tickets | CHILD             | {1, 5, 40, 100} | 20%
        """)
    void givesChildrenAFlatDiscount(
            TravelerCategory category, int ticketNumber, DiscountPercentage discount) {
        assertEquals(discount, ReisRules.discountFor(category, ticketNumber));
    }

    @DisplayName("Counts the ticket being bought as the next one on the ladder")
    @Description("""
        Wiring check between counting and the ladder: neither table above shows that the new ticket
        is added to the singles already bought. Past purchases are as in the counting table.
        """)
    @TableTest("""
        Scenario                    | Traveler Category | Past Purchases                                                                                                       | Discount?
        Fifth single in the window  | ADULT             | [[type: SINGLE, hoursAgo: 1], [type: SINGLE, hoursAgo: 2], [type: SINGLE, hoursAgo: 3], [type: SINGLE, hoursAgo: 4]] | 5%
        Fourth single in the window | SENIOR            | [[type: SINGLE, hoursAgo: 1], [type: SINGLE, hoursAgo: 2], [type: SINGLE, hoursAgo: 3]]                              | 0%
        Child with a busy month     | CHILD             | [[type: SINGLE, hoursAgo: 1], [type: SINGLE, hoursAgo: 2], [type: SINGLE, hoursAgo: 3], [type: SINGLE, hoursAgo: 4]] | 20%
        """)
    void discountsTheNewSingleTicketFromPurchaseHistory(
            TravelerCategory category, List<PastPurchase> pastPurchases, DiscountPercentage discount) {
        var calculator = new ReisDiscountCalculator(() -> pastPurchases);
        assertEquals(discount, calculator.discountForSingleTicket(category, NOW));
    }

    @TypeConverter
    public static PastPurchase parsePastPurchase(Map<String, String> fields) {
        return new PastPurchase(
                NOW.minusHours(Long.parseLong(fields.get("hoursAgo"))),
                TravelerCategory.valueOf(fields.getOrDefault("traveler", "ADULT")),
                TicketType.valueOf(fields.get("type")),
                ZoneValidity.valueOf(fields.getOrDefault("zone", "ZONE_1")));
    }

    @TypeConverter
    public static DiscountPercentage parseDiscountPercentage(String value) {
        return new DiscountPercentage(Integer.parseInt(value.replace("%", "")));
    }
}
