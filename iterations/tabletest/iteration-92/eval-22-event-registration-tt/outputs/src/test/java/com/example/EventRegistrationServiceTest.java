package com.example;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.time.LocalDate;
import org.junit.jupiter.api.DisplayName;
import org.tabletest.junit.Description;
import org.tabletest.junit.TableTest;

class EventRegistrationServiceTest {

    private final EventRegistrationService service = new EventRegistrationService();

    @DisplayName("Rejects a registration without a name or with a malformed email")
    @Description("""
        Registration date and group size are held at values that earn no discount (a single
        attendee well after early-bird closing). The error text is not specified, so a rejection
        is checked by which field its message mentions (case-insensitive); an accepted
        registration must carry no message. Open: the exact wording of the messages, and what
        happens when name and email are both invalid.
        """)
    @TableTest("""
        Scenario                          | Name          | Email                                                                             | Dietary Requirements | Accessibility Needs | Accepted? | Error Mentions?
        Name and email only               | Alice Johnson | alice@example.com                                                                 |                      |                     | true      |
        Both optional details supplied    | Alice Johnson | alice@example.com                                                                 | vegetarian           | wheelchair access   | true      |
        Only dietary requirements         | Alice Johnson | alice@example.com                                                                 | vegan                |                     | true      |
        Only accessibility needs          | Alice Johnson | alice@example.com                                                                 |                      | hearing loop        | true      |
        Optional details empty            | Alice Johnson | alice@example.com                                                                 | ''                   | ''                  | true      |
        Dotted, tagged, subdomain address | Alice Johnson | first.last+events@mail.example.co.uk                                              |                      |                     | true      |
        Name absent                       |               | alice@example.com                                                                 |                      |                     | false     | name
        Name empty or whitespace          | {'', '   '}   | alice@example.com                                                                 |                      |                     | false     | name
        Email absent                      | Alice Johnson |                                                                                   |                      |                     | false     | email
        Email empty or whitespace         | Alice Johnson | {'', '   '}                                                                       |                      |                     | false     | email
        Email malformed                   | Alice Johnson | {plainaddress, @example.com, alice@, alice@@example.com, alice smith@example.com} |                      |                     | false     | email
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
        assertEquals(errorMentions, fieldMentionedBy(result.errorMessage()));
    }

    @DisplayName("Applies the larger of the early-bird and group discounts to the base price")
    @Description("""
        Early-bird is 20% and a group discount is 15%, and they do not stack. Discount and
        price are monetary amounts in pounds, compared numerically (scale is ignored). Name and
        email are held at valid values. Open: behaviour for a group size below 1.
        """)
    @TableTest("""
        Scenario                           | Registration Date | Early-Bird Cutoff (Policy) | Group Size | Base Price (£) | Discount (£)? | Price (£)?
        No discount applies                | 2025-03-01        | 2025-03-01                 | 1          | 100            | 0             | 100
        Day before the cutoff              | 2025-02-28        | 2025-03-01                 | 1          | 100            | 20            | 80
        Long before the cutoff             | 2025-01-01        | 2025-03-01                 | 1          | 100            | 20            | 80
        Group just under the minimum       | 2025-03-01        | 2025-03-01                 | 4          | 100            | 0             | 100
        Group at the minimum or larger     | 2025-03-01        | 2025-03-01                 | {5, 50}    | 100            | 15            | 85
        Early-bird with a group of 4       | 2025-02-28        | 2025-03-01                 | 4          | 100            | 20            | 80
        Early-bird with a qualifying group | 2025-02-28        | 2025-03-01                 | {5, 50}    | 100            | 20            | 80
        """)
    void appliesTheLargerDiscount(
            LocalDate registrationDate,
            LocalDate earlyBirdCutoff,
            int groupSize,
            BigDecimal basePrice,
            BigDecimal discount,
            BigDecimal price) {
        RegistrationResult result =
                service.register("Alice Johnson", "alice@example.com", null, null, registrationDate, groupSize);

        assertTrue(result.accepted());
        assertEquals(0, discount.compareTo(result.discount()), "discount was " + result.discount());
        assertEquals(0, price.compareTo(result.price()), "price was " + result.price());
    }

    private static String fieldMentionedBy(String errorMessage) {
        if (errorMessage == null) {
            return null;
        }
        String lower = errorMessage.toLowerCase();
        if (lower.contains("email")) {
            return "email";
        }
        return lower.contains("name") ? "name" : null;
    }
}
