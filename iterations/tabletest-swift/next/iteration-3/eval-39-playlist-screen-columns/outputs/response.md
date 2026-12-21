I converted `PlaylistScreenTests.swift` to a single `@TableTest` and redesigned the table. `swift test` passes with 11 cases, up from 10.

**Redesign**
- The old rows held two whole `PlaylistScreen` values each, so you had to compare queries to see what the user had done. The table now has two input columns:
  - `Screen` is where the user starts: `library`, `playlist` or `playlist with an unread rule`.
  - `Change` is what the user does: no change, adds a genre, rating or unplayed-only rule, changes the order, or removes every rule.
- Two test-local enums with `String` raw values, `Screen` and `Change`, build the fixture from those words. The test body only arranges, acts and asserts.
- The expectations are `Edited?` and `Actions?`. The fixture goes in the doc comment: the "Late-night jazz" playlist holds jazz, most recently added first.
- Scenario names say which case a row is, for example `Playlist holding an unread rule`, and none repeats an expectation.
- I merged rows that gave the same result into value sets. The two "as saved" rows are now one `Playlist untouched` row with `Screen = {playlist, playlist with an unread rule}`. The library "rock" and "unplayed only" rows are now one `Rule chosen on the library` row over the three kinds of rule.

**App change**
- I added `CaseIterable` to `PlaylistScreen.Action` in `Sources/Playlists/PlaylistScreen.swift`. The table reads cells such as `[revert, saveAsNew]` through it.

**Case count**
- The new library row adds a minimum-rating rule that wasn't covered before. The two "as saved" cases are kept, since the value set expands to them.
- I didn't add rows for an unread-rule playlist with an order change or with every rule removed. The old tests didn't cover them. By `actions` they would give `[revert, saveAsNew]` and `[revert]`, if you want them.

I ran the tabletest formatter on the test file, and it reformatted the table.