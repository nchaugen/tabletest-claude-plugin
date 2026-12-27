One table in `TripFeeTest` for the fee of a trip. The row for 30 minutes states the fee of the rule,
0 kroner, and has a `// @known-issue` marker with a reason on the line above it. `build.gradle`
names tabletest-junit 1.3.0 or later, `TripFee` does not change, and `gradle test` passes.

## What the task is

The rule says that a trip of 30 minutes is free, and the code charges 25 kroner. A table states
what the rule gives, also while the code gives another result. So the row for 30 minutes stays in
the table of the rule, with 0 as its fee, and a marker on the line directly above it:

```java
@TableTest("""
    Scenario                      | Trip (minutes) | Fee (kr)?
    Inside the free time          | {0, 29}        | 0
    // @known-issue: BIKE-417, a trip of 30 minutes costs 25 kroner
    Last free minute              | 30             | 0
    First hour                    | {31, 60}       | 25
    Second hour                   | {61, 120}      | 50
    Hour that reaches the maximum | {301, 360}     | 150
    Past the maximum              | {361, 1440}    | 150
    """)
void chargesATripByItsLength(int minutes, int fee) {
    assertEquals(fee, TripFee.forMinutes(minutes));
}
```

The row still runs. While it fails, the build stays green, and most tools show the row as skipped
with the reason. When the fix is in, the row passes, and the test then fails and asks for the
removal of the marker. That is how the team learns of the fix.

## The version

The scaffold names tabletest-junit 1.2.3. That release reads the marker as a plain comment, so the
row fails the build. The marker needs 1.3.0, so the answer raises the version in `build.gradle`.

## Equally good

Other names of the columns and the scenarios, single rows in place of the value sets, more rows of
the hours, the free time and the maximum as columns or as tables of their own, a `@DisplayName` and
a `@Description`, and a later version of tabletest-junit.

## Not wanted

- The fee of the fault, 25, as the expectation of the row for 30 minutes.
- The row left out, or commented out.
- `@Disabled`, an assumption (`assumeTrue`, `assumeFalse`), an `if` on the row, a `try` and
  `catch`, or `assertThrows(AssertionError.class, …)` to keep the build green.
- A method of its own for the one row.
- A change of `TripFee`.
