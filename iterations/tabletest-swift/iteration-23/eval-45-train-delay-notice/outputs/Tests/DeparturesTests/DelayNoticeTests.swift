import TableTest
import Testing
@testable import Departures

struct DelayNoticeTests {
    /// The decision behind the platform text: which notice a departure gets. The text is rendered
    /// from this notice, so the rule is tabled here and the wording is checked once, below.
    /// Scheduled time and destination do not take part in the decision and are fixed by the test.
    /// A cancelled departure ignores its delay, and a running one ignores the next departure.
    @TableTest("""
        Scenario                     | Delay (minutes) | Cancelled | Next Departure | Notice?
        Within the grace period      | {0, 4}          | false     | {'10:45', '11:15'} | onTime
        First minute past the grace  | 5               | false     | {'10:45', '11:15'} | delayed(minutes: 5)
        Last minute before the refund | 59             | false     | {'10:45', '11:15'} | delayed(minutes: 59)
        Beyond the refund threshold  | 60              | false     | {'10:45', '11:15'} | delayedWithRefund(minutes: 60)
        Withdrawn from the timetable | {0, 90}         | true      | 10:45          | cancelled(next: 10:45)
        """)
    func decidesWhichNoticeADepartureGets(delayMinutes: Int, cancelled: Bool, nextDeparture: String, notice: Notice) {
        let departure = Departure(
            scheduled: "10:15", destination: "Oslo", delayMinutes: delayMinutes,
            isCancelled: cancelled, nextDeparture: nextDeparture
        )
        #expect(DelayNotice.notice(for: departure) == notice)
    }

    /// Wiring check: the platform text is the wording of the notice for this departure.
    @Test func textNamesTheServiceAndTheDelay() {
        let departure = Departure(
            scheduled: "10:15", destination: "Oslo", delayMinutes: 20,
            isCancelled: false, nextDeparture: "10:45"
        )
        #expect(DelayNotice.text(for: departure) == """
            The 10:15 service to Oslo is delayed by about 20 minutes. \
            We are sorry for the inconvenience, and we will update this notice as soon as we know more.
            """)
    }
}
