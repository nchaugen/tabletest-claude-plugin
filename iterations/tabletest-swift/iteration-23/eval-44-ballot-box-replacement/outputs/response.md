I wrote the tests in `Tests/PollingTests/BallotBoxTests.swift`, and they compile. `swift test` runs 8 cases and all 8 fail with `NotImplemented()`, as intended. `replaceVote` is still the unimplemented stub.

**The table.** It is one `@TableTest`, `decidesWhetherAVoteCanBeReplaced`, with five rows:

| Row | Poll | Voter standing | Ballot | Expected outcome | Vote and tally after |
|---|---|---|---|---|---|
| Open poll, changed mind | open | voted yes | unsealed | `replaced` | vote is `no`, tally `[no: 1]` |
| Answer repeated | open | voted yes | unsealed | `replaced` | vote and tally unchanged (`yes`, `[yes: 1]`) |
| Voter arrives after the end | closed | voted yes | unsealed | `refused(pollClosed)` | unchanged |
| Voter never voted | open | no vote | unsealed | `refused(noVoteToReplace)` | no vote, tally `[:]` |
| Voter finalised their answer | open | voted yes | sealed | `refused(ballotSealed)` | unchanged |

- **No-change check:** each row asserts the returned outcome, the voter's vote and the whole tally. The "changes nothing" rule is therefore checked on every refusal row.
- **Replacement answer:** the three refusal rows carry both `yes` and `no` as the replacement answer, so each expands to two cases. That is why 5 rows give 8 cases. It shows a refusal doesn't depend on the answer.

**Edit to the source.** I added `Codable` to `Refusal` and `Replacement` in `Sources/Polling/BallotBox.swift`. It is synthesised, so it adds no behaviour. It lets the table cells read `refused(pollClosed)` directly. The stub is unchanged.

**Assumptions:**
- **Refusal precedence:** the rules don't say which refusal wins when several apply at once, such as a sealed ballot in a closed poll. No row combines them, and the doc comment says so. Once you decide the order, add rows for it.
- **Same answer:** replacing a vote with the same answer counts as `replaced`.
- **One voter:** the fixture has one voter, "Ida". There is no second voter to show that other votes survive a replacement.