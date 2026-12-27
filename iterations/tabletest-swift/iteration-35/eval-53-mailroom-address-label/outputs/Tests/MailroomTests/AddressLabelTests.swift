import TableTest
import Testing
@testable import Mailroom

struct AddressLabelTests {
    /// Every parcel goes to the office building, so the street and the postcode with the town are on
    /// every label. A blank company or care-of name means the recipient has none.
    /// The company, the care-of name and the origin of the parcel each add to the label, so the
    /// last rows show them together.
    @TableTest("""
        Scenario                     | Name          | Company  | Care Of    | From Abroad | Label?
        Private recipient            | Kari Nordmann |          |            | false       | [Kari Nordmann, Havnegata 12, 7010 Trondheim]
        Recipient at a company       | Kari Nordmann | Fjord AS |            | false       | [Fjord AS, 'Att: Kari Nordmann', Havnegata 12, 7010 Trondheim]
        Recipient staying with host  | Kari Nordmann |          | Ola Hansen | false       | [Kari Nordmann, c/o Ola Hansen, Havnegata 12, 7010 Trondheim]
        Company and host together    | Kari Nordmann | Fjord AS | Ola Hansen | false       | [Fjord AS, 'Att: Kari Nordmann', c/o Ola Hansen, Havnegata 12, 7010 Trondheim]
        Parcel posted abroad         | Kari Nordmann |          |            | true        | [Kari Nordmann, Havnegata 12, NO-7010 Trondheim, NORWAY]
        Company and host from abroad | Kari Nordmann | Fjord AS | Ola Hansen | true        | [Fjord AS, 'Att: Kari Nordmann', c/o Ola Hansen, Havnegata 12, NO-7010 Trondheim, NORWAY]
        """)
    func buildsTheLinesOfAParcelLabel(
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
