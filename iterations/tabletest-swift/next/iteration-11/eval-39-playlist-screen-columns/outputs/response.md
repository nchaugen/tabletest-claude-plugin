I converted `PlaylistScreenTests.swift` to one `@TableTest`. `swift test` builds it and all 17 cases pass. The `writeDBwithCachedResponse` lines are cache noise from `swift-test` and not test failures.

**Redesign.** The old rows were whole `PlaylistScreen` values, so you had to compare two queries to see what the user had done. The table now has the situation and the action as columns:
- **`Screen`**: `library`, `playlist`, or `playlist with an unread rule`.
- **`Change`**: `no change`, `changes the order`, `adds a genre rule`, `adds a minimum rating`, `limits to unplayed songs`, or `removes every rule`.
- **`Edited?` and `Actions?`**: both are outputs of the same screen rule, so they share the table.

`Screen` and `Change` are test-local enums with string raw values. They build the fixture, and the test body only arranges, acts and asserts.

**Value sets.** Rows that gave the same answer are merged into one row with a value set of changes. For example, a changed order and any added rule give the same actions on a playlist.

**App change.** I added `CaseIterable` to `PlaylistScreen.Action` in `Sources/Playlists/PlaylistScreen.swift`. That lets the `Actions?` cell read `[revert, saveAsNew]`. It adds no behaviour.

**Case count: 10 became 17.**
- **Old cases:** all 10 survive. The old library genre, unplayed-only and order cases, and the playlist order, rule-added and rule-removed cases, are all covered by the value sets.
- **Value sets:** the rule-adding changes now run on all three screens. A genre rule, a minimum rating and unplayed-only each run everywhere, which adds cases.
- **New rows:** an unread-rule playlist with a changed order, and with every rule removed. The code checks "has rules" before "has an unread rule", so the second gives `[revert]`. No old test covered either.

**Assumptions.**
- The library starts with every song, most recently added first.
- A library "removes every rule" case isn't a row, because the library starts with no rules and it would be a duplicate of "no change".
- The "adds a genre rule" change inserts `rock` into the jazz playlist's genres. That still counts as different from the stored query.

I also ran the `tabletest-format` plugin, and it reported nothing to change.