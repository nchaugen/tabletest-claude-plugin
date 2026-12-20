I wrote the tests in `src/test/java/com/example/EventRegistrationServiceTest.java`. They compile and run, and all 26 cases fail. That's expected, since the stub throws `UnsupportedOperationException`. I left the service logic unimplemented.

I also added `org.tabletest:tabletest-junit:1.2.3` to `build.gradle`.

**Two tables, one per rule**
1. **`rejectsInvalidRegistrations`**
   - Rows cover a valid registration and each optional-field combination: neither, both, only dietary, only accessibility, and empty strings. They also cover a valid email shape (dots, `+tag`, subdomain) and a missing name (null, empty, whitespace).
   - Email rows cover null, empty or whitespace, and the malformed forms `plainaddress`, `@example.com`, `alice@`, `alice@@example.com` and an address with a space.
   - `Accepted?` is the outcome. `Error Mentions?` is `name` or `email`.
2. **`appliesTheLargerDiscount`** shows the larger of the early-bird and group discounts applied to the £100 base price.
   - The early-bird cutoff of 2025-03-01 is a column. The rows cover the day before it and the cutoff day itself.
   - Group sizes of 4 and 5 or more straddle the group threshold.
   - Early-bird combined with a group of 4 gives £20 off. Early-bird combined with a group of 5 or more also gives £20 off, which is the non-stacking case.

**Assumptions** (also in the `@Description` annotations):
- "Before 2025-03-01" means strictly before, so the cutoff day itself gets no early-bird discount.
- `discount` and `price` are pound amounts (20 and 80), not rates. They're compared with `compareTo`, so scale doesn't matter.
- The error text isn't specified, so a rejection is checked by whether its message mentions "name" or "email". An accepted result must have no message. You may want to tighten this once the real messages exist.
- A bare `alice@example` with no TLD is not covered, and neither is a group size below 1. Both are left as open questions.