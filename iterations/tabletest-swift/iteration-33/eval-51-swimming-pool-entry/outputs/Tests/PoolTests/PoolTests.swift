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

    /// Entry price in kroner. A guest under 16 is a child; every other guest is an adult.
    /// From 19 o'clock the evening reduction of 20 applies to both. The hour is 0 to 23.
    /// The two limits (16 years, 19 o'clock) are not exposed by the code, so each is shown
    /// by the edges of the value sets: 15 and 16, 18 and 19.
    @TableTest("Prices the entry by the age of the guest and the hour of the day", table: """
        Scenario         | Age     | Hour     | Entry Price (kr)?
        Child in daytime | {0, 15} | {0, 18}  | 40
        Child in evening | {0, 15} | {19, 23} | 20
        Adult in daytime | 16      | {0, 18}  | 90
        Adult in evening | 16      | {19, 23} | 70
        """)
    func pricesTheEntryByAgeAndHour(age: Int, hour: Int, entryPrice: Int) {
        #expect(Entry.price(age: age, hour: hour) == entryPrice)
    }
}
