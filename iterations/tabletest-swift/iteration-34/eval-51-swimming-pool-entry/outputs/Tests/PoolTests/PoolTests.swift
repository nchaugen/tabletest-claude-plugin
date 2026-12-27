import TableTest
import Testing
@testable import Pool

/// Fixture: a pool with 8 lanes. Lanes 1 and 8 are kept for lessons.
struct PoolTests {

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

    /// Prices are in kroner. A guest under 16 is a child; the evening starts at 19 o'clock.
    /// The age limit and the evening start are not exposed by `Entry`, so they are stated here
    /// and the boundary values are the edges of each value set: ages 15 and 16, hours 18 and 19.
    /// An adult's age has no upper limit; 99 stands for the oldest guests.
    @TableTest("Sets the entry price from the age of the guest and the hour of the day", table: """
        Scenario                 | Age      | Hour     | Entry Price (kr)?
        Child before the evening | {0, 15}  | {0, 18}  | 40
        Child in the evening     | {0, 15}  | {19, 23} | 20
        Adult before the evening | {16, 99} | {0, 18}  | 90
        Adult in the evening     | {16, 99} | {19, 23} | 70
        """)
    func setsTheEntryPrice(age: Int, hour: Int, price: Int) {
        #expect(Entry.price(age: age, hour: hour) == price)
    }
}
