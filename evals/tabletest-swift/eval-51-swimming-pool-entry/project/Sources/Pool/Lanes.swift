/// A swimming pool with numbered lanes, where some lanes are kept for lessons.
public struct Pool: Sendable {
    public let lanes: Int
    public let lessonLanes: Set<Int>

    public init(lanes: Int, lessonLanes: Set<Int>) {
        self.lanes = lanes
        self.lessonLanes = lessonLanes
    }

    /// The lane for a swimmer, by the pace in seconds for 100 metres.
    ///
    /// - A swimmer faster than 100 seconds gets the first open lane.
    /// - A swimmer of 130 seconds or slower gets the last open lane.
    /// - Every other swimmer gets the open lane in the middle.
    public func lane(forPace seconds: Int) -> Int {
        let open = (1...lanes).filter { !lessonLanes.contains($0) }
        if seconds < 100 { return open[0] }
        if seconds >= 130 { return open[open.count - 1] }
        return open[open.count / 2]
    }
}
