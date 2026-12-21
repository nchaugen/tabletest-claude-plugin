`PlaylistScreenTests` is now a single `@TableTest`, and `swift test` passes: 17 cases, none failing.

**One change outside the test file.** I added `CaseIterable` to `PlaylistScreen.Action` in `Sources/Playlists/PlaylistScreen.swift`. Without it, the `Actions?` column can't read the action names (`revert`, `saveAsNew`). It adds no behaviour.

**What changed in the design.** The old rows each held two whole `PlaylistScreen` values, so you had to compare them to see what the user had done. Each row is now a screen plus a change:

- **`Screen`** is `library`, `playlist` or `playlist with an unread rule`. It builds the fixture: an empty library, the "Late-night jazz" playlist, and the same playlist with one unread rule.
- **`Change`** is what the user does: `no change`, `adds a genre rule`, `adds a rating rule`, `limits to unplayed songs`, `changes the order` or `removes every rule`.
- **`Edited?`** and **`Actions?`** are the two things asserted, as before.

The `switch` statements that build the fixture live in the two test-local enums, so the test body only applies the change and asserts.

Rows that gave the same answer are merged with value sets. For example, adding a rule and changing the order give the same actions on an editable playlist, so they share one row.

**Case count: 10 → 17.** Merging the old rows into value sets would lose nothing. Crossing screen with change adds these cases:

- Unchanged library with an unread-rule playlist and an unchanged playlist all in one row (3 cases, 2 of them were old cases).
- Library with a rating rule (new).
- Playlist with a genre rule or unplayed-only (new).
- Unread-rule playlist with a genre rule, unplayed-only or an order change (new).
- Unread-rule playlist with every rule removed (new).

The old library "rock" and "unplayed only" cases, and the old playlist "rule added" and "another order" cases, are all still covered.

**Assumptions.**

- "Removes every rule" is not offered on the library, because it would be the same as no change.
- The scenario names say which situation a row covers, not what it returns (for example `Unread rule would be overwritten`).
- The title is `Offers the actions the rules on screen allow`.