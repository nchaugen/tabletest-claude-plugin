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
        case sealed
        case unsealed

        func apply(to box: inout BallotBox, for voter: String) {
            if self == .sealed { box.seal(for: voter) }
        }
    }

    static let voter = "ana"

    /// Builds the box the row starts in: the voter's vote (if any), the seal, then the poll's state.
    static func box(poll: Poll, voteOnFile: Choice?, ballot: Ballot) -> BallotBox {
        var box = BallotBox()
        voteOnFile.cast(into: &box, for: voter)
        ballot.apply(to: &box, for: voter)
        poll.apply(to: &box)
        return box
    }

    /// Fixture: one voter, "ana", is the only voter in the box, so the tally after is her vote alone.
    /// A blank `Vote On File` is a voter with no vote in the box; a blank `Vote After?` means no vote.
    /// A refused replacement must leave the vote and the tally as they were, so each refused row
    /// replaces with a different answer than the one on file where there is one.
    @TableTest("""
        Scenario                      | Poll   | Vote On File | Ballot   | Replacement Vote | Replacement?             | Vote After? | Tally After?
        Change of mind while open     | open   | yes          | unsealed | no               | replaced                 | no          | [no: 1]
        Same answer again             | open   | yes          | unsealed | yes              | replaced                 | yes         | [yes: 1]
        Late change of mind           | closed | yes          | unsealed | no               | refused(pollClosed)      | yes         | [yes: 1]
        Voter who sat out the poll    | open   |              | unsealed | no               | refused(noVoteToReplace) |             | [:]
        Voter who locked in an answer | open   | yes          | sealed   | no               | refused(ballotSealed)    | yes         | [yes: 1]
        """)
    func replacesAVoteOnlyWhileTheVoterMayChangeIt(
        poll: Poll, voteOnFile: Choice?, ballot: Ballot, replacementVote: Choice,
        replacement: Replacement, voteAfter: Choice?, tallyAfter: [Choice: Int]
    ) throws {
        var box = Self.box(poll: poll, voteOnFile: voteOnFile, ballot: ballot)
        let result = try box.replaceVote(replacementVote, for: Self.voter)
        #expect(result == replacement)
        #expect(box.vote(of: Self.voter) == voteAfter)
        #expect(box.tally == tallyAfter)
    }

    /// Assumption (the requirements do not say): when several refusal reasons apply at once, the box
    /// reports the poll being closed first, then the missing vote, then the sealed ballot.
    @TableTest("""
        Scenario                    | Poll   | Vote On File | Ballot   | Replacement?
        Closed poll, locked answer  | closed | yes          | sealed   | refused(pollClosed)
        Closed poll, absent voter   | closed |              | unsealed | refused(pollClosed)
        Locked ballot, absent voter | open   |              | sealed   | refused(noVoteToReplace)
        """)
    func namesTheFirstRefusalThatApplies(
        poll: Poll, voteOnFile: Choice?, ballot: Ballot, replacement: Replacement
    ) throws {
        var box = Self.box(poll: poll, voteOnFile: voteOnFile, ballot: ballot)
        #expect(try box.replaceVote(.no, for: Self.voter) == replacement)
    }
}

extension Optional where Wrapped == Choice {
    /// Casts the vote on file, or does nothing for a voter with no vote.
    func cast(into box: inout BallotBox, for voter: String) {
        if let choice = self { box.cast(choice, for: voter) }
    }
}
