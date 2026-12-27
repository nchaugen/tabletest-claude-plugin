package com.example;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.time.Clock;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.tabletest.junit.Description;
import org.tabletest.junit.TableTest;
import org.tabletest.junit.TypeConverter;

public class ReisDiscountTest {

    private static final LocalDateTime NOW = LocalDateTime.of(2026, 12, 27, 12, 0);

    @DisplayName("Counts the single tickets bought in the last 30 days")
    @Description("""
        Purchases are listed by how many hours before the new purchase they were made;
        30 days is 720 hours. Assumptions: a purchase exactly 720 hours ago still counts;
        the history is the traveler's own, so traveler category and zone of past purchases
        make no difference; only SINGLE tickets count. Keys left out default to a single
        ticket, for an adult, in zone 1.
        """)
    @TableTest("""
        Scenario                         | Purchases                                                                                                                      | Single Tickets?
        No purchases                     | []                                                                                                                             | 0
        One recent single ticket         | [[hoursAgo: 1]]                                                                                                                | 1
        Tickets of mixed kinds           | [[hoursAgo: 1, zone: ZONE_1], [hoursAgo: 100, zone: ZONE_2, traveler: SENIOR], [hoursAgo: 500, zone: ZONE_3, traveler: CHILD]] | 3
        Last hour inside the window      | [[hoursAgo: 720]]                                                                                                              | 1
        First hour outside the window    | [[hoursAgo: 721]]                                                                                                              | 0
        Old purchase beside a recent one | [[hoursAgo: 2000], [hoursAgo: 5]]                                                                                              | 1
        Period tickets only              | [[ticket: WEEKLY, hoursAgo: 1], [ticket: MONTHLY, hoursAgo: 1]]                                                                | 0
        Period ticket beside a single    | [[ticket: WEEKLY, hoursAgo: 1], [hoursAgo: 1]]                                                                                 | 1
        """)
    void countsSingleTicketsInTheWindow(List<PastPurchase> purchases, int singleTickets) {
        assertEquals(singleTickets, ReisDiscount.countSingleTicketsInLast30Days(purchases, NOW));
    }

    @DisplayName("Sets the discount from traveler category and recent single tickets")
    @Description("""
        Single Tickets Last 30 Days counts earlier purchases only; the ticket being bought is
        the next one (4 earlier tickets makes it ticket number five). A set of two values
        gives the first and last of a step. Assumption: the ladder rises 5% every five
        tickets and stays at 40% from ticket number 40 on.
        """)
    @TableTest("""
        Scenario                    | Traveler Category | Single Tickets Last 30 Days | Discount (%)?
        Tickets one to four         | {ADULT, SENIOR}   | {0, 3}                      | 0
        Tickets five to nine        | {ADULT, SENIOR}   | {4, 8}                      | 5
        Tickets ten to fourteen     | {ADULT, SENIOR}   | {9, 13}                     | 10
        Tickets fifteen to nineteen | {ADULT, SENIOR}   | {14, 18}                    | 15
        Tickets 20 to 24            | {ADULT, SENIOR}   | {19, 23}                    | 20
        Tickets 25 to 29            | {ADULT, SENIOR}   | {24, 28}                    | 25
        Tickets 30 to 34            | {ADULT, SENIOR}   | {29, 33}                    | 30
        Tickets 35 to 39            | {ADULT, SENIOR}   | {34, 38}                    | 35
        Ticket 40 and beyond        | {ADULT, SENIOR}   | {39, 100}                   | 40
        Child, whatever the history | CHILD             | {0, 4, 39, 100}             | 20
        """)
    void setsTheDiscountFromCategoryAndTravelHistory(
            TravelerCategory travelerCategory, int singleTicketsLast30Days, int discountPercent) {
        assertEquals(new DiscountPercentage(discountPercent),
                ReisDiscount.discountFor(travelerCategory, singleTicketsLast30Days));
    }

    @Test
    @DisplayName("Applies the discount for the traveler's own history at the current time")
    void looksUpHistoryAndClockForTheNewTicket() {
        Clock clock = Clock.fixed(NOW.toInstant(ZoneOffset.UTC), ZoneOffset.UTC);
        List<PastPurchase> history = List.of(
                purchase(1), purchase(2), purchase(3), purchase(4), purchase(800));
        ReisDiscountService service = new ReisDiscountService(() -> history, clock);

        // four singles in the window make the new ticket number five; the old one is ignored
        assertEquals(new DiscountPercentage(5), service.discountForNewSingleTicket(TravelerCategory.ADULT));
    }

    private static PastPurchase purchase(int hoursAgo) {
        return new PastPurchase(NOW.minusHours(hoursAgo), TravelerCategory.ADULT, TicketType.SINGLE, ZoneValidity.ZONE_1);
    }

    @TypeConverter
    public static PastPurchase parsePastPurchase(Map<String, String> fields) {
        return new PastPurchase(
                NOW.minusHours(Long.parseLong(fields.get("hoursAgo"))),
                TravelerCategory.valueOf(fields.getOrDefault("traveler", "ADULT")),
                TicketType.valueOf(fields.getOrDefault("ticket", "SINGLE")),
                ZoneValidity.valueOf(fields.getOrDefault("zone", "ZONE_1")));
    }
}
