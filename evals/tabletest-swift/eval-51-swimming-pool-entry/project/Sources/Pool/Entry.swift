public enum Entry {

    /// The entry price in kroner, by the age of the guest and the hour of the day (0 to 23).
    ///
    /// - A child under 16 pays 40, and every other guest pays 90.
    /// - From 19 o'clock the price is 20 lower.
    public static func price(age: Int, hour: Int) -> Int {
        (age < 16 ? 40 : 90) - (hour >= 19 ? 20 : 0)
    }
}
