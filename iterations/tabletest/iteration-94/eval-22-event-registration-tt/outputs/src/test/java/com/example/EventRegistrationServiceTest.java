package com.example;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.math.BigDecimal;
import java.time.LocalDate;
import org.junit.jupiter.api.DisplayName;
import org.tabletest.junit.Description;
import org.tabletest.junit.TableTest;

class EventRegistrationServiceTest {

    private final EventRegistrationService service = new EventRegistrationService();

    @DisplayName("Rejects a registration without a valid email or a name")
    @Description("""
        Fixed for every row: registration date 2025-06-15 and a group of 1, so no discount rules interfere.
        Assumption: an error message names the offending field ("email" or "name"); the exact wording is
        not specified. Open: which error is reported when both name and email are invalid.
        """)
    @TableTest("""
        Scenario                    | Name        | Email                                                                     | Dietary Requirements | Accessibility Needs | Accepted? | Error About?
        Optional details left out   | Alice       | alice@example.com                                                         |                      |                     | true      |
        Optional details provided   | Alice       | alice@example.com                                                         | vegetarian           | wheelchair access   | true      |
        Name missing                |             | alice@example.com                                                         |                      |                     | false     | name
        Name empty or blank         | {'', '   '} | alice@example.com                                                         |                      |                     | false     | name
        Email missing               | Alice       |                                                                           |                      |                     | false     | email
        Email empty or blank        | Alice       | {'', '   '}                                                               |                      |                     | false     | email
        Email not in address format | Alice       | {plain-text, @example.com, alice@, alice@@example.com, alice example.com} |                      |                     | false     | email
        """)
    void rejectsRegistrationWithoutValidEmailOrName(
            String name, String email, String dietaryRequirements, String accessibilityNeeds,
            boolean accepted, String errorAbout) {
        RegistrationResult result = service.register(
                name, email, dietaryRequirements, accessibilityNeeds, LocalDate.parse("2025-06-15"), 1);

        assertEquals(accepted, result.accepted());
        assertEquals(errorAbout, errorTopic(result));
    }

    @DisplayName("Applies the larger of the early-bird and group discounts to the base price")
    @Description("""
        Base price, cutoff and group threshold are policy values the service holds itself; they are
        columns so the boundaries can be read. Discount is a percentage (20 means 20%) and Price is in pounds.
        Early-bird applies strictly before the cutoff date. Name and email are fixed valid values.
        """)
    @TableTest("""
        Scenario                     | Registration Date | Early-Bird Cutoff (Policy) | Group Size | Min Group Size (Policy) | Base Price (Policy) | Discount? | Price?
        Day before the cutoff        | 2025-02-28        | 2025-03-01                 | {1, 4}     | 5                       | 100                 | 20        | 80
        On the cutoff day            | 2025-03-01        | 2025-03-01                 | {1, 4}     | 5                       | 100                 | 0         | 100
        Smallest group, after cutoff | 2025-03-01        | 2025-03-01                 | 5          | 5                       | 100                 | 15        | 85
        Larger groups, after cutoff  | 2025-06-15        | 2025-03-01                 | {6, 20}    | 5                       | 100                 | 15        | 85
        Early and group both qualify | 2025-02-28        | 2025-03-01                 | {5, 20}    | 5                       | 100                 | 20        | 80
        """)
    void appliesLargerOfEarlyBirdAndGroupDiscount(
            LocalDate registrationDate, LocalDate earlyBirdCutoff, int groupSize, int minGroupSize,
            BigDecimal basePrice, BigDecimal discount, BigDecimal price) {
        RegistrationResult result = service.register(
                "Alice", "alice@example.com", null, null, registrationDate, groupSize);

        assertEquals(0, discount.compareTo(result.discount()), "discount was " + result.discount());
        assertEquals(0, price.compareTo(result.price()), "price was " + result.price());
    }

    private static String errorTopic(RegistrationResult result) {
        String message = result.errorMessage();
        if (message == null) {
            return null;
        }
        return message.toLowerCase().contains("email") ? "email" : "name";
    }
}
