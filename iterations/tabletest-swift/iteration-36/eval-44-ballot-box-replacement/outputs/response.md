The tests are written in `Tests/PollingTests/BallotBoxTests.swift`. They compile with `swift build --build-tests`. All 4 cases fail under `swift test`, because `replaceVote` still throws `NotImplemented`. I haven't seen them pass, so I don't know yet that the expectations are right.

**Design.** The three rules go into one `@TableTest`, `replacesAVoteOnlyWhileTheVoterMayChangeIt`. Every row checks the same three results: the replacement result, the voter's vote afterwards and the tally afterwards. So a refusal row shows that the vote and tally are unchanged. Each refusal row asks to change a `yes` vote to `no`, which would move the tally if it went through.

| Row | Poll | Ballot | Result |
|---|---|---|---|
| Change of mind during voting | open | unsealed | `replaced`, tally `[no: 2]` |
| Change attempted after deadline | closed | unsealed | `refused(pollClosed)`, tally `[yes: 1, no: 1]` |
| Voter who skipped the poll | open | unsealed, no vote | `refused(noVoteToReplace)`, tally `[no: 1]` |
| Voter who finalised their ballot | open | sealed | `refused(ballotSealed)`, tally `[yes: 1, no: 1]` |

**Fixture.** A second voter, bea, has voted `no` so the tally has something to protect. The fixture is also described in the table's doc comment.

**Assumptions**
- The rules don't say which refusal wins when several apply at once, for example a closed poll with a sealed ballot. Each row has exactly one reason to refuse. I noted this as an open question in the doc comment, and the tests don't pin an order.
- Replacing a vote with the same choice is not tested.

**Changes outside the test file**
- I added `Codable` to `Replacement` and `Refusal` in `Sources/Polling/BallotBox.swift`. That lets a table cell read `refused(pollClosed)` directly. It adds no behaviour, and the stub is still unimplemented.
- I left `Package.swift` alone. It asks for TableTest `from: "0.3.0"` and resolves to 0.3.0, but the skill's guidance says 0.5.0 is the lowest release it needs. Everything built and ran on 0.3.0.
- The `tabletest-format` command reformatted my table's alignment.