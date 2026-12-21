import TableTest
import Testing
@testable import Departures

struct DelayNoticeTests {
    /// A delay under 5 minutes counts as on time, and a delay of 60 minutes or more gives a refund.
    /// A cancelled departure points to the next departure, whatever its delay. The table holds the
    /// scheduled time and destination fixed, as the decision does not read them.
    @TableTest("""
        Scenario                      | Delay (min)  | Cancelled | Next Departure | Notice?
        Under the delay threshold     | {0, 4}       | false     | 10:45          | onTime
        At the delay threshold        | 5            | false     | 10:45          | delayed(minutes: 5)
        Last minute before the refund | 59           | false     | 10:45          | delayed(minutes: 59)
        At the refund threshold       | 60           | false     | 10:45          | delayedWithRefund(minutes: 60)
        Well into refund territory    | 180          | false     | 10:45          | delayedWithRefund(minutes: 180)
        Called off before leaving     | {0, 5, 60}   | true      | 10:45          | cancelled(next: 10:45)
        """)
    func decidesTheNoticeOfADeparture(delayMinutes: Int, isCancelled: Bool, nextDeparture: String, notice: Notice) {
        let departure = Departure(
            scheduled: "09:15", destination: "Oslo", delayMinutes: delayMinutes,
            isCancelled: isCancelled, nextDeparture: nextDeparture
        )
        #expect(DelayNotice.notice(for: departure) == notice)
    }

    /// Wiring check: the text names the service and carries the decision's data. The sentences of
    /// each notice are wording and are not asserted one by one.
    @Test func textNamesTheServiceAndUsesTheDecision() {
        let departure = Departure(
            scheduled: "09:15", destination: "Oslo", delayMinutes: 75, isCancelled: false, nextDeparture: "10:45"
        )
        #expect(DelayNotice.text(for: departure) == """
            The 09:15 service to Oslo is delayed by about 75 minutes. \
            You can claim a refund of half your fare: apply on our website within 30 days of travel, \
            and keep your ticket until the claim is settled.
            """)
    }
}
