import TableTest
import Testing
@testable import Pool

struct PoolTests {

    /// Fixture: a pool with 8 lanes. Lanes 1 and 8 are kept for lessons.
    @TableTest("Gives a swimmer a lane for the pace", table: """
        Scenario       | Pace (s per 100 m) | Lane?
        Fast swimmer   | {70, 99}           | 2
        Steady swimmer | {100, 129}         | 5
        Slow swimmer   | {130, 200}         | 7
        """)
    func givesASwimmerALaneForThePace(pace: Int, lane: Int) {
        let pool = Pool(lanes: 8, lessonLanes: [1, 8])

        #expect(pool.lane(forPace: pace) == lane)
    }

    @TableTest("Charges the entry price by age and hour", table: """
        Scenario                     | Age | Hour | Price (NOK)?
        Last year as a child         | 15  | 18   | 40
        First year at the full price | 16  | 18   | 90
        Child in the evening         | 15  | 19   | 20
        Full price in the evening    | 16  | 19   | 70
        """)
    func chargesTheEntryPriceByAgeAndHour(age: Int, hour: Int, price: Int) {
        #expect(Entry.price(age: age, hour: hour) == price)
    }
}
