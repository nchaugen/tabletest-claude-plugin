import TableTest
import Testing
@testable import Mailroom

struct AddressLabelTests {

    /// Fixture: a parcel for Kari Nordmann.
    @TableTest("Writes the lines of an address label", table: """
        Scenario     | Company     | Care Of    | From Abroad | Label?
        Name only    |             |            | false       | [Kari Nordmann, Havnegata 12, 7010 Trondheim]
        At a company | Fjord Kaffe |            | false       | [Fjord Kaffe, "Att: Kari Nordmann", Havnegata 12, 7010 Trondheim]
        Care of      |             | Ola Hansen | false       | [Kari Nordmann, c/o Ola Hansen, Havnegata 12, 7010 Trondheim]
        From abroad  |             |            | true        | [Kari Nordmann, Havnegata 12, NO-7010 Trondheim, NORWAY]
        """)
    func writesTheLinesOfAnAddressLabel(
        company: String?, careOf: String?, fromAbroad: Bool, @ColumnRole(.lines) label: [String]
    ) {
        let recipient = Recipient(name: "Kari Nordmann", company: company, careOf: careOf)

        #expect(AddressLabel.lines(for: recipient, fromAbroad: fromAbroad) == label)
    }
}
