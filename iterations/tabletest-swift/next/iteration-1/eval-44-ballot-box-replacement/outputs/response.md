I wrote the tests in `Tests/PollingTests/BallotBoxTests.swift`. They compile, and all 8 cases fail with `NotImplemented()`, as expected. `replaceVote` is still the unimplemented stub.

**Tests**
- **`replacesAVoteOnlyWhileTheVoterMayChangeIt`** has 5 rows. Each row sets the poll (open or closed), the vote on file, the ballot (sealed or unsealed) and the replacement vote. It checks the replacement result, the voter's vote afterwards, and the tally afterwards.
  - Two rows are accepted: changing the answer, and resubmitting the same answer.
  - Three rows are refused: poll closed, no vote in the box, and sealed ballot. Each refused row uses a replacement different from the vote on file, so a refusal that changed anything would show up in the vote or tally check.
  - The test has one voter ("ana"), so the tally is her vote alone.
- **`namesTheFirstRefusalThatApplies`** has 3 rows covering a refusal with more than one reason: closed with a sealed ballot, closed with no vote, and sealed with no vote.

**Assumptions to check**
- **Refusal order.** Your rules don't say which refusal wins when several apply. I assumed `pollClosed`, then `noVoteToReplace`, then `ballotSealed`. This is only in the second test, so you can change or drop it without touching the first.
- **Sealing without a vote.** I treated a voter with no vote as still able to have a sealed ballot, since `seal(for:)` doesn't check for a vote.

**Change to `Sources/Polling/BallotBox.swift`:** I added `Codable` to `Replacement` and `Refusal`. This is conformance only, with no logic. It lets a table cell read `refused(pollClosed)`, as the TableTest guidance recommends.

I also ran the TableTest formatter, which reformatted one file. I didn't check which one.