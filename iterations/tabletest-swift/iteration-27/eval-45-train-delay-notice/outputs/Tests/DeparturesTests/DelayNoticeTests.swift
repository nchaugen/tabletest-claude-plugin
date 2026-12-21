import TableTest
import Testing
@testable import Departures

/// `DelayNotice.text(for:)` renders wording, so the rule is tested where it is decided:
/// `DelayNotice.notice(for:)` returns the key of the notice, and the wording is checked once through
/// `text(for:)` as wiring. The fixture is the 09:15 service to Bergen, with the next one at 10:45.
struct DelayNoticeTests {
    /// A delay under 5 minutes counts as on time, and a delay of 60 minutes or more gives a refund.
    /// A cancelled departure points to the next departure, whatever its delay.
    @TableTest("""
        Scenario                       | Delay (minutes) | Cancelled | Notice?
        Under the delay threshold      | {0, 4}          | false     | onTime
        First delay that is reported   | 5               | false     | delayed(minutes: 5)
        Last delay without refund      | 59              | false     | delayed(minutes: 59)
        First delay with refund        | 60              | false     | delayedWithRefund(minutes: 60)
        Long delay                     | 180             | false     | delayedWithRefund(minutes: 180)
        Cancelled, however late it was | {0, 30, 90}     | true      | cancelled(next: 10:45)
        """)
    func decidesTheNoticeForADeparture(delayMinutes: Int, cancelled: Bool, notice: Notice) {
        let departure = Departure(
            scheduled: "09:15", destination: "Bergen", delayMinutes: delayMinutes,
            isCancelled: cancelled, nextDeparture: "10:45"
        )
        #expect(DelayNotice.notice(for: departure) == notice)
    }

    /// Wiring check: the text names the service and carries the data of the notice.
    @Test func textNamesTheServiceAndCarriesTheDelay() {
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
