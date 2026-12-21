I converted `PlaylistScreenTests.swift` to `@TableTest`. `swift build --build-tests` and `swift test` pass, with 15 cases for the actions table and 11 for the edited table. The formatter reformatted the file after I wrote it, and the build and test run came after that.

**What changed**
- **Split in two:** The old test asserted `isEdited` and `actions` on every row. Those are two rules, so each now has its own table: "Offers the actions the rules on screen allow" and "Marks a playlist as edited once its query differs from the saved one".
- **Columns:** The old rows held whole `PlaylistScreen` values, so you had to compare queries to see what differed. The tables now use two columns: `Screen` (library, playlist, or playlist with an unread rule) and `Change` (what the user does to the rules). Both are test-local enums with `String` raw values. `Change.applied(to:)` builds the changed screen, so the test body is a single `#expect`.
- **Fixture:** The fixture sits in the doc comments, and the repeated static fixtures are gone.
- **Value sets:** Changes that give the same result share a row. For example, any of the three rule additions on the library gives `[saveAsPlaylist]`.
- **Scenario names:** They name the situation, such as "Playlist left without a rule", not the outcome.

**Change to app code**
I added `CaseIterable` to `PlaylistScreen.Action` in `Sources/Playlists/PlaylistScreen.swift`. The `Actions?` cells like `[revert, saveAsNew]` need it to convert. It adds no behaviour.

**Coverage**
- **Dropped or merged:**
  - The old "library, another order" case and the "no rule" case now share one row, because both give `[]`.
  - The old "library, a rule" and "unplayed only" cases are folded into one row with a value set.
- **New cases:**
  - Library with a minimum-rating rule.
  - Playlist with an added genre rule or an unplayed-only rule.
  - Unread-rule playlist after the order changes.
  - Unread-rule playlist with every rule removed. The result is `[revert]`, which the old test never checked.
  - `isEdited` is now also checked on a playlist with an unread rule. The table shows that the unread rule doesn't change it.
- **Assumption:** The library always opens with no rule and newest songs first, and `Change` applies uniformly to it. Removing every rule from the library is a no-op, so I left that combination out.