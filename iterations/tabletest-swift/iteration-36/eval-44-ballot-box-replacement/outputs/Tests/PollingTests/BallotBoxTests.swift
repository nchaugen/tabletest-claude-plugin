import TableTest
import Testing
@testable import Polling

struct BallotBoxTests {
    /// The state of the poll when the replacement is requested.
    enum Poll: String {
        case open
        case closed

        func apply(to box: inout BallotBox) {
            if self == .closed { box.close() }
        }
    }

    /// Whether the voter has sealed their ballot.
    enum Ballot: String {
        case unsealed
        case sealed

        func apply(to box: inout BallotBox, for voter: String) {
            if self == .sealed { box.seal(for: voter) }
        }
    }

    /// Fixture: the voters are ana, who asks to replace her vote, and bea, who has voted no and
    /// whose ballot is unsealed. Ana's ballot is unsealed unless the row says otherwise. A blank
    /// `Vote Before` means ana has no vote in the box. A refusal is checked for the vote and the
    /// tally it leaves, so the rows state that a refused replacement changes nothing.
    ///
    /// Open question: the rules do not say which refusal wins when several apply at once, so each
    /// row has at most one reason to refuse.
    @TableTest("""
        Scenario                         | Poll   | Vote Before | Ballot   | Replacement Choice | Replacement?             | Vote After? | Tally After?
        Change of mind during voting     | open   | yes         | unsealed | no                 | replaced                 | no          | [no: 2]
        Change attempted after deadline  | closed | yes         | unsealed | no                 | refused(pollClosed)      | yes         | [yes: 1, no: 1]
        Voter who skipped the poll       | open   |             | unsealed | no                 | refused(noVoteToReplace) |             | [no: 1]
        Voter who finalised their ballot | open   | yes         | sealed   | no                 | refused(ballotSealed)    | yes         | [yes: 1, no: 1]
        """)
    func replacesAVoteOnlyWhileTheVoterMayChangeIt(
        poll: Poll,
        voteBefore: Choice?,
        ballot: Ballot,
        replacementChoice: Choice,
        replacement: Replacement,
        voteAfter: Choice?,
        tallyAfter: [Choice: Int]
    ) throws {
        var box = BallotBox()
        box.cast(.no, for: "bea")
        voteBefore.cast(into: &box, for: "ana")
        ballot.apply(to: &box, for: "ana")
        poll.apply(to: &box)

        #expect(try box.replaceVote(replacementChoice, for: "ana") == replacement)
        #expect(box.vote(of: "ana") == voteAfter)
        #expect(box.tally == tallyAfter)
    }
}

extension Optional where Wrapped == Choice {
    func cast(into box: inout BallotBox, for voter: String) {
        if let choice = self { box.cast(choice, for: voter) }
    }
}
