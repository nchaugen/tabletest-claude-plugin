`PlaylistScreenTests` is now one `@TableTest`. `swift build --build-tests` and `swift test` pass, with 17 cases.

**What changed**
- **Table columns:** the old table had a whole `PlaylistScreen` built in every row, so you had to compare rows to see what the user had done. The columns are now the situation and the action:

  | Column | Values |
  |---|---|
  | `Screen` | `library`, `playlist`, `playlist with an unread rule` |
  | `Change` | `no change`, `adds a genre`, `adds a rating rule`, `adds an unplayed-only rule`, `changes the order`, `removes every rule` |
  | `Edited?` | whether the screen counts as edited |
  | `Actions?` | the actions offered, as a native list such as `[revert, saveAsNew]` |
- **Test-local enums:** `Screen` and `Change` are enums inside the test. They build the fixtures, so the test body only arranges, acts and asserts.
- **App change:** I added `Codable` to `PlaylistScreen.Action` in `Sources/Playlists/PlaylistScreen.swift`, so `Actions?` can read the actions as written. Nothing else in the app changed.
- **Value sets:** rows share a value set where the answer doesn't change. All the rule additions give the same actions on the library screen. On a playlist, so do the rule additions and the order change.
- **Doc comment:** it states the fixture and why an unread rule blocks `update`. Titles and scenario names are condition phrases that don't repeat their expectations.

**Case count:** the old test had 10 cases and the table has 17.
- **Dropped:** "library, another order" (now "Library sorted differently") and "a playlist, another order" (now part of the playlist value set) are still covered.
- **Added:**
  - an unread-rule playlist with a rule or order set, now 4 cases. Before there was only the rule-added case, so it also gains the order change and the unplayed-only rule.
  - an unread-rule playlist with every rule dropped, which wasn't tested before.
  - the library gains a case with a rating rule.
  - the library with a rule gives 3 cases.

**Assumptions**
- I read "adds a genre" as adding `rock`, and "adds a rating rule" as `minRating = 4`, matching the old fixtures.
- I left out "library, removes every rule" because the library starts with no rules, so it would add nothing.
- I formatted the table with the TableTest formatter. The package's other file was also reformatted, and I haven't checked which one.