import TableTest
import Testing
@testable import Departures

struct DelayNoticeTests {
    /// Fixture: the 09.30 service to Bergen. Scheduled time and destination do not affect which
    /// notice is chosen, so they are held fixed here and checked by the wiring test below.
    /// Assumption: a delay under 5 minutes is on time, 60 minutes or more earns a refund, and a
    /// cancellation overrides any delay.
    @TableTest("Chooses the notice from the delay and cancellation", table: """
        Scenario                       | Delay (minutes) | Cancelled | Next Departure     | Notice?
        Short of the first limit       | {0, 4}          | false     | {'10.45', '11.15'} | onTime
        At the first limit             | 5               | false     | {'10.45', '11.15'} | delayed(minutes: 5)
        Just short of the refund limit | 59              | false     | {'10.45', '11.15'} | delayed(minutes: 59)
        At the refund limit            | 60              | false     | {'10.45', '11.15'} | delayedWithRefund(minutes: 60)
        Withdrawn service, any delay   | {0, 5, 60}      | true      | 10.45              | cancelled(next: 10.45)
        """)
    func choosesTheNotice(delayMinutes: Int, cancelled: Bool, nextDeparture: String, notice: Notice) {
        let departure = Departure(
            scheduled: "09.30", destination: "Bergen",
            delayMinutes: delayMinutes, isCancelled: cancelled, nextDeparture: nextDeparture
        )
        #expect(DelayNotice.notice(for: departure) == notice)
    }

    /// Wiring check: the text names the service and carries the delay. The wording of each
    /// notice is not asserted sentence by sentence; the decision is tabled above.
    @Test func textNamesTheServiceAndTheDelay() {
        let departure = Departure(
            scheduled: "09.30", destination: "Bergen",
            delayMinutes: 20, isCancelled: false, nextDeparture: "10.45"
        )
        #expect(DelayNotice.text(for: departure) == """
            The 09.30 service to Bergen is delayed by about 20 minutes. \
            We are sorry for the inconvenience, and we will update this notice as soon as we know more.
            """)
    }
}
