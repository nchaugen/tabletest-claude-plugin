import TableTest
import Testing
@testable import Departures

struct DelayNoticeTests {
    /// The decision behind the passenger text. Fixture: the 09:15 service to Bergen, whose next
    /// departure is at 10:45. A delay under 5 minutes counts as on time, and 60 minutes or more
    /// earns a refund; a cancellation takes precedence over any delay. Open question: a negative
    /// delay (a train leaving early) is taken to count as on time.
    @TableTest("""
        Scenario                          | Delay (minutes) | Cancelled | Notice?
        Under the notice threshold        | {-2, 0, 4}      | false     | onTime
        At the notice threshold           | 5               | false     | delayed(minutes: 5)
        Last minute before the refund     | 59              | false     | delayed(minutes: 59)
        At the refund threshold           | 60              | false     | delayedWithRefund(minutes: 60)
        Long after the refund threshold   | 240             | false     | delayedWithRefund(minutes: 240)
        Called off, running to time       | {0, 4}          | true      | cancelled(next: 10:45)
        Called off, past refund threshold | 90              | true      | cancelled(next: 10:45)
        """)
    func decidesWhatThePassengersAreTold(delayMinutes: Int, cancelled: Bool, notice: Notice) {
        let departure = Departure(
            scheduled: "09:15", destination: "Bergen", delayMinutes: delayMinutes,
            isCancelled: cancelled, nextDeparture: "10:45"
        )
        #expect(DelayNotice.notice(for: departure) == notice)
    }

    /// Wiring check: the text for a departure names its service and carries the decided notice.
    /// The wording of each notice is deliberately not asserted one by one.
    @Test func textNamesTheServiceAndStatesTheDelay() {
        let departure = Departure(
            scheduled: "09:15", destination: "Bergen", delayMinutes: 20,
            isCancelled: false, nextDeparture: "10:45"
        )
        #expect(DelayNotice.text(for: departure) == """
            The 09:15 service to Bergen is delayed by about 20 minutes. \
            We are sorry for the inconvenience, and we will update this notice as soon as we know more.
            """)
    }
}
