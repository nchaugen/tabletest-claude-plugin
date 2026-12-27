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

    /// Prices are in kroner. Guests under 16 are children. The evening begins at 19 o'clock.
    /// Hours run from 0 to 23. The age and the hour each change the price on their own,
    /// and a child in the evening gets both. The limits of 16 years and 19 o'clock are not
    /// exposed by `Entry`, so they are shown by the rows on each side of them, not as columns.
    @TableTest("Sets the entry price from the age and the hour", table: """
        Scenario                 | Age (years) | Hour of Day | Entry Price (kr)?
        Child before the evening | {0, 15}     | {0, 18}     | 40
        Child in the evening     | {0, 15}     | {19, 23}    | 20
        Adult before the evening | {16, 99}    | {0, 18}     | 90
        Adult in the evening     | {16, 99}    | {19, 23}    | 70
        """)
    func setsTheEntryPriceFromTheAgeAndTheHour(age: Int, hour: Int, price: Int) {
        #expect(Entry.price(age: age, hour: hour) == price)
    }
}
