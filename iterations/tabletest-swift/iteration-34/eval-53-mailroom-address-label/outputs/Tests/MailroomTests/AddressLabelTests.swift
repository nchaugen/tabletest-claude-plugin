import TableTest
import Testing
@testable import Mailroom

struct AddressLabelTests {
    /// Every parcel goes to the office building, so the street and the postcode are on every label.
    /// A company, a care-of name and an origin abroad each change the label independently, so
    /// every combination of the three has a row. A blank company or care-of means the recipient
    /// has none.
    @TableTest("Builds the label lines from the recipient and where the parcel comes from", table: """
        Scenario                                 | Name     | Company    | Care Of   | From Abroad | Label Lines?
        Private person, domestic                 | Ada Lind |            |           | false       | [Ada Lind, Havnegata 12, 7010 Trondheim]
        Business contact, domestic               | Ada Lind | Nordvik AS |           | false       | [Nordvik AS, 'Att: Ada Lind', Havnegata 12, 7010 Trondheim]
        Guest of a resident, domestic            | Ada Lind |            | Ola Berg  | false       | [Ada Lind, c/o Ola Berg, Havnegata 12, 7010 Trondheim]
        Business guest of a resident, domestic   | Ada Lind | Nordvik AS | Ola Berg  | false       | [Nordvik AS, 'Att: Ada Lind', c/o Ola Berg, Havnegata 12, 7010 Trondheim]
        Private person, import                   | Ada Lind |            |           | true        | [Ada Lind, Havnegata 12, NO-7010 Trondheim, NORWAY]
        Business contact, import                 | Ada Lind | Nordvik AS |           | true        | [Nordvik AS, 'Att: Ada Lind', Havnegata 12, NO-7010 Trondheim, NORWAY]
        Guest of a resident, import              | Ada Lind |            | Ola Berg  | true        | [Ada Lind, c/o Ola Berg, Havnegata 12, NO-7010 Trondheim, NORWAY]
        Business guest of a resident, import     | Ada Lind | Nordvik AS | Ola Berg  | true        | [Nordvik AS, 'Att: Ada Lind', c/o Ola Berg, Havnegata 12, NO-7010 Trondheim, NORWAY]
        """)
    func buildsTheLabelLines(name: String, company: String?, careOf: String?, fromAbroad: Bool, labelLines: [String]) {
        let recipient = Recipient(name: name, company: company, careOf: careOf)
        #expect(AddressLabel.lines(for: recipient, fromAbroad: fromAbroad) == labelLines)
    }
}
