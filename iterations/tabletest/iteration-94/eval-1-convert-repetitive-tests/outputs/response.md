I replaced the three tests in `src/test/java/com/example/DiscountServiceTest.java` with one `@TableTest` that has a row per tier. I haven't run the tests. I also haven't run a Maven build to check the new dependency resolves. The formatter script ran and aligned the table.

```java
@DisplayName("Sets the discount from the customer tier")
@TableTest("""
    Scenario    | Customer Tier | Amount | Discount?
    Top tier    | GOLD          | 100    | 20
    Middle tier | SILVER        | 100    | 10
    Lowest tier | BRONZE        | 100    | 0
    """)
void setsDiscountFromCustomerTier(String customerTier, int amount, int discount) {
    assertEquals(discount, discountService.calculate(customerTier, amount));
}
```

- **Dependency:** I added `org.tabletest:tabletest-junit:1.2.3` (test scope) to `pom.xml`. JUnit was already at 6.0.3, which is above the required 5.11.
- **Amount column:** All three originals used an amount of 100, so I kept it as its own column, so the table shows the base the discount is taken from. I didn't add rows for other amounts, since that would go beyond a straight conversion.
- **Rows kept as they were:** I made no changes to `DiscountService`. The only tiers covered are the same three the old tests covered. Unknown tiers, which currently get 0, remain untested.