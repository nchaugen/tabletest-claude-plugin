`PlaylistScreenTests` is now one `@TableTest`, and `swift test` passes with 10 cases, the same count as before. The 10 `@Test(arguments:)` cases came from 10 whole-screen tuples. The table now has 8 rows, and two of them use value sets that expand to 2 cases each.

**Table design**
- The old rows each held two whole screens, so you had to compare them to see what differed. The inputs are now the situation, `Opened From`, and the user's action, `Change`. The outputs are `Edited?` and `Actions?`.
- `OpenedFrom` and `Change` are test-local enums with `String` raw values. Their `switch` code builds the fixture, so the test body only arranges, acts and asserts.
- The doc comment states the fixture: the library starts with no rules, and "Late-night jazz" holds jazz, most recently added first.
- Rows that gave the same result are now one row with a value set:
  - Library: adding a rating rule and limiting to unplayed songs both offer `saveAsPlaylist`.
  - Playlist: adding a rating rule and changing the order both give `[revert, saveAsNew, update]`.

**Changes beyond the test file**
- I added `CaseIterable` to `PlaylistScreen.Action` in `Sources/Playlists/PlaylistScreen.swift`. The table needs it to read `[revert, saveAsNew]` as a list of actions. It is synthesised and changes no behaviour.
- The library's old "rock genre" case is now "adds a rating rule", and its old "unplayed only" case is "limits to unplayed songs". The rating rule is applied to the library and the playlist alike. Rock is no longer used, but the genre rule is still covered through the jazz playlist.
- I ran the TableTest formatter, which realigned the table columns.

**Coverage gap I left alone:** no row covers a playlist with an unread rule that has every rule removed. The code checks "has rules" before the unread check, so that case should give `[revert]`, but nothing tests it. The original didn't test it either, and adding it would change what you asked for.