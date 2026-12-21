# Narration — 44

The agent's visible narration, thinking cost and file writes, in order, distilled from
`conversation.jsonl`. Thinking text appears when the run asked the CLI for a summary
(`thinking_display: "summarized"`); the per-block token counts appear either way.

_[~1,455 thinking tokens (173 deltas)]_

> (thinking) I'm sketching out the design for the replacement rule: the outcome depends on the poll's state, whether the voter already has a vote, and whether the ballot is sealed. The outputs are whether a replacement happens, what the vote looks like afterward, and what the tally becomes. I'm also weighing how the refusal cases combine, since refusing when the poll is closed, the voter has no vote, or the ballot is sealed reads as a conjunction of separate conditions, which suggests one table per condition.
> 
> I'm weighing whether to add Codable to the Replacement type so the table can decode it, since its refused case carries a Refusal value. Refusal already has string raw values and so is already Codable, which leaves only the one conformance to settle before I check how the mutating replace call fits in.
> 
> I'm working out the replacement table's columns now: poll state, whether the voter already has a vote, ballot state, and the chosen replacement, with outputs for the outcome, the vote afterward, and the tally. I'm planning to leave out a second voter, so the tally comes from the single voter, and I'll note that in the doc comment.
> 
> I'm settling on a test-local enum for the voter's current standing, with a no-vote case alongside yes and no, since an optional choice is awkward to put in the table.
> 
> I'm working through the replacement rows now: an open poll with an unsealed ballot where a yes vote gets replaced by no, and a case where the replacement matches the current choice. Next I'm checking the closed-poll and no-vote refusals, and I'll keep the tally for the single voter.
> 
> I'm now checking the refusal rows: the replacement choice doesn't change the refusal, so I'll vary it across yes and no, including the case where there's no existing vote. Then I'll settle how the tally is expected to look in those rows.
> 
> I'm settling on how the tally and vote-state columns should be labeled and what error the replace call throws, and I'm noting that the stub throwing NotImplemented means these tests will fail until the rule is written. I'm also naming the scenarios so they describe the situation rather than repeating the expected outcome.
> 
> I'm settling on descriptive names for the scenarios that capture each situation without restating the outcome, and I'll add Codable to the Replacement type so the table can decode it.

**Edit /private/var/folders/fz/zxx_qbvj49gbql83cc5l47pr0000gn/T/eval-next-1797834739831/eval-44-work/Sources/Polling/BallotBox.swift (edit)**

**Write /private/var/folders/fz/zxx_qbvj49gbql83cc5l47pr0000gn/T/eval-next-1797834739831/eval-44-work/Tests/PollingTests/BallotBoxTests.swift (82 lines)**

Refusal needs Codable too (it has String raw values, but Codable must be declared).

**Edit /private/var/folders/fz/zxx_qbvj49gbql83cc5l47pr0000gn/T/eval-next-1797834739831/eval-44-work/Sources/Polling/BallotBox.swift (edit)**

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

