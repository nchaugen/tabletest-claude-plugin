package com.example;

import org.junit.jupiter.api.DisplayName;
import org.tabletest.junit.Description;
import org.tabletest.junit.TableTest;
import org.tabletest.junit.TypeConverterSources;

import java.util.List;

import static com.example.PurchaseConverters.NOW;
import static org.junit.jupiter.api.Assertions.assertEquals;

@TypeConverterSources(PurchaseConverters.class)
public class SingleTicketHistoryTest {

    @DisplayName("Counts single tickets bought less than 30 days before the new purchase")
    @Description("""
        Each past purchase is written as [hoursAgo: n] before the new purchase; type defaults to SINGLE,
        category to ADULT and zone to ZONE_1 unless a key says otherwise.
        Assumption: a purchase exactly 30 days (720 hours) old is outside the window.
        Open: should a child's past singles count towards the adult discount of the same account?
        Assumed yes: every single in the history counts, whatever category or zone it was for.
        """)
    @TableTest("""
        Scenario                     | Past Purchases                                                                                    | Window (Days) | Singles In Window?
        No purchases                 | []                                                                                                | 30            | 0
        Last hour inside the window  | [[hoursAgo: 719]]                                                                                 | 30            | 1
        Exactly at the window edge   | [[hoursAgo: 720]]                                                                                 | 30            | 0
        Several inside and outside   | [[hoursAgo: 1], [hoursAgo: 300], [hoursAgo: 719], [hoursAgo: 720], [hoursAgo: 2000]]              | 30            | 3
        Period tickets among singles | [[type: WEEKLY, hoursAgo: 1], [type: MONTHLY, hoursAgo: 2], [hoursAgo: 3]]                        | 30            | 1
        Singles in every zone        | [[zone: ZONE_1, hoursAgo: 1], [zone: ZONE_2, hoursAgo: 2], [zone: ZONE_3, hoursAgo: 3]]           | 30            | 3
        Singles for every category   | [[category: CHILD, hoursAgo: 1], [category: ADULT, hoursAgo: 2], [category: SENIOR, hoursAgo: 3]] | 30            | 3
        """)
    void countsSinglesInTheWindow(List<PastPurchase> pastPurchases, int windowDays, int singlesInWindow) {
        // The window length is policy fixed in the code; the 719/720 rows pin it.
        assertEquals(singlesInWindow, SingleTicketHistory.countInLast30Days(pastPurchases, NOW));
    }
}
