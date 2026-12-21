I wrote the tests in `src/test/java/com/example/EventRegistrationServiceTest.java`. They compile, and all 16 cases fail with `UnsupportedOperationException` from the stub. That is the expected red state, and it shows every table row parsed and ran. I left the stub service alone and added `org.tabletest:tabletest-junit:1.2.3` to `build.gradle`.

**Table 1: rejects a registration without a name or with a malformed email**
- The rows cover:
  - optional fields absent (null);
  - optional fields given;
  - name null, empty or blank;
  - email null, empty, or missing the local part, the `@` or the domain.
- Each row checks `accepted()` and that the error message mentions "name" or "email". Accepted rows expect no error.
- The malformed-email and empty/blank-name rows use value sets, so they expand to several cases each.

**Table 2: applies the larger of the early-bird and group discounts to the base price**
- Columns show the early-bird cutoff (2025-03-01), the group threshold (5) and the £100 base price. They aren't passed to the service. They sit in the table so the boundaries are visible.
- The rows are:
  - the day before the cutoff, with groups of 1 or 4: 20% off, £80;
  - on the cutoff, with groups of 1 or 4: no discount, £100;
  - on the cutoff, with a group of 5: 15% off, £85;
  - the day before the cutoff, with a group of 5: 20% off, £80, which shows the discounts don't stack.

**Assumptions** (also written in each table's `@Description`):
- `discount` is a percentage (20, 15, 0), and `price` is the final price in pounds. The stub doesn't say which, so check this one first.
- Early-bird applies only strictly before 2025-03-01, so registering on that date gets no early-bird discount.
- A name of only spaces counts as missing.
- Error messages only need to contain "name" or "email". The exact wording isn't pinned.
- Prices are compared numerically, so `80` and `80.00` match.
- Not covered because the rules don't say: what error appears when both name and email are bad, and group sizes below 1.