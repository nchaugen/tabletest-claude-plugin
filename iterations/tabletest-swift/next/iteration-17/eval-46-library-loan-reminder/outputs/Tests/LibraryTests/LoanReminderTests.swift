import TableTest
import Testing
@testable import Library

struct LoanReminderTests {
    /// The thresholds (renewal within 3 days, account blocked from 30 days overdue) are written
    /// into the rows as the first and last day of each tier. Days Until Due is 0 on the due date
    /// and negative once the loan is overdue. Reserved means another reader has reserved the item.
    @TableTest("""
        Scenario                          | Days Until Due | Reserved      | Reminder?
        Beyond the renewal window         | 4              | {true, false} | notDue
        Inside the renewal window, free   | {0, 3}         | false         | renewable
        Inside the renewal window, held   | {0, 3}         | true          | returnOnly
        Within the first 29 days late     | {-1, -29}      | {true, false} | overdue
        From the 30th day late            | -30            | {true, false} | accountBlocked
        """)
    func choosesTheReminderForALoan(daysUntilDue: Int, reserved: Bool, reminder: ReminderKind) {
        let loan = Loan(title: "Dune", daysUntilDue: daysUntilDue, isReserved: reserved)
        #expect(LoanReminder.kind(for: loan) == reminder)
    }

    /// Wiring check: the text is built from the kind and quotes the title. The wording of each
    /// kind is not asserted sentence by sentence, as a copy would only check itself.
    @Test func writesTheReminderTextForTheKindWithTheQuotedTitle() {
        let loan = Loan(title: "Dune", daysUntilDue: -1, isReserved: false)
        #expect(LoanReminder.text(for: loan) == """
            "Dune" is overdue. A fine of 5 kroner a day applies until you return it, \
            and you can pay the fine in the app or at any branch.
            """)
    }
}
