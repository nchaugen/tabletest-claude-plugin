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
        case noVote = "no vote"
        case yesVote = "yes vote"
        case sealedYesVote = "sealed yes vote"

        func apply(to box: inout BallotBox, voter: String) {
            switch self {
            case .noVote: break
            case .yesVote: box.cast(.yes, for: voter)
            case .sealedYesVote:
                box.cast(.yes, for: voter)
                box.seal(for: voter)
            }
        }
    }

    /// Fixture: Ana is the voter replacing her vote; Bea has also voted yes, with her ballot
    /// unsealed, so the tally holds a vote that no replacement of Ana's may touch.
    ///
    /// Assumption: the rules do not say which refusal wins when several apply at once (for
    /// example a closed poll and a sealed ballot), so each row has at most one reason to refuse.
    @TableTest("Replaces a vote only while the poll is open", table: """
        Scenario                   | Poll   | Ana's Ballot    | Replacement Vote | Replacement?             | Ana's Vote After? | Tally After?
        Open poll, vote not sealed | open   | yes vote        | no               | replaced                 | no                | [yes: 1, no: 1]
        Poll closed after voting   | closed | yes vote        | no               | refused(pollClosed)      | yes               | [yes: 2]
        Voter never voted          | open   | no vote         | no               | refused(noVoteToReplace) |                   | [yes: 1]
        Voter sealed the ballot    | open   | sealed yes vote | no               | refused(ballotSealed)    | yes               | [yes: 2]
        """)
    func replacesAVoteOnlyWhileThePollIsOpen(
        poll: Poll, ballot: Ballot, replacementVote: Choice,
        replacement: Replacement, voteAfter: Choice?, tallyAfter: [Choice: Int]
    ) throws {
        var box = BallotBox()
        box.cast(.yes, for: "bea")
        ballot.apply(to: &box, voter: "ana")
        poll.apply(to: &box)

        let result = try box.replaceVote(replacementVote, for: "ana")

        #expect(result == replacement)
        #expect(box.vote(of: "ana") == voteAfter)
        #expect(box.tally == tallyAfter)
    }
}
