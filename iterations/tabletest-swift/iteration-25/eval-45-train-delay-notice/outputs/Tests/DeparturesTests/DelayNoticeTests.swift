import TableTest
import Testing
@testable import Departures

struct DelayNoticeTests {
    /// `DelayNotice.text(for:)` only words the notice that `DelayNotice.notice(for:)` decides, so the
    /// decision is tabled here and the wording gets one wiring check below.
    /// Fixture: the 08:15 service to Oslo, next departure 09:15. The next departure matters only
    /// when the service is cancelled.
    @TableTest("""
        Scenario                         | Delay (min) | Cancelled | Notice?
        Within the on-time allowance     | {0, 4}      | false     | onTime
        First minute that counts         | 5           | false     | delayed(minutes: 5)
        Last delay without refund        | 59          | false     | delayed(minutes: 59)
        First delay with refund          | 60          | false     | delayedWithRefund(minutes: 60)
        Cancelled whatever the delay     | {0, 90}     | true      | cancelled(next: '09:15')
        """)
    func decidesWhichNoticeADepartureGets(delayMinutes: Int, cancelled: Bool, notice: Notice) {
        let departure = Departure(
            scheduled: "08:15", destination: "Oslo", delayMinutes: delayMinutes,
            isCancelled: cancelled, nextDeparture: "09:15"
        )
        #expect(DelayNotice.notice(for: departure) == notice)
    }

    /// Wiring check: the text names the service and carries the notice chosen for the departure.
    @Test func wordsTheNoticeForTheDepartureOnTheBoard() {
        let departure = Departure(
            scheduled: "08:15", destination: "Oslo", delayMinutes: 75,
            isCancelled: false, nextDeparture: "09:15"
        )
        #expect(DelayNotice.text(for: departure) == """
            The 08:15 service to Oslo is delayed by about 75 minutes. \
            You can claim a refund of half your fare: apply on our website within 30 days of travel, \
            and keep your ticket until the claim is settled.
            """)
    }
}
