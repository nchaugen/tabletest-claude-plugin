import TableTest
import Testing
@testable import Polling

struct BallotBoxTests {
    enum Poll: String {
        case open
        case closed

        func apply(to box: inout BallotBox) {
            switch self {
            case .open: break
            case .closed: box.close()
            }
        }
    }

    /// What the voter has in the box before the replacement is requested.
    enum Standing: String {
        case noVote = "no vote"
        case votedYes = "voted yes"
        case votedNo = "voted no"

        func apply(to box: inout BallotBox, voter: String) {
            switch self {
            case .noVote: break
            case .votedYes: box.cast(.yes, for: voter)
            case .votedNo: box.cast(.no, for: voter)
            }
        }
    }

    enum Ballot: String {
        case unsealed
        case sealed

        func apply(to box: inout BallotBox, voter: String) {
            switch self {
            case .unsealed: break
            case .sealed: box.seal(for: voter)
            }
        }
    }

    /// Fixture: one voter, "Ida", is the only voter in the box.
    ///
    /// A refusal leaves the voter's vote and the tally as they were, whatever answer the
    /// replacement carries, so the refusal rows vary it.
    ///
    /// Assumption: the rules do not say which refusal wins when several apply at once (for
    /// example a sealed ballot in a closed poll), so no row combines them.
    @TableTest("""
        Scenario                      | Poll   | Voter Standing | Ballot   | Replacement Answer | Outcome?                | Vote After? | Tally After?
        Open poll, changed mind       | open   | voted yes      | unsealed | no                 | replaced                | no          | [no: 1]
        Answer repeated               | open   | voted yes      | unsealed | yes                | replaced                | yes         | [yes: 1]
        Voter arrives after the end   | closed | voted yes      | unsealed | {yes, no}          | refused(pollClosed)     | yes         | [yes: 1]
        Voter never voted             | open   | no vote        | unsealed | {yes, no}          | refused(noVoteToReplace) |            | [:]
        Voter finalised their answer  | open   | voted yes      | sealed   | {yes, no}          | refused(ballotSealed)   | yes         | [yes: 1]
        """)
    func decidesWhetherAVoteCanBeReplaced(
        poll: Poll,
        standing: Standing,
        ballot: Ballot,
        replacement: Choice,
        outcome: Replacement,
        voteAfter: Choice?,
        tallyAfter: [Choice: Int]
    ) throws {
        let voter = "Ida"
        var box = BallotBox()
        standing.apply(to: &box, voter: voter)
        ballot.apply(to: &box, voter: voter)
        poll.apply(to: &box)

        let result = try box.replaceVote(replacement, for: voter)

        #expect(result == outcome)
        #expect(box.vote(of: voter) == voteAfter)
        #expect(box.tally == tallyAfter)
    }
}
