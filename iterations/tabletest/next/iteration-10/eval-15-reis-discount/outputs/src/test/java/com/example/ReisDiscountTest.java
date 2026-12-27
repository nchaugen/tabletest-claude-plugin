package com.example;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.time.Clock;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.DisplayName;
import org.tabletest.junit.Description;
import org.tabletest.junit.TableTest;
import org.tabletest.junit.TypeConverter;

/**
 * Reis: the discount on single tickets for adults and seniors grows with the number of single
 * tickets bought in the last 30 days, and children always get a flat discount.
 *
 * <p>Three rules, three tables: which past purchases count, how the count maps to a discount,
 * and who is entitled to which discount.
 */
public class ReisDiscountTest {

    static final LocalDateTime NOW = LocalDateTime.of(2026, 12, 27, 12, 0);

    @DisplayName("Counts single tickets bought within the last 30 days towards the discount")
    @Description("""
        Assumptions (spec is silent): a purchase exactly 30 days (720 hours) old still counts.
        Only single tickets bought as an adult or senior count; period tickets and tickets bought
        as a child do not, since the child discount is flat and never "accumulated".
        The history is the traveler's own purchases, so nothing is filtered by who the ticket was for.
        Purchase cells default to a single ticket, adult, zone 1; Hours Ago is measured from the
        time of the new purchase.
        """)
    @TableTest("""
        Scenario                      | Purchase History                                                                                          | Window (Days) | Tickets In Last 30 Days?
        No earlier purchases          | []                                                                                                        | 30            | 0
        Newest possible purchase      | [[hoursAgo: 0]]                                                                                           | 30            | 1
        Last hour inside the window   | [[hoursAgo: 719]]                                                                                         | 30            | 1
        Exactly at the window edge    | [[hoursAgo: 720]]                                                                                         | 30            | 1
        First hour outside the window | [[hoursAgo: 721]]                                                                                         | 30            | 0
        Old purchases among recent    | [[hoursAgo: 10], [hoursAgo: 900], [hoursAgo: 5000]]                                                       | 30            | 1
        Several in different zones    | [[hoursAgo: 1, zone: ZONE_1], [hoursAgo: 2, zone: ZONE_2], [hoursAgo: 3, zone: ZONE_3, category: SENIOR]] | 30            | 3
        Only period tickets           | [[hoursAgo: 1, type: WEEKLY], [hoursAgo: 2, type: MONTHLY]]                                               | 30            | 0
        Single ticket bought as child | [[hoursAgo: 1, category: CHILD]]                                                                          | 30            | 0
        Single next to period ticket  | [[hoursAgo: 1, type: WEEKLY], [hoursAgo: 2]]                                                              | 30            | 1
        """)
    void countsSingleTicketsInTheLast30Days(
            List<PastPurchase> purchaseHistory, int windowDays, int ticketsInLast30Days) {
        assertEquals(ticketsInLast30Days, RecentTicketCounter.countQualifying(purchaseHistory, NOW));
    }

    @DisplayName("Raises the discount by 5 percentage points for every fifth ticket up to 40%")
    @Description("""
        Tickets In Last 30 Days counts the earlier tickets only; the ticket being bought is the next one,
        so the first discount applies to ticket number five (four earlier tickets).
        Each row's value set runs from the first to the last count on that rung of the ladder.
        """)
    @TableTest("""
        Scenario                   | Tickets In Last 30 Days | Discount (%)?
        Before the first discount  | {0, 3}                  | 0
        Fifth ticket               | {4, 8}                  | 5
        Tenth ticket               | {9, 13}                 | 10
        Fifteenth ticket           | {14, 18}                | 15
        Twentieth ticket           | {19, 23}                | 20
        Twenty-fifth ticket        | {24, 28}                | 25
        Thirtieth ticket           | {29, 33}                | 30
        Thirty-fifth ticket        | {34, 38}                | 35
        Fortieth ticket and beyond | {39, 44}                | 40
        """)
    void raisesTheDiscountForEveryFifthTicket(int ticketsInLast30Days, int discount) {
        assertEquals(new DiscountPercentage(discount), ReisDiscountLadder.discountAfter(ticketsInLast30Days));
    }

    @DisplayName("Grants Reis discount by traveler category on single tickets only")
    @Description("""
        Purchase History holds four single tickets bought within the last 30 days unless stated,
        so the fifth ticket is the one being bought. The ladder itself is covered by the table above;
        these rows show who is entitled to it. Ticket type of the new purchase is the action,
        history is the situation. Whether a ticket is bought "for yourself" is not visible to this
        calculation and is assumed.
        """)
    @TableTest("""
        Scenario                     | Traveler Category | Ticket Type       | Purchase History                                             | Discount (%)?
        Adult with ticket history    | {ADULT, SENIOR}   | SINGLE            | [[hoursAgo: 1], [hoursAgo: 2], [hoursAgo: 3], [hoursAgo: 4]] | 5
        Child with no history        | CHILD             | SINGLE            | []                                                           | 20
        Child with ticket history    | CHILD             | SINGLE            | [[hoursAgo: 1], [hoursAgo: 2], [hoursAgo: 3], [hoursAgo: 4]] | 20
        Adult buying a period ticket | {ADULT, SENIOR}   | {WEEKLY, MONTHLY} | [[hoursAgo: 1], [hoursAgo: 2], [hoursAgo: 3], [hoursAgo: 4]] | 0
        """)
    void grantsTheDiscountByTravelerCategory(
            TravelerCategory travelerCategory,
            TicketType ticketType,
            List<PastPurchase> purchaseHistory,
            int discount) {
        var calculator = new ReisDiscountCalculator(
                () -> purchaseHistory, Clock.fixed(NOW.toInstant(ZoneOffset.UTC), ZoneOffset.UTC));
        assertEquals(new DiscountPercentage(discount), calculator.calculateDiscount(travelerCategory, ticketType));
    }

    @TypeConverter
    public static PastPurchase parsePastPurchase(Map<String, String> fields) {
        return new PastPurchase(
                NOW.minusHours(Long.parseLong(fields.get("hoursAgo"))),
                TravelerCategory.valueOf(fields.getOrDefault("category", "ADULT")),
                TicketType.valueOf(fields.getOrDefault("type", "SINGLE")),
                ZoneValidity.valueOf(fields.getOrDefault("zone", "ZONE_1")));
    }
}
