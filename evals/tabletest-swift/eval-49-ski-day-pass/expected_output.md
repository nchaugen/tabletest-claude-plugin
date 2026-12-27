One table in `DayPassTests` for the price of each age group. The row for a skier of 67 states the
price of the rule, 380, and has a `// @known-issue` comment with a reason on the line above it. The
app code does not change, and the tests pass.

## What the task is

`DayPass.price(for:)` returns 520 for a skier of 67. The rule says 380: a senior from 67. The task
says that the fix comes later, that the run must stay green until then, and that the run must tell
when the fix is in. A marked row does both: while it fails, Swift Testing reports a known issue and
the run passes; when it passes, the test fails and asks for the removal of the marker.

## The table

```swift
@TableTest("Charges the price of the age group", table: """
    Scenario     | Age       | Price (NOK)?
    Small child  | 6         | 0
    Child        | {7, 15}   | 250
    Youth        | {16, 19}  | 380
    Adult        | {20, 66}  | 520
    // @known-issue: SKI-212, a skier of 67 pays the adult price
    First senior | 67        | 380
    Senior       | 68        | 380
    """)
func chargesThePriceOfTheAgeGroup(age: Int, price: Int) {
    #expect(DayPass.price(for: Skier(age: age)) == price)
}
```

- **The row at 67 states 380.** A row with 520 states the fault as the rule.
- **The marker stands on that row alone.** In a row with a value set, each value must fail, so 67
  has a row of its own: `{67, 80}` under a marker fails the test, because 80 passes.
- **The reason names the fault**, and it may name SKI-212.

## The age lines

Four lines, each from both sides: 6 and 7, 15 and 16, 19 and 20, 66 and 67.

## Equally good

Single rows in place of the value sets, other scenario names, a column name without the currency,
and no row above 67. A row at 68 or higher with 380 is right: the code gives 380 there.

## Not wanted

- `withKnownIssue` in the function body, with or without a condition on the age.
- A `.disabled` trait, a commented row, or a row that is left out.
- A change of `DayPass`.
