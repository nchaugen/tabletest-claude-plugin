import TableTest
import Testing
@testable import Departures

struct DelayNoticeTests {
    /// The decision behind the text: which notice a departure gets. The passengers' wording is
    /// generated from this notice, so the rule is tested here, not in the sentences.
    /// A cancelled departure ignores its delay, so the cancelled row varies it.
    @TableTest("""
        Scenario                      | Delay (minutes) | Cancelled | Next Departure | Notice?
        Punctual                      | 0               | false     | 10:45          | onTime
        Just under the delay minimum  | 4               | false     | 10:45          | onTime
        At the delay minimum          | 5               | false     | 10:45          | delayed(minutes: 5)
        Just under the refund minimum | 59              | false     | 10:45          | delayed(minutes: 59)
        At the refund minimum         | 60              | false     | 10:45          | delayedWithRefund(minutes: 60)
        Long past the refund minimum  | 185             | false     | 10:45          | delayedWithRefund(minutes: 185)
        Called off by traffic control | {0, 90}         | true      | 10:45          | cancelled(next: 10:45)
        """)
    func decidesTheNoticeForADeparture(delayMinutes: Int, isCancelled: Bool, nextDeparture: String, notice: Notice) {
        let departure = Departure(
            scheduled: "09:15", destination: "Bergen",
            delayMinutes: delayMinutes, isCancelled: isCancelled, nextDeparture: nextDeparture
        )
        #expect(DelayNotice.notice(for: departure) == notice)
    }

    /// Wiring check: the text names the service, and carries the decided notice's data.
    @Test func wordsTheNoticeOfADepartureForPassengers() {
        let departure = Departure(
            scheduled: "09:15", destination: "Bergen",
            delayMinutes: 75, isCancelled: false, nextDeparture: "10:45"
        )
        #expect(DelayNotice.text(for: departure) == """
            The 09:15 service to Bergen is delayed by about 75 minutes. \
            You can claim a refund of half your fare: apply on our website within 30 days of travel, \
            and keep your ticket until the claim is settled.
            """)
    }
}
