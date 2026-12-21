I wrote two TableTests, and they compile and run. All 19 generated cases fail with `UnsupportedOperationException` from the stub, which is the expected red state before implementation.

The tests are in `src/test/java/com/example/EventRegistrationServiceTest.java`. I also added `org.tabletest:tabletest-junit:1.2.3` to `build.gradle`. The service stays a stub.

**1. Validation: rejects a missing name or malformed email.** This table covers:
- Accepted registrations with complete, absent (null) and empty dietary and accessibility fields.
- A missing name: null, empty and blank.
- A missing email: null, empty and blank.
- Five malformed email shapes: no `@`, no domain, no local part, a double `@`, and a space.

**2. Pricing: applies the larger of the early-bird and group discounts.** The rows are:
- The day before the 2025-03-01 cutoff (20%, £80).
- The cutoff day itself (0%, £100).
- A group of 4 (0%, £100).
- A group of 5 (15%, £85).
- A group of 5 before the cutoff (20%, £80, so the discounts don't stack).

The cutoff date and group minimum are columns, so the boundaries show in the table.

**Assumptions** (also recorded in the `@Description` annotations):
- `discount` is a percentage, so 20 means 20%.
- `price` is the amount payable for the registration after discount. The £100 base is per registration, not multiplied by group size.
- Amounts are compared by value, not scale (`100.00` equals `100`).
- Early-bird applies strictly before 2025-03-01, so registering on that date gets no early-bird discount.
- A rejected result's error message mentions "name" or "email". The tests check this by substring.
- Registrations with several problems at once aren't tested, because the spec doesn't say which error wins.

I didn't change the extra `RegistrationService` and `EventRegistration` subclasses.