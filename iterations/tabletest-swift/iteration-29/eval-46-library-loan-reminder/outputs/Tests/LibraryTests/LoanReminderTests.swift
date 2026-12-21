import TableTest
import Testing
@testable import Library

struct LoanReminderTests {
    /// The decision behind the reminder text. `Days Until Due` is 0 on the due date and negative
    /// once the loan is overdue. A reservation only matters while the loan can still be renewed,
    /// so the other tiers run with and without one.
    @TableTest("""
        Scenario                            | Days Until Due | Reserved by Another Reader | Reminder?
        First day before the renewal window | 4              | {true, false}              | notDue
        Renewable through the window        | {0, 3}         | false                      | renewable
        Reserved through the window         | {0, 3}         | true                       | notRenewable
        Overdue through the fine period     | {-29, -1}      | {true, false}              | overdue
        First day of the account block      | -30            | {true, false}              | blocked
        """)
    func choosesTheReminderForALoan(daysUntilDue: Int, reserved: Bool, reminder: LoanReminder.Kind) {
        let loan = Loan(title: "Kristin Lavransdatter", daysUntilDue: daysUntilDue, isReserved: reserved)
        #expect(LoanReminder.kind(for: loan) == reminder)
    }

    // Wiring: the text quotes the title and differs for each decision. The sentences themselves
    // are wording, so they are not copied here.
    @Test(arguments: LoanReminder.Kind.allCases)
    func quotesTheTitleInEveryReminder(kind: LoanReminder.Kind) {
        let loan = Self.loan(for: kind)
        #expect(LoanReminder.kind(for: loan) == kind)
        #expect(LoanReminder.text(for: loan).hasPrefix("\"Kristin Lavransdatter\" "))
    }

    @Test
    func wordsEachDecisionDifferently() {
        let texts = Set(LoanReminder.Kind.allCases.map { LoanReminder.text(for: Self.loan(for: $0)) })
        #expect(texts.count == LoanReminder.Kind.allCases.count)
    }

    private static func loan(for kind: LoanReminder.Kind) -> Loan {
        switch kind {
        case .notDue: Loan(title: "Kristin Lavransdatter", daysUntilDue: 10, isReserved: false)
        case .renewable: Loan(title: "Kristin Lavransdatter", daysUntilDue: 2, isReserved: false)
        case .notRenewable: Loan(title: "Kristin Lavransdatter", daysUntilDue: 2, isReserved: true)
        case .overdue: Loan(title: "Kristin Lavransdatter", daysUntilDue: -5, isReserved: false)
        case .blocked: Loan(title: "Kristin Lavransdatter", daysUntilDue: -40, isReserved: false)
        }
    }
}
