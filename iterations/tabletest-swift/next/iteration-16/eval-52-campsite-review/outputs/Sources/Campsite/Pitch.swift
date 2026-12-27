public enum Season: String, CaseIterable, Sendable {
    case low
    case high
}

/// What a guest camps with.
public enum Shelter: CaseIterable, Sendable {
    case tent
    case caravan
}

public enum Pitch {

    /// The price of one night in kroner.
    ///
    /// - A tent costs 180 in the low season and 260 in the high season.
    /// - A caravan costs 320 in the low season and 450 in the high season.
    public static func pricePerNight(with shelter: Shelter, in season: Season) -> Int {
        switch (shelter, season) {
        case (.tent, .low): 180
        case (.tent, .high): 260
        case (.caravan, .low): 320
        case (.caravan, .high): 450
        }
    }

    /// The longest stay in nights: 14 in the high season, and 28 in the low season.
    public static func longestStay(in season: Season) -> Int {
        switch season {
        case .low: 28
        case .high: 14
        }
    }

    /// Whether the campsite accepts a booking of so many nights: at least one night, and not more
    /// than the longest stay of the season.
    public static func accepts(nights: Int, in season: Season) -> Bool {
        nights >= 1 && nights <= longestStay(in: season)
    }
}
