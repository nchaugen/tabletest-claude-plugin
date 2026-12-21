I converted `PlaylistScreenTests` to a single `@TableTest`. It builds, and all 11 cases pass under `swift test`.

**Table redesign**
- The old tables held two whole `PlaylistScreen` values per row, so you had to compare them to see what changed. The table now has columns for what decides the result:
  - **Opened From** is where the screen starts: `the library`, `a playlist`, or `a playlist with an unread rule`.
  - **Change** is what the user does: `no change`, `adds a genre rule`, `adds a rating rule`, `restricts to unplayed songs`, `changes the order` or `removes every rule`.
  - **Edited?** and **Actions?** are the outputs. `Actions?` is a native list such as `[revert, saveAsNew, update]`.
- `Opening` and `Change` are test-local enums with `String` raw values. They build the fixture, so the test body is only arrange, act and assert.
- A doc comment records the fixture: the library starts with no rule, "Late-night jazz" is jazz sorted by most recently added, and a rating rule means a minimum rating of 4.
- The scenario names say which case the row is, such as "Playlist left without a rule", and don't repeat the outputs.

**Change to app code:** I added `CaseIterable` to `PlaylistScreen.Action`. A cell can't read the cases `[revert, saveAsNew]` without it, and the synthesised conformance adds no behaviour.

**Cases**
- The old test had 10 cases and the new one has 11.
- The library's rock-genre rule and its unplayed-only rule are now one row with a value set. That row also covers a rating rule, which adds one case.
- The playlist "a rule added" case still uses the rating rule. The old rock rule in the library case is now the generic "adds a genre rule", which is the same behaviour.

**Assumptions**
- I dropped the old "playlist with an unread rule, another order" and "unread rule, every rule removed" possibilities. They were never in the old test either, so no existing case is lost.
- I left out the library "removes every rule" combination. The library starts with no rules, so it would be a no-change row.