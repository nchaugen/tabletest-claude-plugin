I converted `PlaylistScreenTests.swift` to a single `@TableTest`. `swift build --build-tests` and `swift test` both pass: 17 cases from 8 rows.

**One change outside the test file:** I added `CaseIterable` to `PlaylistScreen.Action` in `Sources/Playlists/PlaylistScreen.swift`. That lets the `Actions?` column read `[revert, saveAsNew]` directly. The conformance is synthesised, so it adds no behaviour.

**Redesign.** The old rows each held a whole `PlaylistScreen`, so you had to compare the queries to see what the user had changed. The new table has two input columns that say it in words:
- **`Screen`** is `library`, `playlist` or `playlist with an unread rule`.
- **`Change`** is `no change`, `adds a genre rule`, `adds a rating rule`, `adds an unplayed-only rule`, `changes the order` or `removes every rule`.

Two small test-local enums, `Screen` and `Change`, build the fixture from those words, so the test body only arranges, acts and asserts. `Edited?` and `Actions?` are both expectation columns. The jazz playlist fixture is described in the doc comment.

Value sets collapse changes that give the same result, which also states that the kind of rule added doesn't change the actions. For example, the playlist row with all four "set" changes expands to four cases.

**Cases.** The 10 old cases are all still covered, but the count rises from 10 to 17 for these reasons:
- The library "adds a rule" case now runs for a genre, a rating and an unplayed-only rule.
- A playlist with an unread rule now also runs for the genre, unplayed-only and order changes.
- A playlist with an unread rule now also runs the "removes every rule" case, which gives `[revert]`.
- The old library "rock" case still exists, but the playlist's added rule is now a rating rule and a genre rule. The old case added a minimum rating of 4.

**Assumptions:**
- I left out "library, removes every rule", because the library has no rules to remove.
- The library's "changes the order" case sits in the same row as "no change", since both give no edit and no actions.