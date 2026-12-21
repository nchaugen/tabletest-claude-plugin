package com.example;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.stream.Stream;
import org.junit.jupiter.api.DisplayName;
import org.tabletest.junit.Description;
import org.tabletest.junit.TableTest;

class EventRegistrationServiceTest {

    private final EventRegistrationService service = new EventRegistrationService();

    @DisplayName("Rejects a registration without a name or with a malformed email")
    @Description("""
        Assumptions: a blank (whitespace-only) name counts as missing; an address is malformed when it
        lacks a local part, an '@' or a domain. The error message is expected to mention the offending
        field ("name" or "email"); its exact wording is not pinned. Every row registers on 2025-04-01
        in a group of 1, so no discount applies. Open: which error is reported when both name and
        email are invalid is not specified, so no row covers it.
        """)
    @TableTest("""
        Scenario               | Name        | Email                                | Dietary Requirements | Accessibility Needs | Accepted? | Error Mentions?
        Optional fields absent | Alice       | alice@example.com                    |                      |                     | true      |
        Optional fields given  | Alice       | alice@example.com                    | vegan                | wheelchair access   | true      |
        Name absent            |             | alice@example.com                    |                      |                     | false     | name
        Name empty or blank    | {'', '   '} | alice@example.com                    |                      |                     | false     | name
        Email absent           | Alice       |                                      |                      |                     | false     | email
        Email empty            | Alice       | ''                                   |                      |                     | false     | email
        Email malformed        | Alice       | {plainaddress, alice@, @example.com} |                      |                     | false     | email
        """)
    void rejectsInvalidRegistrations(
            String name,
            String email,
            String dietaryRequirements,
            String accessibilityNeeds,
            boolean accepted,
            String errorMentions) {
        RegistrationResult result = service.register(
                name, email, dietaryRequirements, accessibilityNeeds, LocalDate.parse("2025-04-01"), 1);

        assertEquals(accepted, result.accepted());
        assertEquals(errorMentions, errorTopic(result));
    }

    @DisplayName("Applies the larger of the early-bird and group discounts to the base price")
    @Description("""
        Discount is expressed as a percentage of the base price. Discount and price are verified together
        because register(...) exposes no narrower seam for the discount alone. Prices are compared
        numerically, ignoring BigDecimal scale. Every row uses a valid name and email. Group sizes
        below 1 are not specified and not covered.
        """)
    @TableTest("""
        Scenario                         | Registration Date | Early-Bird Cutoff | Group Size | Group Threshold | Base Price (GBP) | Discount (%)? | Price (GBP)?
        Day before the early-bird cutoff | 2025-02-28        | 2025-03-01        | {1, 4}     | 5               | 100              | 20            | 80
        On the early-bird cutoff         | 2025-03-01        | 2025-03-01        | {1, 4}     | 5               | 100              | 0             | 100
        Group at the threshold, late     | 2025-03-01        | 2025-03-01        | 5          | 5               | 100              | 15            | 85
        Group at the threshold, early    | 2025-02-28        | 2025-03-01        | 5          | 5               | 100              | 20            | 80
        """)
    void appliesTheLargerDiscount(
            LocalDate registrationDate,
            LocalDate earlyBirdCutoff,
            int groupSize,
            int groupThreshold,
            BigDecimal basePrice,
            BigDecimal discountPercent,
            BigDecimal price) {
        RegistrationResult result =
                service.register("Alice", "alice@example.com", null, null, registrationDate, groupSize);

        assertEquals(0, discountPercent.compareTo(result.discount()), "discount was " + result.discount());
        assertEquals(0, price.compareTo(result.price()), "price was " + result.price());
    }

    private static String errorTopic(RegistrationResult result) {
        String message = result.errorMessage();
        return Stream.of("email", "name")
                .filter(topic -> message != null && message.toLowerCase().contains(topic))
                .findFirst()
                .orElse(null);
    }
}
