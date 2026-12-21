I wrote the tests in `src/test/java/com/example/EventRegistrationServiceTest.java`. They compile, and all 22 generated cases fail with the stub's `UnsupportedOperationException`. That is the failure you'd expect before implementing, and no table parsing or conversion errors showed up. The tests have never passed, so the expected values are unchecked against a real implementation. I left the service stub as it was and added `org.tabletest:tabletest-junit:1.2.3` to `build.gradle`.

**Table 1: "Rejects a registration without a valid email or a name"** (7 rows, 12 cases)
- Accepted: optional details left out (both null), and optional details provided.
- Rejected for name: a missing name (null), and an empty or blank name.
- Rejected for email: a missing email (null), an empty or blank email, and malformed addresses (`plain-text`, `@example.com`, `alice@`, `alice@@example.com`, `alice example.com`).
- Each row checks `accepted()` and which field the error message is about.

**Table 2: "Applies the larger of the early-bird and group discounts to the base price"** (5 rows, 10 cases)
- Day before the cutoff (2025-02-28) with a group of 1 or 4 gets 20% off, so £80.
- On the cutoff day (2025-03-01) with a group of 1 or 4 gets 0% off, so £100.
- A group of exactly 5 after the cutoff gets 15% off, so £85. Groups of 6 and 20 get the same.
- Early-bird and a group of 5 or 20 together get 20% off, so £80. The discounts don't stack: not 35%, and not £65.
- The base price (£100), cutoff date and group threshold (5) appear as policy columns so the boundaries are visible. The service doesn't take them as arguments.

**Assumptions** (also recorded in the `@Description` annotations):
- `discount()` is a percentage (20 means 20%), and `price()` is the final price in pounds. The stub doesn't say which, so check this one first. Values are compared with `compareTo`, so scale doesn't matter.
- "Before 2025-03-01" excludes the cutoff day itself.
- The error text isn't specified, so the tests only check that the message mentions "email" or "name".
- I didn't test a registration where both name and email are invalid, group sizes of 0 or below, or the price and discount on a rejected result. The spec says nothing on these.
- The row for early-bird plus group has the early-bird discount winning every time, since 20% is always above 15%.

`EventRegistration` and `RegistrationService` also extend the stub. The tests only use `EventRegistrationService`.