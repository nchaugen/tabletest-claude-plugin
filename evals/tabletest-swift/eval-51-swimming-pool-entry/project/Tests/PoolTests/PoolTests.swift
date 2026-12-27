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
}
