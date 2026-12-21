I converted `PlaylistScreenTests` to one `@TableTest` and redesigned its columns. `swift test` passes with 18 cases from 10 rows.

**Table design**
- The old rows each held a whole screen (`open:`) plus an `edited` flag. The reader had to compare two queries to see what the user had done.
- The columns are now the situation and the action. `Opened` is `library`, `playlist` or `playlist with an unread rule`. `Change` is what the user does: `no change`, `adds a genre rule`, `adds a minimum rating`, `limits to unplayed songs`, `changes the order` or `removes every rule`.
- The expectations are `Edited?` and `Actions?`.
- Two test-local enums, `Opened` and `Change`, build the screen from those words. The test body only arranges, acts and asserts.
- A doc comment states the fixture and the rules: the library is never edited, a playlist needs a rule, and an unread rule blocks "update".
- Rows that give the same result use value sets. The three "add a rule" kinds are one cell, and so are the library's no-op changes.
- Scenario names describe the situation rather than repeat the cells.

**Changes outside the test**
- I added `Codable` to `PlaylistScreen.Action` in `Sources/Playlists/PlaylistScreen.swift`. The `Actions?` cells like `[revert, saveAsNew]` need it to convert. It is synthesised, so it adds no behaviour.

**How the case count changed**
- No old case is lost. The old tests had 10 cases and the new table has 18.
- Two new rows come from crossing the columns: unread-rule playlist with another order, and unread-rule playlist with every rule removed.
- Value sets add the rest. They expand "a rule was added" into three kinds, and the old tests only had a genre rule and an unplayed-only rule in the library and a minimum rating in playlists. The no-op changes on the library are also covered.

**Assumptions**
- `adds a genre rule` adds `rock` to the existing genres.
- `adds a minimum rating` sets a rating of 4.
- The library starts with no rules, so `removes every rule` and `changes the order` leave it with nothing to save.
- I used a single table because every row checks the same rule: which actions the screen offers.