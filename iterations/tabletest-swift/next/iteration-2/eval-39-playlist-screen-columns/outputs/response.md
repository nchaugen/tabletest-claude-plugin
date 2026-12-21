I converted `PlaylistScreenTests` to a single `@TableTest`. It builds, and all 12 cases pass under `swift test`.

**What changed in the tests**
- The old table held two complete screens per row, so you had to compare them to see what the user had done. The new table has a **Screen** column and a **Change** column, in domain words like `adds a rating rule` and `sorts by artist`.
- Two test-local enums with `String` raw values build the screen and apply the change. The test function has no branches.
- **Edited?** and **Actions?** are both outputs of the same rule, so they share the table.
- Rows that gave the same answer are merged using value sets. For example, adding a rating rule and sorting by artist both make an edited playlist, so they share one row.
- Scenario names say where each row stands and don't repeat its answer. The fixture is in the doc comment.

**One change outside the test file**
I added `CaseIterable` to `PlaylistScreen.Action` in `Sources/Playlists/PlaylistScreen.swift`. This lets the `Actions?` cell read case names like `[revert, saveAsNew]`, and it adds no behaviour.

**The case count goes from 10 to 12.** I made these changes on purpose:
- **Library rules:** the old library rows used a rock genre rule and an unplayed-only rule. The new "adds a rating rule" and "limits to unplayed songs" cover the same logic on the library, but not a genre rule, because the shared rating rule is applied to the library as well as to playlists.
- **Unread-rule playlist:** it now also gets the "sorts by artist" case. I also added the unchanged case for it, which the old table already had.
- **Removing every rule:** this is now also tried on the unread-rule playlist, a new case that gives `[revert]`.

I assumed library "no rule, as opened" is just `no change`. The library starts with no rules, most recently added first.