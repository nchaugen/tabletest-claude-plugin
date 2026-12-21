import TableTest
import Testing
@testable import Polling

struct BallotBoxTests {
    enum Poll: String {
        case open
        case closed

        func apply(to box: inout BallotBox) {
            if self == .closed { box.close() }
        }
    }

    enum Ballot: String {
        case unsealed
        case sealed

        func apply(to box: inout BallotBox, for voter: String) {
            if self == .sealed { box.seal(for: voter) }
        }
    }

    static let voter = "ana"

    /// Fixture: another voter, ben, has voted no and is not touched by the replacement.
    /// A blank Vote Before means the voter has no vote in the box.
    /// Open question: when several refusal reasons apply at once the spec does not say which wins,
    /// so every refusal row has exactly one reason.
    @TableTest("""
        Scenario                           | Poll   | Ballot   | Vote Before | New Choice  | Replacement?               | Vote After? | Tally After?
        Change of mind during voting       | open   | unsealed | yes         | no          | replaced                   | no          | [no: 2]
        Voting ended since the vote        | closed | unsealed | yes         | {yes, no}   | refused(pollClosed)        | yes         | [yes: 1, no: 1]
        Voter absent from the box          | open   | unsealed |             | {yes, no}   | refused(noVoteToReplace)   |             | [no: 1]
        Vote locked in by the voter        | open   | sealed   | yes         | {yes, no}   | refused(ballotSealed)      | yes         | [yes: 1, no: 1]
        """)
    func replacesAVoteOnlyWhileVotingIsOpenAndTheVoteIsNotLockedIn(
        poll: Poll, ballot: Ballot, voteBefore: Choice?, newChoice: Choice,
        replacement: Replacement, voteAfter: Choice?, tallyAfter: [Choice: Int]
    ) throws {
        var box = BallotBox()
        box.cast(.no, for: "ben")
        voteBefore.cast(into: &box, for: Self.voter)
        ballot.apply(to: &box, for: Self.voter)
        poll.apply(to: &box)

        #expect(try box.replaceVote(newChoice, for: Self.voter) == replacement)
        #expect(box.vote(of: Self.voter) == voteAfter)
        #expect(box.tally == tallyAfter)
    }
}

extension Optional where Wrapped == Choice {
    func cast(into box: inout BallotBox, for voter: String) {
        if let choice = self { box.cast(choice, for: voter) }
    }
}
