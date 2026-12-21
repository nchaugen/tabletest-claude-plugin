`PlaylistScreenTests` is now one `@TableTest` with 8 rows. It builds and passes: 17 cases, up from 10.

**Redesign.** The old tuples held whole `PlaylistScreen` values, so you had to compare two queries to see what the user had done. The inputs are now:
- **`Screen`:** `library`, `playlist`, or `playlist with an unread rule`. A test-local enum builds each one from the "Late-night jazz" fixture.
- **`Change`:** the user's edit, such as `adds a rating rule`, `changes the order` or `removes every rule`. A second test-local enum applies it to the fixture's query.

`Edited?` and `Actions?` are the two outputs.

Rules that don't change the result are value sets inside one row. For example, adding any kind of rule gives the same actions on a playlist, so one row covers all three. I kept the fixture note, the unread-rule explanation and the `update` rule in the doc comment.

**One change outside the test.** I added `CaseIterable` to `PlaylistScreen.Action` in `Sources/Playlists/PlaylistScreen.swift`. That lets cells like `[revert, saveAsNew]` convert from case names. It adds no behaviour.

**Why the case count went up.** The old tests each covered one rule kind or one edit. The value sets now cross every edit with every screen. Here is what that adds:
- A rating rule and an unplayed-only rule on the library.
- A genre rule on a playlist, which becomes `{jazz, rock}`.
- An unplayed-only rule on a playlist.
- An order change and an unplayed-only rule on a playlist with an unread rule.
- Removing every rule on a playlist with an unread rule. This one is a real check: the rule that returns only `revert` for a query with no rules must beat the unread-rule rule.

**Assumptions:**
- A library "adds a genre rule" now means starting from an empty library and adding rock, instead of opening a library that already has rock.
- I left out "removes every rule" for the library, since it starts with no rules and there is nothing to remove.
- The scenario names describe the situation, not the outcome.