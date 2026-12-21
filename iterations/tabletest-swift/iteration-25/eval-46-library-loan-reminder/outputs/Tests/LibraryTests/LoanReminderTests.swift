import TableTest
import Testing
@testable import Library

struct LoanReminderTests {
    /// The limits are 3 days (renewal window) and 30 days overdue (account block). Both are in the
    /// library's rules, not parameters of the call, so they are not columns. A loan due today is 0
    /// days, an overdue loan is negative. Value sets in `Days Until Due` start and end on the
    /// tier's own edges; where `Reserved by Another Reader` is a value set, the reservation does
    /// not change the message.
    @TableTest("""
        Scenario                          | Days Until Due | Reserved by Another Reader | Reminder?
        Beyond the renewal window         | {4, 100}       | {true, false}              | not due
        Inside the window, free item      | {0, 3}         | false                      | renewable
        Inside the window, item wanted    | {0, 3}         | true                       | return only
        Past the date, before the block   | {-29, -1}      | {true, false}              | fine
        At the block limit and beyond     | {-30, -90}     | {true, false}              | account blocked
        """)
    func choosesTheReminderForALoan(daysUntilDue: Int, reservedByAnotherReader: Bool, reminder: ReminderKind) {
        let loan = Loan(title: "Dune", daysUntilDue: daysUntilDue, isReserved: reservedByAnotherReader)
        #expect(LoanReminder.kind(for: loan) == reminder)
    }

    /// Wiring: the text uses the decision, and puts the title in quotes.
    @Test func wordsTheReminderFromTheDecision() {
        let loan = Loan(title: "Dune", daysUntilDue: -3, isReserved: false)
        #expect(LoanReminder.text(for: loan) == """
            "Dune" is overdue. A fine of 5 kroner a day applies until you return it, \
            and you can pay the fine in the app or at any branch.
            """)
    }
}
