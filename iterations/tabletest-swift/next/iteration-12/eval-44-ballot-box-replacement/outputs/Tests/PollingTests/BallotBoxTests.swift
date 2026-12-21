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

    /// Fixture: Ann and Ben are the voters, and Ben has voted yes. Ann is the voter who asks to
    /// replace her vote; a blank Ann's Vote means she has no vote in the box.
    ///
    /// A refused replacement leaves Ann's vote and the tally as they were.
    ///
    /// Assumptions, where the rules are silent:
    /// - Replacing a vote with the same choice is a replacement, and changes nothing.
    /// - Each refusal row meets one refusal condition. Which refusal wins when several apply is
    ///   not specified, so no row combines them.
    @TableTest("""
        Scenario                         | Poll   | Ann's Vote | Ballot   | Replacement Choice | Result?                   | Ann's Vote After? | Tally After?
        Change of mind from yes          | open   | yes        | unsealed | no                 | replaced                  | no                | [yes: 1, no: 1]
        Change of mind from no           | open   | no         | unsealed | yes                | replaced                  | yes               | [yes: 2]
        Same choice repeated             | open   | yes        | unsealed | yes                | replaced                  | yes               | [yes: 2]
        Replacement after the poll ended | closed | yes        | unsealed | no                 | refused(pollClosed)       | yes               | [yes: 2]
        Replacement without a first vote | open   |            | unsealed | no                 | refused(noVoteToReplace)  |                   | [yes: 1]
        Replacement after sealing        | open   | yes        | sealed   | no                 | refused(ballotSealed)     | yes               | [yes: 2]
        """)
    func replacesAVoteOnlyWhereTheBoxAllowsItAndOtherwiseChangesNothing(
        poll: Poll,
        annsVote: Choice?,
        ballot: Ballot,
        replacementChoice: Choice,
        result: Replacement,
        annsVoteAfter: Choice?,
        tallyAfter: [Choice: Int]
    ) throws {
        var box = BallotBox()
        box.cast(.yes, for: "Ben")
        annsVote.cast(into: &box, for: "Ann")
        ballot.apply(to: &box, for: "Ann")
        poll.apply(to: &box)

        #expect(try box.replaceVote(replacementChoice, for: "Ann") == result)
        #expect(box.vote(of: "Ann") == annsVoteAfter)
        #expect(box.tally == tallyAfter)
    }
}

extension Optional where Wrapped == Choice {
    func cast(into box: inout BallotBox, for voter: String) {
        if let choice = self { box.cast(choice, for: voter) }
    }
}
