package com.example;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.math.BigDecimal;
import java.time.LocalDate;
import org.junit.jupiter.api.DisplayName;
import org.tabletest.junit.Description;
import org.tabletest.junit.TableTest;

public class EventRegistrationServiceTest {

    private final EventRegistrationService service = new EventRegistrationService();

    @DisplayName("Rejects a registration without a valid name or email")
    @Description("""
        Dietary requirements and accessibility needs are optional, so absent values are accepted.
        Date and group size are held at values that carry no discount.
        The exact wording of the error message is not specified: a rejection must say which
        field is at fault, and the check looks for the word "email" or "name" in the message.
        """)
    @TableTest("""
        Scenario                        | Name        | Email                   | Dietary Requirements | Accessibility Needs | Accepted? | Error Mentions?
        Optional details absent         | Alex Morgan | alex.morgan@example.com |                      |                     | true      |
        Dietary requirements only       | Alex Morgan | alex.morgan@example.com | vegan                |                     | true      |
        Accessibility needs only        | Alex Morgan | alex.morgan@example.com |                      | step-free access    | true      |
        Name not provided               |             | alex.morgan@example.com |                      |                     | false     | name
        Name without visible characters | {'', '   '} | alex.morgan@example.com |                      |                     | false     | name
        Email not provided              | Alex Morgan |                         |                      |                     | false     | email
        Email without visible chars     | Alex Morgan | {'', '   '}             |                      |                     | false     | email
        Email without an at sign        | Alex Morgan | alex.morgan.example.com |                      |                     | false     | email
        Email without a domain          | Alex Morgan | alex.morgan@            |                      |                     | false     | email
        Email without a local part      | Alex Morgan | @example.com            |                      |                     | false     | email
        Email containing a space        | Alex Morgan | alex morgan@example.com |                      |                     | false     | email
        """)
    void validatesNameAndEmail(
            String name,
            String email,
            String dietaryRequirements,
            String accessibilityNeeds,
            boolean accepted,
            String errorMentions) {
        RegistrationResult result = service.register(
                name, email, dietaryRequirements, accessibilityNeeds, LocalDate.parse("2025-06-01"), 1);

        assertEquals(accepted, result.accepted());
        assertEquals(errorMentions, fieldMentionedBy(result));
    }

    @DisplayName("Charges the base price less the larger of the early-bird and group discounts")
    @Description("""
        Assumptions where the rules leave room: the early-bird discount applies to dates strictly
        before the cutoff; price is per person (a group size does not multiply it); the discount
        is the amount in pounds taken off the base price, so at a base price of 100 it equals
        the percentage. Amounts are compared by value, ignoring scale (80 equals 80.00).
        """)
    @TableTest("""
        Scenario                           | Registration Date | Early-Bird Cutoff | Group Size | Group Minimum | Base Price | Discount? | Price?
        Day before the early-bird cutoff   | 2025-02-28        | 2025-03-01        | 1          | 5             | 100        | 20        | 80
        On the early-bird cutoff           | 2025-03-01        | 2025-03-01        | 1          | 5             | 100        | 0         | 100
        One short of the group minimum     | 2025-03-01        | 2025-03-01        | 4          | 5             | 100        | 0         | 100
        At the group minimum               | 2025-03-01        | 2025-03-01        | 5          | 5             | 100        | 15        | 85
        Group qualifying inside the window | 2025-02-28        | 2025-03-01        | 5          | 5             | 100        | 20        | 80
        """)
    void appliesTheLargerOfEarlyBirdAndGroupDiscount(
            LocalDate registrationDate,
            LocalDate earlyBirdCutoff,
            int groupSize,
            int groupMinimum,
            BigDecimal basePrice,
            BigDecimal discount,
            BigDecimal price) {
        // The cutoff, group minimum and base price are fixed inside the service; the columns state them.
        RegistrationResult result = service.register(
                "Alex Morgan", "alex.morgan@example.com", null, null, registrationDate, groupSize);

        assertEquals(true, result.accepted());
        assertEquals(0, discount.compareTo(result.discount()));
        assertEquals(0, price.compareTo(result.price()));
    }

    private static String fieldMentionedBy(RegistrationResult result) {
        String message = result.errorMessage() == null ? "" : result.errorMessage().toLowerCase();
        return message.contains("email") ? "email" : message.contains("name") ? "name" : null;
    }
}
