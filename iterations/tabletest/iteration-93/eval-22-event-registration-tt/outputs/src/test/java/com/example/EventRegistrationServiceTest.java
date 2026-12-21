package com.example;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.math.BigDecimal;
import java.time.LocalDate;
import org.junit.jupiter.api.DisplayName;
import org.tabletest.junit.Description;
import org.tabletest.junit.TableTest;

class EventRegistrationServiceTest {

    private final EventRegistrationService service = new EventRegistrationService();

    @DisplayName("Rejects a registration with a missing name or a malformed email")
    @Description("""
        Assumptions: the error message names the offending field ("name" or "email"), and
        a registration with several problems is not tested here. Dietary requirements and
        accessibility needs are optional, so they vary on the accepted rows. Registration
        date and group size are held at a valid early-bird single registration.
        """)
    @TableTest("""
        Scenario                    | Name        | Email                                                                                          | Dietary Requirements | Accessibility Needs | Accepted? | Error Mentions?
        Complete details            | Ana Silva   | ana@example.com                                                                                | vegan                | step-free access    | true      |
        Optional details absent     | Ana Silva   | ana.silva+events@example.co.uk                                                                 |                      |                     | true      |
        Optional details empty      | Ana Silva   | ana@example.com                                                                                | ''                   | ''                  | true      |
        Name absent                 |             | ana@example.com                                                                                |                      |                     | false     | name
        Name empty or blank         | {'', '   '} | ana@example.com                                                                                |                      |                     | false     | name
        Email absent                | Ana Silva   |                                                                                                |                      |                     | false     | email
        Email empty or blank        | Ana Silva   | {'', '   '}                                                                                    |                      |                     | false     | email
        Email not in address format | Ana Silva   | {plainaddress, missing-domain@, @missing-local.com, two@@example.com, "spaces in@example.com"} |                      |                     | false     | email
        """)
    void rejectsInvalidNameOrEmail(
            String name,
            String email,
            String dietaryRequirements,
            String accessibilityNeeds,
            boolean accepted,
            String errorMentions) {
        RegistrationResult result = service.register(
                name, email, dietaryRequirements, accessibilityNeeds, LocalDate.parse("2025-02-01"), 1);

        assertEquals(accepted, result.isAccepted());
        assertEquals(errorMentions, fieldMentionedIn(result.getErrorMessage()));
    }

    @DisplayName("Applies the larger of the early-bird and group discounts to the base price")
    @Description("""
        Base price is £100 per registration. Assumptions: Discount is a percentage (20 means
        20%), Price is the amount payable after discount, and amounts are compared by value
        regardless of scale. Discounts never stack: the row with both shows 20%, not 35%.
        Name and email are valid and optional fields are absent throughout.
        """)
    @TableTest("""
        Scenario                            | Registration Date | Early-Bird Cutoff (Policy) | Group Size | Group Minimum (Policy) | Discount (%)? | Price (£)?
        Day before cutoff, single           | 2025-02-28        | 2025-03-01                 | 1          | 5                      | 20            | 80.00
        On the cutoff day, single           | 2025-03-01        | 2025-03-01                 | 1          | 5                      | 0             | 100.00
        After cutoff, just under group size | 2025-03-01        | 2025-03-01                 | 4          | 5                      | 0             | 100.00
        After cutoff, at group size         | 2025-03-01        | 2025-03-01                 | 5          | 5                      | 15            | 85.00
        Before cutoff, at group size        | 2025-02-28        | 2025-03-01                 | 5          | 5                      | 20            | 80.00
        """)
    void appliesTheLargerDiscount(
            LocalDate registrationDate,
            LocalDate earlyBirdCutoff,
            int groupSize,
            int groupMinimum,
            BigDecimal discountPercent,
            BigDecimal price) {
        // Cutoff and group minimum are policy constants the service hardcodes; the columns state them.
        RegistrationResult result =
                service.register("Ana Silva", "ana@example.com", null, null, registrationDate, groupSize);

        assertEquals(0, discountPercent.compareTo(result.getDiscount()));
        assertEquals(0, price.compareTo(result.getPrice()));
    }

    private static String fieldMentionedIn(String errorMessage) {
        if (errorMessage == null) {
            return null;
        }
        String message = errorMessage.toLowerCase();
        if (message.contains("email")) {
            return "email";
        }
        return message.contains("name") ? "name" : message;
    }
}
