/// A person who buys a day pass.
public struct Skier: Equatable, Sendable {
    public let age: Int

    public init(age: Int) {
        self.age = age
    }
}

public enum DayPass {

    /// The price of a day pass in kroner, by the age of the skier on the day.
    ///
    /// - A child under 7 skis free.
    /// - A child from 7 to 15 pays 250.
    /// - A youth from 16 to 19 pays 380.
    /// - An adult from 20 pays 520.
    /// - A senior from 67 pays 380.
    public static func price(for skier: Skier) -> Int {
        switch skier.age {
        case ..<7: 0
        case ..<16: 250
        case ..<20: 380
        case ...67: 520
        default: 380
        }
    }
}
