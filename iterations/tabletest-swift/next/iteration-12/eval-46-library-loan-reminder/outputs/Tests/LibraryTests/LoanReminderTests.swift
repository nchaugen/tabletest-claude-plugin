import TableTest
import Testing
@testable import Library

struct LoanReminderTests {
    /// Which reminder a loan gets. The wording of each reminder is checked once, in
    /// `wordsTheReminderForTheLoan`; this table tests the decision, and the title of the book
    /// does not take part. The 3-day renewal window and the 30-day account block are held by
    /// the rows: 4 and 3 days, 0 and -1 days, -29 and -30 days straddle them.
    /// Assumption: a reservation matters only while the loan can still be renewed, so every
    /// other row varies it.
    @TableTest("""
        Scenario                          | Days Until Due | Reserved By Another Reader | Reminder?
        First day outside the window      | 4              | {true, false}              | notDueYet
        Renewal window, open to the end   | {0, 3}         | false                      | renewable
        Renewal window, item reserved     | {0, 3}         | true                       | reservedDueSoon
        Overdue, up to the account block  | {-29, -1}      | {true, false}              | overdue
        Overdue long enough to block      | -30            | {true, false}              | accountBlocked
        """)
    func decidesWhichReminderALoanGets(daysUntilDue: Int, isReserved: Bool, reminder: LoanReminder.Kind) {
        let loan = Loan(title: "The Hobbit", daysUntilDue: daysUntilDue, isReserved: isReserved)
        #expect(LoanReminder.kind(for: loan) == reminder)
    }

    /// Wiring check: the text puts the quoted title into the wording of the decided reminder.
    /// One exact string only, as a copy of every sentence would check only that two copies agree.
    @Test func wordsTheReminderForTheLoan() {
        let loan = Loan(title: "The Hobbit", daysUntilDue: -1, isReserved: false)
        #expect(LoanReminder.text(for: loan) == """
            "The Hobbit" is overdue. A fine of 5 kroner a day applies until you return it, \
            and you can pay the fine in the app or at any branch.
            """)
    }
}
