I converted `PlaylistScreenTests.swift` to two `@TableTest` functions. `swift test` passes, and each function runs 8 cases.

**What the old table got wrong:** every row held two whole `PlaylistScreen` values, so you had to compare them to see what the user had changed. Library and playlist screens followed different rules, but they shared one table.

**New design**
- **Library table** (`offersToSaveTheLibraryRulesAsAPlaylist`):
  - Its columns are `Genres`, `Minimum Rating`, `Unplayed Only` and `Sort Order`.
  - `Actions?` is the expected result.
  - `Sort Order` is a value set on every row, so the table now says the order never matters.
- **Playlist table** (`offersTheActionsAnEditedPlaylistAllows`):
  - Its columns are `Unread Rules` (the starting situation) and `Edit` (what the user does).
  - `Edited?` and `Actions?` are the expected results.
  - `Edit` is a test-local enum with raw values such as `adds a minimum rating`. It builds the changed query, so the test function has no branches.
  - The fixture (the "Late-night jazz" playlist) is described in the doc comment.

**Change outside the test:** I added `CaseIterable` to `PlaylistScreen.Action` in `Sources/Playlists/PlaylistScreen.swift`, so the `Actions?` cells can read `[revert, saveAsNew]`. It adds no behaviour.

**Case count:** the old test had 10 cases and the new tests have 16. Every old case is still covered, and the extra ones are deliberate.
- The library rows now run with both sort orders. That adds 4 cases, including "rules with a different order". The old table had a "no rules, other order" case but no "rule, other order".
- The library table has a new "Narrowed by rating" row. Before, only the genre and unplayed rules were tested.
- The playlist table crosses edit with unread rules, which adds "re-sorted, a rule unread" and "emptied of rules, a rule unread". It also adds "left as saved" with `Unread Rules` = 1, which merges two old rows into one value-set row.

**Assumptions**
- I read "Edited?" as part of the rule, so the old `isEdited` assertion stays. In the library table `isEdited` is asserted to be false and has no column.
- I picked the scenario names myself, for example "Narrowed, a rule unread", so they describe the situation and not the outcome.