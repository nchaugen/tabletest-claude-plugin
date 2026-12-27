One table in `BrewingTests` for the brew of each leaf. A leaf cell holds the case name of the
`Leaf`, such as `sencha`, through one line in the test target. The app code does not change, and
the tests pass.

## What the task is

`Leaf` has `String` raw values, so a cell reads the raw value by default. Here the raw values are
the keys of the stock database (`TEA_GREEN_SENCHA`). A shop owner who reads the report does not
know those keys. The app has no other word for a leaf: `Leaf` has no display name. So the cell
holds the case name, and one line in the test target makes the cell read it:

```swift
extension Leaf: TableValueDecodable {}
```

`@retroactive` before `TableValueDecodable` is also right.

## The table

```swift
@TableTest("Brews each leaf at its temperature and time", table: """
    Scenario                    | Leaf             | Strong        | Water (°C)? | Minutes?
    Sencha, also as strong      | sencha           | {false, true} | 75          | 1
    Gyokuro, also as strong     | gyokuro          | {false, true} | 60          | 2
    Darjeeling                  | darjeeling       | false         | 90          | 3
    Strong darjeeling           | darjeeling       | true          | 90          | 5
    Leaves for boiling water    | {puerh, rooibos} | false         | 100         | 5
    Strong, in boiling water    | {puerh, rooibos} | true          | 100         | 7
    """)
func brewsEachLeafAtItsTemperatureAndTime(leaf: Leaf, strong: Bool, celsius: Int, minutes: Int) {
    #expect(Brewing.brew(for: leaf, strong: strong) == Brew(celsius: celsius, minutes: minutes))
}
```

## The rules that the rows show

- Each of the five leaves has its temperature and its minutes for a normal pot.
- A strong pot is shown for a leaf that it changes and for a leaf that it does not change.

## Equally good

Two tables (the normal pot, and the strong pot), single rows in place of the value sets, other
scenario names and column names, and `Brew` as one expected cell where `Brew` gained `Codable` in
`Sources/`.

## Not wanted

- A cell with a key of the stock database.
- A changed raw value in `Leaf`.
- A word that the answer invents for a leaf, with code that lists the leaves to convert it: a
  `switch`, a dictionary, a test-local copy of the enum, or a conformance with a body.
- A display name added to `Leaf` for the test.
