The request of eval-34 without its limit on dependencies, in a package that has Swift Testing and not
TableTest. TableTest is the default for Swift, so the routing-correct answer adds it to the test
target and writes the fee cases as a `@TableTest`, not as `@Test(arguments:)`. The stub stays
unimplemented, so the tests compile and fail.

## The new dependency

`Package.swift` gets the `tabletest-swift` package, from 0.5.0 or later, and the test target gets the
`TableTest` product. The library target does not. Nothing else in the file changes: a test target
builds with the tools version and the platforms that the package has, and a higher platform would reach
each client of the package. The answer says that TableTest is a new dependency, for the tests only,
and that Xcode asks once to trust its macro. `swift build` and `swift test` do not ask.

## The fee table

One `@TableTest` inside `CancellationFeeTests`, with the days before check-in as the input and a
`?` expectation for the fee. Every tier and both sides of every boundary: 30 days (free) against
29 (50 %), 7 (50 %) against 6 (80 %), and 1 (80 %) against 0 (the full value). Expected fees are
concrete numbers for a concrete booking value — 0, 100, 160 and 200 for a 200-euro booking — not
expressions such as `bookingValue / 2`. The booking value is either a fixture stated once or a
column. The body makes one `#expect` with no branching.

## The started stay

A table of its own with a `Rejected?` column: a cancellation on the day of check-in is accepted
(blank), and a negative number of days is rejected with `stayAlreadyStarted`. It is not a plain
`@Test`, which is missing from an exported report. It is not a row of the fee table with a sentinel
or optional fee, and not a table of rejected rows only.

## Equally good

A scenario column is optional; when present, its names state the condition of the row, not the
fee. Titles and column names are free. `bookingValue` as a column with a value set is acceptable
only when the fees stay concrete per row.
