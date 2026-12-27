package com.example;

import org.tabletest.junit.TypeConverter;

import java.time.LocalDateTime;
import java.util.Map;

public class PurchaseConverters {
    /** The moment of the purchase being priced; purchases are written as hours before it. */
    public static final LocalDateTime NOW = LocalDateTime.of(2026, 12, 27, 12, 0);

    @TypeConverter
    public static PastPurchase parsePastPurchase(Map<String, String> fields) {
        return new PastPurchase(
                NOW.minusHours(Long.parseLong(fields.get("hoursAgo"))),
                TravelerCategory.valueOf(fields.getOrDefault("category", "ADULT")),
                TicketType.valueOf(fields.getOrDefault("type", "SINGLE")),
                ZoneValidity.valueOf(fields.getOrDefault("zone", "ZONE_1")));
    }
}
