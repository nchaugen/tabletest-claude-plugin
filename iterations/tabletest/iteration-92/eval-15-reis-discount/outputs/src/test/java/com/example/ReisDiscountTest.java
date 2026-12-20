package com.example;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.time.Clock;
import java.time.Instant;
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

    private static final LocalDateTime NOW = LocalDateTime.of(2026, 12, 20, 12, 0);

    @DisplayName("Sets the discount from traveler category and recent single tickets")
    @Description("""
        Assumptions (open for confirmation): the ticket being bought counts as the next one in the
        30-day period, so ticket number five is the one that finds four earlier tickets and gets the
        first 5%. Children get the flat rate however many tickets they have bought, and seniors
        follow the adult ladder. The ladder tops out at 40%.
        """)
    @TableTest("""
        Scenario                   | Traveler Category | Single Tickets Last 30 Days | Discount (%)?
        Child with no history      | CHILD             | {0, 4, 39}                  | 20
        Before the first discount  | {ADULT, SENIOR}   | {0, 3}                      | 0
        Fifth ticket               | {ADULT, SENIOR}   | {4, 8}                      | 5
        Tenth ticket               | {ADULT, SENIOR}   | {9, 13}                     | 10
        Fifteenth ticket           | {ADULT, SENIOR}   | {14, 18}                    | 15
        Twentieth ticket           | {ADULT, SENIOR}   | {19, 23}                    | 20
        Twenty-fifth ticket        | {ADULT, SENIOR}   | {24, 28}                    | 25
        Thirtieth ticket           | {ADULT, SENIOR}   | {29, 33}                    | 30
        Thirty-fifth ticket        | {ADULT, SENIOR}   | {34, 38}                    | 35
        Fortieth ticket and beyond | {ADULT, SENIOR}   | {39, 100}                   | 40
        """)
    void setsDiscountFromCategoryAndRecentTickets(
            TravelerCategory category, int singleTicketsLast30Days, int discountPercent) {
        assertEquals(discountPercent, ReisDiscount.forTraveler(category, singleTicketsLast30Days).value());
    }

    @DisplayName("Counts the single tickets bought for oneself in the last 30 days")
    @Description("""
        Each purchase is written by the fields that differ from the default (a single ticket for an
        adult in ZONE_1); Hours Ago is measured back from the moment of the new purchase. A purchase
        exactly 30 days (720 hours) old is assumed to still count. Purchases by child travelers are
        assumed not to be bought for oneself and so do not count.
        """)
    @TableTest("""
        Scenario                       | Past Purchases                                                                                    | Counted Tickets?
        No history                     | []                                                                                                | 0
        On the 30 day limit            | [[hoursAgo: 720]]                                                                                 | 1
        Just past the 30 day limit     | [[hoursAgo: 721]]                                                                                 | 0
        One purchase in every zone     | [[zone: ZONE_1, hoursAgo: 1], [zone: ZONE_2, hoursAgo: 2], [zone: ZONE_3, hoursAgo: 3]]           | 3
        Period tickets beside a single | [[type: WEEKLY, hoursAgo: 5], [type: MONTHLY, hoursAgo: 6], [hoursAgo: 7]]                        | 1
        Child and senior purchases     | [[category: CHILD, hoursAgo: 1], [category: SENIOR, hoursAgo: 2], [category: ADULT, hoursAgo: 3]] | 2
        """)
    void countsSingleTicketsBoughtForOneself(List<PastPurchase> pastPurchases, int countedTickets) {
        assertEquals(countedTickets, RecentSingleTickets.count(pastPurchases, NOW));
    }

    @Test
    @DisplayName("Reads the purchase history and the clock to discount a new single ticket")
    void discountsNewTicketFromRepositoryHistory() {
        List<PastPurchase> history = List.of(
                purchase(1), purchase(2), purchase(3), purchase(4));
        PurchaseHistoryRepository repository = () -> history;
        Clock clock = Clock.fixed(NOW.toInstant(ZoneOffset.UTC), ZoneOffset.UTC);

        DiscountPercentage discount =
                new ReisDiscountCalculator(repository, clock).discountForNewSingleTicket(TravelerCategory.ADULT);

        assertEquals(5, discount.value());
    }

    private static PastPurchase purchase(int hoursAgo) {
        return new PastPurchase(
                NOW.minusHours(hoursAgo), TravelerCategory.ADULT, TicketType.SINGLE, ZoneValidity.ZONE_1);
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
