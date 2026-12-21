I converted `PlaylistScreenTests.swift` to two `@TableTest` tables. `swift test` passes, with 8 cases in each table.

**What changed**
- **Two tables, not one.** The old array mixed two rules. The library table is about which rules choose the songs. The playlist table is about what the user did to a saved playlist. Splitting them removes the unreadable inline `SongQuery(...)` constructions.
- **Library table, `offersToSaveALibraryViewThatHasRules`.** Columns are Genres, Minimum Rating, Unplayed Only and Order, then `Edited?` and `Actions?`. Order is the value set `{recentlyAdded, artist}`, so each row states that the order doesn't matter.
- **Playlist table, `offersEditActionsForAnOpenPlaylist`.**
  - `Unread Rules` (0 or 1) and `Change` (no change, adds a rule, changes the order, removes every rule) are now columns. Before, you had to compare two whole queries to see what the user had done.
  - `Change` is a test-local enum with raw values. It builds the edited query from the fixture playlist, so the test body has no branches. The fixture is described in the doc comment.
  - Rows that gave the same expectation are merged with value sets. "Rule added" and "another order" are one row. "Every rule removed" and "no change" each cover both unread-rule counts.
- **Scenario names** describe the situation, not the outcome.

**Change to app code**
- I added `CaseIterable` to `PlaylistScreen.Action` in `Sources/Playlists/PlaylistScreen.swift`, so a cell can read `[revert, saveAsNew]`. It adds no behaviour. The alternative was a hand-written conversion in the test.

**Case-count changes**
- The old test had 10 cases and the new tests have 16.
- Every old case is still covered.
- Four cases are new because of the value sets:
  - The library rows now run with both orders. That covers a rule with `artist` order, which wasn't tested before.
  - The "removes every rule" row now runs with an unread rule, which also wasn't tested before.
- One row is new: a library view chosen by minimum rating only. Without it, the Minimum Rating column would be blank in every row, and nothing tested that `hasRules` reads that rule.

**Assumptions**
- I kept `Edited?` in the library table, where it is false in every row. That keeps the old check that the library is never edited.

I also ran the table formatter, which realigned the columns.