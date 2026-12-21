# Narration — 44

The agent's visible narration, thinking cost and file writes, in order, distilled from
`conversation.jsonl`. Thinking text appears when the run asked the CLI for a summary
(`thinking_display: "summarized"`); the per-block token counts appear either way.

_[~1,950 thinking tokens (273 deltas)]_

> (thinking) I'm settling on the design: replaceVote throws, and refusals come back as a Replacement `.refused` case, so the result column should store the outcome. Replacement is Equatable but not Codable, and I'm weighing whether to make it Codable, which would also depend on how Refusal's string raw values get synthesised.
> 
> I'm leaning toward making Replacement and Refusal Codable so the outcome can be stored, since Refusal's string raw values should make that conformance straightforward. I'll keep the stub unimplemented and just add the conformance. For the table, I'm planning columns for poll state, ballot state, current vote, and replacement choice, with outputs for the replacement, the vote after, and the tally after, using a fixture where another voter has already voted no.
> 
> I'm laying out the test table now: columns for poll state, ballot state, the vote before, the new choice, and then the expected replacement, vote after, and tally after. I'm leaning toward leaving out cases where more than one refusal reason applies at once, since the precedence between them isn't settled, and I'll note that in the doc comment.
> 
> I'm setting the test table up around a fixture where each cell supplies its own state: the poll's open or closed status, the voter's ballot, and the vote before the change. The next step I'm weighing is whether the poll and ballot cells can apply their own setup to the box, so the body doesn't have to branch on the cell values.
> 
> I'm weighing a Ballot column with values for none, open, and sealed, but the vote before the change matters for the tally, so I'm considering whether to keep it as its own column or fold it into the ballot state. Folding it in would mean a set of cases like sealed yes or sealed no, which is awkward to read, so I'm leaning toward a separate Vote Before column that stays blank when there's no vote.
> 
> I'm settling on a Ballot enum with unsealed and sealed cases, and a Vote Before column that stays blank when there's no vote. For the arranging, I'm considering an extension on Optional where Wrapped is Choice, so the cell's value can cast itself into the box without branching in the test body.
> 
> I'm assuming the other voter, ben, has already voted no, so the tally after the change has to include that vote. I'm planning to record the tally as a map from choice to count, and I'm working out the test body: cast ben's vote, then the voter's prior vote, ballot state, and poll state, before calling replaceVote and checking the replacement, the vote after, and the tally.
> 
> I'm working through the table rows now: an open poll with an unsealed yes vote switched to no should replace and leave the tally at two no votes, while a closed poll, a missing prior vote, or a sealed ballot should each refuse the change and leave the vote and tally as they were.
> 
> I'm working out which test cases to include: a refused change should leave the vote and tally as they were, and the new choice can be the same value set for every row. I'm keeping all the scenarios in one table, with column names that don't carry outcome words.
> 
> I'm now picking scenario names for the table rows, and I want them to describe the situation without echoing the outcome words used in the expectations. I'm trying phrasings like a voter changing their mind during voting, or voting ending before the change, and I'm checking each against the refusal cases so the names don't give the answer away.
> 
> I'm deciding how to name the test rows so the descriptions don't give away the outcomes, going with things like a voter absent from the box or a vote locked in by the voter. For the refused case I'm thinking about voting having already ended, and I'll make Replacement and Refusal Codable so the outcome can be stored, then build to check it compiles.

_[~225 thinking tokens (11 deltas)]_

> (thinking) The sed edit didn't work because macOS sed -i needs an empty string after the flag. I'll redo the change using edits instead.

Checking that the 7 failures come from the unimplemented stub (NotImplemented thrown) and not from table conversion errors.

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

