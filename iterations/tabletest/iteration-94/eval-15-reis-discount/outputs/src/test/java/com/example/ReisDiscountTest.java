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

public class ReisDiscountTest {

    static final LocalDateTime NOW = LocalDateTime.of(2026, 12, 21, 12, 0);

    @DisplayName("Raises the discount by 5% for every fifth single ticket, up to 40%")
    @Description("""
        Ticket Number counts the tickets bought in the last 30 days including the one
        being bought, so ticket 5 is the first to be discounted. Each row lists the first
        and last ticket number of one step on the ladder; the last step has no upper end.
        """)
    @TableTest("""
        Scenario              | Ticket Number | Discount (%)?
        Before the first step | {1, 4}        | 0
        First step            | {5, 9}        | 5
        Second step           | {10, 14}      | 10
        Third step            | {15, 19}      | 15
        Fourth step           | {20, 24}      | 20
        Fifth step            | {25, 29}      | 25
        Sixth step            | {30, 34}      | 30
        Seventh step          | {35, 39}      | 35
        Beyond the last step  | {40, 41}      | 40
        """)
    void raisesDiscountEveryFifthTicket(int ticketNumber, int discount) {
        assertEquals(discount, new ReisDiscountLadder().discountForTicketNumber(ticketNumber).value());
    }

    @DisplayName("Counts single tickets bought by adults and seniors in the last 30 days")
    @Description("""
        Now is 2026-12-21 12:00; each purchase is given as hours before now, with ticket type
        SINGLE, traveler category ADULT and ZONE_1 unless the entry says otherwise.
        Assumptions (open for confirmation): a purchase exactly 30 days (720 hours) ago still
        counts; purchases made as a CHILD are for someone else and do not count towards the
        adult/senior ladder.
        """)
    @TableTest("""
        Scenario                     | History                                                                                 | Window (days) | Counted Tickets?
        No earlier purchases         | []                                                                                      | 30            | 0
        Exactly at the window edge   | [[hoursAgo: 720]]                                                                       | 30            | 1
        Just before the window       | [[hoursAgo: 721]]                                                                       | 30            | 0
        Purchases in different zones | [[hoursAgo: 1, zone: ZONE_1], [hoursAgo: 2, zone: ZONE_2], [hoursAgo: 3, zone: ZONE_3]] | 30            | 3
        Period tickets only          | [[hoursAgo: 1, ticket: WEEKLY], [hoursAgo: 2, ticket: MONTHLY]]                         | 30            | 0
        Purchase made as a child     | [[hoursAgo: 1, category: CHILD]]                                                        | 30            | 0
        Adult and senior purchases   | [[hoursAgo: 1, category: ADULT], [hoursAgo: 2, category: SENIOR]]                       | 30            | 2
        """)
    void countsQualifyingTicketsInWindow(List<PastPurchase> history, int windowDays, int countedTickets) {
        assertEquals(countedTickets, new ReisTicketCounter().countTicketsInWindow(history, NOW));
    }

    @DisplayName("Applies a flat child discount and the personal ladder to adults and seniors")
    @Description("""
        The history is that of the traveler buying the ticket; each purchase is SINGLE, ADULT
        and ZONE_1, given as hours before now. Children's discount does not read the history, so
        that row varies it. The steps of the ladder itself are in their own table.
        """)
    @TableTest("""
        Scenario                      | Traveler Category | Earlier Tickets                                                    | Discount (%)?
        Child with or without history | CHILD             | {[], [[hoursAgo: 1], [hoursAgo: 2], [hoursAgo: 3], [hoursAgo: 4]]} | 20
        Adult or senior, first ticket | {ADULT, SENIOR}   | []                                                                 | 0
        Adult or senior, fifth ticket | {ADULT, SENIOR}   | [[hoursAgo: 1], [hoursAgo: 2], [hoursAgo: 3], [hoursAgo: 4]]       | 5
        """)
    void appliesDiscountForTravelerCategory(TravelerCategory category, List<PastPurchase> earlierTickets, int discount) {
        var calculator = new ReisDiscountCalculator(() -> earlierTickets, Clock.fixed(NOW.toInstant(ZoneOffset.UTC), ZoneOffset.UTC));
        assertEquals(discount, calculator.discountForNewSingleTicket(category).value());
    }

    @TypeConverter
    public static PastPurchase parsePastPurchase(Map<String, String> fields) {
        return new PastPurchase(
                NOW.minusHours(Long.parseLong(fields.get("hoursAgo"))),
                TravelerCategory.valueOf(fields.getOrDefault("category", "ADULT")),
                TicketType.valueOf(fields.getOrDefault("ticket", "SINGLE")),
                ZoneValidity.valueOf(fields.getOrDefault("zone", "ZONE_1")));
    }
}
