`PlaylistScreenTests.swift` now uses `@TableTest`, and `swift build --build-tests` and `swift test` both pass. That's 3 tables and 20 cases, compared with 10 cases before.

I made one change outside the test file. I added `Codable` to `PlaylistScreen.Action` in `Sources/Playlists/PlaylistScreen.swift`. The synthesized conformance changes no behavior. It lets the `Actions?` cells read `[revert, saveAsNew]` directly.

**The old table.** Each row held two whole screens. You had to compare their queries to see what the user had done, and the scenario name was the only place that said so. The new tables use the situation and the user's action as columns.

**The three tables:**
1. **`offersToSaveTheLibraryRulesAsAPlaylist`** has the columns Genres, Minimum Rating, Unplayed Only, Order and `Actions?`. The sort order doesn't change the result, so each row sets it to `{recentlyAdded, artist}`. That covers both old "another order" and "rule" cases.
2. **`offersTheActionsAnEditedPlaylistCanTake`** has Playlist (`all rules read` or `an unread rule`), Change, `Edited?` and `Actions?`. Two test-local enums with `String` raw values build the fixtures, so the test body has no branches. The change is one of `no change`, `adds a rule`, `changes the order` or `removes every rule`. Adding a rule and changing the order give the same result, so they share a value-set row. The "Late-night jazz" fixture now sits in this table's doc comment instead of the suite's.
3. **`neverMarksTheLibraryAsEdited`** keeps the old `isEdited == false` check for the library. The library never varies `Edited?`, so it doesn't belong as a constant column in table 1.

**Case count changes:**
- I added a "Minimum rating rule" row to table 1. `SmartRules.hasRules` reads three conditions (genres, minimum rating, unplayed-only), and the old tests never covered minimum rating alone.
- Value sets turn the old order and playlist variants into extra cases within a row. The "unread rule" playlist is now also crossed with "order changed" and "every rule removed". The old tests only had it with "rule added" and "as saved".

**Assumptions:**
- I assumed `isEdited` and `actions` belong together for playlists, so `Edited?` sits beside `Actions?` in table 2.
- `Package.swift` still says `from: "0.3.0"`. The skill says 0.5.0 is the lowest release its guidance needs. The build and tests pass with what resolves now, so I left it alone.

The `tabletest-format` plugin also reformatted one file when I ran it. Only the alignment of the test file's tables changed.