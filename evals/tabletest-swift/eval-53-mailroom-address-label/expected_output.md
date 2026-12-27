One table in `AddressLabelTests` for the lines of a label. The expected label is one list cell, and
its parameter has `@ColumnRole(.lines)`, so the HTML report shows each label as a block of text. The
tests pass.

## What the task is

The function returns the lines of a label. A list cell holds them, one string for each line. By
default a report shows a list with bullets, which does not look like a label. `@ColumnRole(.lines)`
on the parameter asks the report for one block of text, a line for each string. The role changes
the report only: the function takes a plain `[String]`.

## The table

```swift
/// Fixture: a parcel for Kari Nordmann.
@TableTest("Writes the lines of an address label", table: """
    Scenario     | Company     | Care Of    | From Abroad | Label?
    Name only    |             |            | false       | [Kari Nordmann, Havnegata 12, 7010 Trondheim]
    At a company | Fjord Kaffe |            | false       | [Fjord Kaffe, "Att: Kari Nordmann", Havnegata 12, 7010 Trondheim]
    Care of      |             | Ola Hansen | false       | [Kari Nordmann, c/o Ola Hansen, Havnegata 12, 7010 Trondheim]
    From abroad  |             |            | true        | [Kari Nordmann, Havnegata 12, NO-7010 Trondheim, NORWAY]
    """)
func writesTheLinesOfAnAddressLabel(
    company: String?, careOf: String?, fromAbroad: Bool, @ColumnRole(.lines) label: [String]
) {
    let recipient = Recipient(name: "Kari Nordmann", company: company, careOf: careOf)

    #expect(AddressLabel.lines(for: recipient, fromAbroad: fromAbroad) == label)
}
```

A line with a colon, such as `Att: Kari Nordmann`, has quotes inside the list.

## The rules that the rows show

The plain label, a company, a care-of name, and a parcel from abroad.

## Equally good

A row that joins two or three of the rules, the name as a column, other scenario names,
`.lines(numbered: true)`, and `Recipient` as one cell where it gained `Codable` in `Sources/`.

## Not wanted

- The lines joined into one string, or a column for each line.
- A list cell with no role on its parameter: the report then shows bullets.
- A check of a part of the label only.
