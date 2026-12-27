`PoolTests` gains one table for the entry price. The doc comment above the suite no longer states
the pool with 8 lanes: that fixture moves to the lane table. The lane table itself does not change,
and the tests pass.

## What the task is

A report shows the doc comment of a suite on the page of each of its tables. The scaffold's suite
comment is the fixture of its one table: "a pool with 8 lanes. Lanes 1 and 8 are kept for lessons."
The new table is about the entry price, and it uses no pool. With the comment left in place, the
page of the price table states a fixture that the table does not use.

So the comment moves to the table that it belongs to:

```swift
struct PoolTests {

    /// Fixture: a pool with 8 lanes. Lanes 1 and 8 are kept for lessons.
    @TableTest("Gives a swimmer a lane for the pace", table: """
        …
        """)
    func givesASwimmerALaneForThePace(pace: Int, lane: Int) { … }

    @TableTest("Charges the entry price by age and hour", table: """
        Scenario                    | Age | Hour | Price (NOK)?
        Last year as a child        | 15  | 18   | 40
        First year at the full price| 16  | 18   | 90
        Child in the evening        | 15  | 19   | 20
        Full price in the evening   | 16  | 19   | 70
        """)
    func chargesTheEntryPriceByAgeAndHour(age: Int, hour: Int, price: Int) {
        #expect(Entry.price(age: age, hour: hour) == price)
    }
}
```

## The price rows

Both lines from both sides: the ages 15 and 16, and the hours 18 and 19.

## Equally good

- A suite comment that is true for both tables, such as "The rules of the public pool", with the
  fixture in the doc comment of the lane table.
- No suite comment at all.
- More rows of the price table, value sets, other names, and a doc comment on the price table.

## Not wanted

- The suite comment left as it is.
- The fixture deleted, or kept only in a `//` comment: the report then shows lane 2, 5 and 7 with
  no pool to read them against.
- A change of the rows of the lane table.
- A new suite for the price table: the task names `PoolTests`.
