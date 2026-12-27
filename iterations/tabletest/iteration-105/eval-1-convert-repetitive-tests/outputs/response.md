I've replaced the three tests with one `@TableTest` in `DiscountServiceTest.java`, and `mvn test` passes (3 tests run, 0 failures).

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

- **Dependency:** `pom.xml` had no TableTest dependency, so I added `org.tabletest:tabletest-junit:1.3.0` with test scope.
- **Amount column:** all three originals used 100, so `Amount` is constant. I kept it as a column so the discount rates (20% and 10%) can be read off the table.
- **Not covered:** the originals only tested 100. I didn't add rows for other amounts, such as ones where integer rounding matters, or for unknown tiers. Both are easy to add as rows.