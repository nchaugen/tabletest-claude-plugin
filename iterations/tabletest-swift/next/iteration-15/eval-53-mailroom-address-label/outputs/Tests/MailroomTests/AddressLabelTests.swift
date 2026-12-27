import TableTest
import Testing
@testable import Mailroom

struct AddressLabelTests {
    /// Every parcel goes to the office building, so the street (Havnegata 12) and the postcode with
    /// the town (7010 Trondheim) are the same on every label. A blank Company or Care Of means the
    /// recipient has none. The lines of the label are listed from top to bottom.
    @TableTest("""
        Scenario                           | Name        | Company  | Care Of  | From Abroad | Label?
        Private recipient                  | Kari Nilsen |          |          | false       | [Kari Nilsen, Havnegata 12, 7010 Trondheim]
        Recipient at a firm                | Ola Hansen  | Fjord AS |          | false       | [Fjord AS, 'Att: Ola Hansen', Havnegata 12, 7010 Trondheim]
        Recipient staying with a host      | Kari Nilsen |          | Per Berg | false       | [Kari Nilsen, c/o Per Berg, Havnegata 12, 7010 Trondheim]
        Firm's recipient staying with host | Ola Hansen  | Fjord AS | Per Berg | false       | [Fjord AS, 'Att: Ola Hansen', c/o Per Berg, Havnegata 12, 7010 Trondheim]
        Private recipient from abroad      | Kari Nilsen |          |          | true        | [Kari Nilsen, Havnegata 12, NO-7010 Trondheim, NORWAY]
        Firm's recipient from abroad       | Ola Hansen  | Fjord AS | Per Berg | true        | [Fjord AS, 'Att: Ola Hansen', c/o Per Berg, Havnegata 12, NO-7010 Trondheim, NORWAY]
        """)
    func writesTheLinesOfAParcelLabel(
        name: String,
        company: String?,
        careOf: String?,
        fromAbroad: Bool,
        @ColumnRole(.lines) label: [String]
    ) {
        let recipient = Recipient(name: name, company: company, careOf: careOf)
        #expect(AddressLabel.lines(for: recipient, fromAbroad: fromAbroad) == label)
    }
}
