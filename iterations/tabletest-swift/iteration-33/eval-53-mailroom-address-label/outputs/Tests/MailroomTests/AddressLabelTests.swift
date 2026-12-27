import TableTest
import Testing
@testable import Mailroom

/// The label for a parcel to the office building. Every label has the name, the street
/// (Havnegata 12) and the postcode with the town (7010 Trondheim). Lines are listed from top to bottom,
/// and their order is part of what is checked.
///
/// One table for each part a label can add: the company, the care-of line and the sender's country.
/// A table varies only its own part. The other parts are absent: no company, no care-of name, and a
/// parcel from within Norway.
struct AddressLabelTests {

    /// The company is the first line, and the name moves to the line below it with "Att: ".
    @TableTest("Puts the company first and the name below it", table: """
        Scenario                    | Name          | Company           | Label Lines?
        Recipient without a company | Kari Nordmann |                   | ['Kari Nordmann', 'Havnegata 12', '7010 Trondheim']
        Recipient at a company      | Kari Nordmann | Nordhavn Shipping | ['Nordhavn Shipping', 'Att: Kari Nordmann', 'Havnegata 12', '7010 Trondheim']
        """)
    func putsTheCompanyFirstAndTheNameBelowIt(name: String, company: String?, labelLines: [String]) {
        #expect(AddressLabel.lines(for: Recipient(name: name, company: company)) == labelLines)
    }

    /// The care-of name is a line of its own below the name, and starts with "c/o ".
    @TableTest("Adds a care-of line below the name", table: """
        Scenario                    | Name          | Care Of    | Label Lines?
        Recipient without a care-of | Kari Nordmann |            | ['Kari Nordmann', 'Havnegata 12', '7010 Trondheim']
        Recipient with a care-of    | Kari Nordmann | Ola Hansen | ['Kari Nordmann', 'c/o Ola Hansen', 'Havnegata 12', '7010 Trondheim']
        """)
    func addsACareOfLineBelowTheName(name: String, careOf: String?, labelLines: [String]) {
        #expect(AddressLabel.lines(for: Recipient(name: name, careOf: careOf)) == labelLines)
    }

    /// A label for a parcel from abroad has "NO-" before the postcode, and NORWAY as its last line.
    @TableTest("Marks a label for a parcel from abroad with NO- and NORWAY", table: """
        Scenario                  | Name          | From Abroad | Label Lines?
        Parcel sent within Norway | Kari Nordmann | false       | ['Kari Nordmann', 'Havnegata 12', '7010 Trondheim']
        Parcel sent from abroad   | Kari Nordmann | true        | ['Kari Nordmann', 'Havnegata 12', 'NO-7010 Trondheim', 'NORWAY']
        """)
    func marksALabelForAParcelFromAbroad(name: String, fromAbroad: Bool, labelLines: [String]) {
        #expect(AddressLabel.lines(for: Recipient(name: name), fromAbroad: fromAbroad) == labelLines)
    }

    /// Where the parts meet: the care-of line sits below the "Att: " name line, not below the company,
    /// and NORWAY stays last.
    @TableTest("Keeps the care-of line below the name when a label has every part", table: """
        Scenario                | Name          | Company           | Care Of    | From Abroad | Label Lines?
        Company and care-of     | Kari Nordmann | Nordhavn Shipping | Ola Hansen | false       | ['Nordhavn Shipping', 'Att: Kari Nordmann', 'c/o Ola Hansen', 'Havnegata 12', '7010 Trondheim']
        Every part of the label | Kari Nordmann | Nordhavn Shipping | Ola Hansen | true        | ['Nordhavn Shipping', 'Att: Kari Nordmann', 'c/o Ola Hansen', 'Havnegata 12', 'NO-7010 Trondheim', 'NORWAY']
        """)
    func keepsTheCareOfLineBelowTheNameWhenALabelHasEveryPart(
        name: String, company: String?, careOf: String?, fromAbroad: Bool, labelLines: [String]
    ) {
        let recipient = Recipient(name: name, company: company, careOf: careOf)
        #expect(AddressLabel.lines(for: recipient, fromAbroad: fromAbroad) == labelLines)
    }
}
