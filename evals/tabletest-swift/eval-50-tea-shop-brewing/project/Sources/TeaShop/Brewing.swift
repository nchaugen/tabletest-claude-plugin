/// A kind of tea that the shop sells.
///
/// The raw values are the keys of the stock database. Do not change them.
public enum Leaf: String, CaseIterable, Sendable {
    case sencha = "TEA_GREEN_SENCHA"
    case gyokuro = "TEA_GREEN_GYOKURO"
    case darjeeling = "TEA_BLACK_DARJEELING"
    case puerh = "TEA_DARK_PUERH"
    case rooibos = "HERB_ROOIBOS"
}

/// How to brew a pot: the temperature of the water and the time.
public struct Brew: Equatable, Sendable {
    public let celsius: Int
    public let minutes: Int

    public init(celsius: Int, minutes: Int) {
        self.celsius = celsius
        self.minutes = minutes
    }
}

public enum Brewing {

    /// The brew for a pot of a leaf.
    ///
    /// - Sencha brews at 75 °C for 1 minute, and gyokuro at 60 °C for 2 minutes.
    /// - Darjeeling brews at 90 °C for 3 minutes.
    /// - Pu-erh and rooibos brew at 100 °C for 5 minutes.
    /// - A strong pot brews 2 minutes longer. Sencha and gyokuro turn bitter, so a strong pot of
    ///   them brews as a normal pot.
    public static func brew(for leaf: Leaf, strong: Bool = false) -> Brew {
        let normal: Brew = switch leaf {
        case .sencha: Brew(celsius: 75, minutes: 1)
        case .gyokuro: Brew(celsius: 60, minutes: 2)
        case .darjeeling: Brew(celsius: 90, minutes: 3)
        case .puerh, .rooibos: Brew(celsius: 100, minutes: 5)
        }
        let turnsBitter = leaf == .sencha || leaf == .gyokuro
        return strong && !turnsBitter ? Brew(celsius: normal.celsius, minutes: normal.minutes + 2) : normal
    }
}
