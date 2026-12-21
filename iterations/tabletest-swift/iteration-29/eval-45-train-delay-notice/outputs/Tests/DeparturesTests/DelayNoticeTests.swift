import TableTest
import Testing
@testable import Departures

struct DelayNoticeTests {
    /// The 14:05 service to Oslo. The notice depends only on the delay, the cancellation and the next
    /// departure, so the scheduled time and destination are held fixed here.
    /// A delay under 5 minutes counts as on time, and 60 minutes or more earns a refund.
    @TableTest("""
        Scenario                      | Delay (min) | Cancelled | Next Departure | Notice?
        Just under the notice limit   | 4           | false     | {'15:05', '16:05'} | onTime
        At the notice limit           | 5           | false     | {'15:05', '16:05'} | delayed(minutes: 5)
        Just under the refund limit   | 59          | false     | {'15:05', '16:05'} | delayed(minutes: 59)
        At the refund limit           | 60          | false     | {'15:05', '16:05'} | delayedWithRefund(minutes: 60)
        Long delay                    | 135         | false     | {'15:05', '16:05'} | delayedWithRefund(minutes: 135)
        Cancelled train, any delay    | {0, 30, 90} | true      | 15:05          | cancelled(next: 15:05)
        Cancelled train, other next   | 0           | true      | 16:05          | cancelled(next: 16:05)
        """)
    func decidesTheNoticeForADeparture(delayMinutes: Int, cancelled: Bool, nextDeparture: String, notice: Notice) {
        let departure = Departure(
            scheduled: "14:05", destination: "Oslo", delayMinutes: delayMinutes,
            isCancelled: cancelled, nextDeparture: nextDeparture
        )
        #expect(DelayNotice.notice(for: departure) == notice)
    }

    /// Wiring check: the text names the service and carries the data of the notice. The wording of
    /// each notice is not asserted sentence by sentence.
    @Test func textNamesTheServiceAndCarriesTheNoticeData() {
        let departure = Departure(
            scheduled: "14:05", destination: "Oslo", delayMinutes: 75, isCancelled: false, nextDeparture: "15:05"
        )
        #expect(DelayNotice.text(for: departure) == """
            The 14:05 service to Oslo is delayed by about 75 minutes. \
            You can claim a refund of half your fare: apply on our website within 30 days of travel, \
            and keep your ticket until the claim is settled.
            """)
    }
}
