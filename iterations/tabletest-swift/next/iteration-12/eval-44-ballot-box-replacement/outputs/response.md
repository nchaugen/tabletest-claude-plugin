I wrote the tests in `Tests/PollingTests/BallotBoxTests.swift`. They compile, and all 6 rows fail because `replaceVote` throws `NotImplemented`. That is the failure you wanted. I didn't touch the stub's body.

**The table** is one `@TableTest`. Each row sets up a poll state, Ann's vote (blank means none) and her ballot state. It then calls `replaceVote` and checks three things: the result, Ann's vote afterwards, and the tally afterwards. Ben's yes vote is in every fixture so the tally means something.

| Row | Expected result |
|---|---|
| Open poll, yes → no | `replaced`, tally `[yes: 1, no: 1]` |
| Open poll, no → yes | `replaced`, tally `[yes: 2]` |
| Open poll, same choice again | `replaced`, nothing changes |
| Poll closed | `refused(pollClosed)`, vote and tally unchanged |
| Ann has no vote | `refused(noVoteToReplace)`, vote still absent, tally unchanged |
| Ann's ballot sealed | `refused(ballotSealed)`, vote and tally unchanged |

**One change outside the test file:** I added `Codable` to `Refusal` and `Replacement` in `BallotBox.swift`. The table needs it to write `refused(pollClosed)` as a single cell. The conformance is synthesized and adds no behavior.

**Assumptions, also in the function's doc comment:**
- Replacing a vote with the same choice counts as `replaced` and changes nothing.
- Each refusal row triggers exactly one refusal condition. The rules don't say which refusal wins when several apply, so no row combines them.