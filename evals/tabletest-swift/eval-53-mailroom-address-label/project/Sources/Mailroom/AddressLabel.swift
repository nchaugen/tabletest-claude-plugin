/// Who a parcel is for. Every parcel goes to the office building.
public struct Recipient: Equatable, Sendable {
    public let name: String
    public let company: String?
    public let careOf: String?

    public init(name: String, company: String? = nil, careOf: String? = nil) {
        self.name = name
        self.company = company
        self.careOf = careOf
    }
}

public enum AddressLabel {

    /// The lines of the label for a parcel to the office building, from top to bottom.
    ///
    /// - The name, the street (Havnegata 12) and the postcode with the town (7010 Trondheim) are
    ///   on every label.
    /// - A company is the first line. The name then starts with "Att: ".
    /// - A care-of name is a line of its own below the name. It starts with "c/o ".
    /// - A label for a parcel from abroad has "NO-" before the postcode, and NORWAY as its last line.
    public static func lines(for recipient: Recipient, fromAbroad: Bool = false) -> [String] {
        var lines: [String] = []
        if let company = recipient.company {
            lines.append(company)
            lines.append("Att: \(recipient.name)")
        } else {
            lines.append(recipient.name)
        }
        if let careOf = recipient.careOf {
            lines.append("c/o \(careOf)")
        }
        lines.append("Havnegata 12")
        lines.append(fromAbroad ? "NO-7010 Trondheim" : "7010 Trondheim")
        if fromAbroad {
            lines.append("NORWAY")
        }
        return lines
    }
}
