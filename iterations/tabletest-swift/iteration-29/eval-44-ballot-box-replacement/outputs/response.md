The tests are in `Tests/PollingTests/BallotBoxTests.swift`. They compile and all 4 cases fail with `NotImplemented()`, which is the red state you asked for. The `replaceVote` stub is untouched.

**What the tests cover.** One `@TableTest`, "Replaces a vote only while the poll is open", has four rows. Each row checks the result, Ana's vote afterwards and the whole tally afterwards.

| Scenario | Expected result |
|---|---|
| Open poll, vote not sealed | `replaced`; Ana's vote becomes `no`; tally is `[yes: 1, no: 1]` |
| Poll closed after voting | `refused(pollClosed)`; Ana's vote stays `yes`; tally is `[yes: 2]` |
| Voter never voted | `refused(noVoteToReplace)`; Ana still has no vote; tally is `[yes: 1]` |
| Voter sealed the ballot | `refused(ballotSealed)`; Ana's vote stays `yes`; tally is `[yes: 2]` |

The accepted row changes the vote and the tally. That is what lets the refused rows prove that a refusal changes nothing.

**A change outside the tests.** I added `Codable` to `Replacement` and `Refusal` in `Sources/Polling/BallotBox.swift`. A cell like `refused(pollClosed)` can only be read if the app type is `Codable`. It adds no behaviour, but it is an edit to the source file.

**Assumptions**
- **Refusal order.** Your rules don't say which refusal wins when several apply, for example a closed poll and a sealed ballot. Each row has exactly one reason to refuse, and the table's doc comment says so. If precedence matters, tell me the order and I'll add a table for it.
- **Extra voter.** Bea has already voted `yes` in every row, so the tally has a vote that Ana's replacement must not touch.
- **Ana's starting vote.** She always starts with `yes` and tries to replace it with `no`. Sealing, closing and having no vote are the inputs that vary.

The formatter realigned the table columns.