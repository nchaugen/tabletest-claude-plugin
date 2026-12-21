I wrote the tests in `Tests/PollingTests/BallotBoxTests.swift`. They compile, and all 7 cases fail with `NotImplemented()`, which is the stub throwing. No row fails on a table or conversion error.

The `@TableTest` has four rows. Two rows use a `{yes, no}` value set for the new choice, so they expand to 7 cases. Each row sets the poll, the ballot, the voter's vote before and the new choice. It checks three things: the returned `Replacement`, `vote(of:)` afterwards, and the whole `tally`.

| Scenario | Expected result |
|---|---|
| Open poll, unsealed ballot, voter has a vote | `replaced`, the new vote is stored and the tally moves |
| Poll closed | `refused(pollClosed)` |
| Voter has no vote | `refused(noVoteToReplace)` |
| Ballot sealed | `refused(ballotSealed)` |

In the three refusal rows the vote and tally are the same as before the call. A second voter, `ben`, has voted `no` in every row, so the tally check covers other people's votes too.

**Assumptions**
- **Refusals aren't errors.** The stub returns `.refused(...)` as a normal result and keeps `throws` only for failures. If you meant refusals to be thrown, the expectation column needs to change.
- **Precedence is untested.** The rules don't say which refusal wins when several apply, such as a closed poll with a sealed ballot. Each refusal row has exactly one cause, and the doc comment notes this as an open question.
- **Same-choice replacement is untested.** Replacing a vote with the same choice isn't covered.

**Change outside the test file**
- **Added `Codable`.** I added `Codable` to `Refusal` and `Replacement` in `Sources/Polling/BallotBox.swift`, so table cells like `refused(pollClosed)` can convert. It adds no logic, and `replaceVote` is still unimplemented.

I didn't run `swift package tabletest-format`, so the table is aligned by hand.