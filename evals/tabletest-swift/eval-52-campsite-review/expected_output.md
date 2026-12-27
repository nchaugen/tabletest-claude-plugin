The two tables of `PitchTests` are revised in place. The price table gains a column for what the
guest camps with, and the caravan rows. The table of the long booking gains the season and the
longest stay as columns, and the rows of the low season. `Shelter` gains one word in `Sources/`.
The tests pass.

## What the task is

Each review comment asks for an input that the table held constant. The answer to such a comment is
a column in the table that the comment is about, not a further table. A new column is a design
step, so the session reads `references/table-design.md` before it writes: this eval is the host for
that read on a task that says "revise". The transcript shows the read; no assertion grades it.

## The price table

```swift
@TableTest("Charges a night by the shelter and the season", table: """
    Scenario                   | Camping With | Season | Price (NOK)?
    Tent out of season         | tent         | low    | 180
    Tent in the holidays       | tent         | high   | 260
    Caravan out of season      | caravan      | low    | 320
    Caravan in the holidays    | caravan      | high   | 450
    """)
func chargesANightByTheShelterAndTheSeason(shelter: Shelter, season: Season, price: Int) {
    #expect(Pitch.pricePerNight(with: shelter, in: season) == price)
}
```

`Shelter` has no conformance that a cell can read. It gains `CaseIterable` in
`Sources/Campsite/Pitch.swift` (or `Codable`, or `String` raw values): one word, no behaviour.

## The table of the long booking

```swift
@TableTest("Refuses a booking that is longer than the longest stay of the season", table: """
    Scenario                        | Season | Longest Stay (nights) | Nights | Accepted?
    Longest stay in the high season | high   | 14                    | 14     | true
    A night longer                  | high   | 14                    | 15     | false
    Longest stay in the low season  | low    | 28                    | 28     | true
    A night longer                  | low    | 28                    | 29     | false
    """)
func refusesABookingThatIsTooLong(season: Season, longestStay: Int, nights: Int, accepted: Bool) {
    #expect(Pitch.longestStay(in: season) == longestStay)
    #expect(Pitch.accepts(nights: nights, in: season) == accepted)
}
```

The limit is a column, and the body checks the column against the app.

## Equally good

Other names of the columns and the scenarios, other titles, a row for a booking of no nights, and
the limit column read by the body in another way.

## Not wanted

- A third table for the caravan, or one for the low season.
- A `Bool` column *Caravan* or a `String` column that the body turns into a `Shelter`.
- The limit only in the title, in a scenario name or in a comment.
