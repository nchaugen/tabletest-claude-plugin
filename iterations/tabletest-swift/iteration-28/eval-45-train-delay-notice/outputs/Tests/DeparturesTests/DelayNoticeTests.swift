import TableTest
import Testing
@testable import Departures

struct DelayNoticeTests {
    /// The notice text is chosen by the notice a departure gets, so this table tests that decision.
    /// Held fixed: a delay under 5 minutes counts as on time, and a delay of 60 minutes or more
    /// gives a refund. A cancelled departure is cancelled whatever its delay.
    @TableTest("Chooses the notice a departure gets", table: """
        Scenario                  | Delay Minutes | Cancelled | Next Departure     | Notice?
        Inside the grace period   | {0, 4}        | false     | {'10.45', '11.30'} | onTime
        Start of the middle tier  | 5             | false     | {'10.45', '11.30'} | delayed(minutes: 5)
        End of the middle tier    | 59            | false     | {'10.45', '11.30'} | delayed(minutes: 59)
        Start of the top tier     | 60            | false     | {'10.45', '11.30'} | delayedWithRefund(minutes: 60)
        Withdrawn, no delay       | 0             | true      | '11.30'            | cancelled(next: 11.30)
        Withdrawn, top-tier delay | 90            | true      | '10.45'            | cancelled(next: 10.45)
        """)
    func choosesTheNoticeADepartureGets(delayMinutes: Int, cancelled: Bool, nextDeparture: String, notice: Notice) {
        let departure = Departure(
            scheduled: "09.15", destination: "Leeds", delayMinutes: delayMinutes,
            isCancelled: cancelled, nextDeparture: nextDeparture
        )
        #expect(DelayNotice.notice(for: departure) == notice)
    }

    /// Wiring check: the text names the service and carries the delay of the notice it renders.
    /// The wording of each notice is not asserted sentence by sentence.
    @Test func textNamesTheServiceAndTheDelay() {
        let departure = Departure(
            scheduled: "09.15", destination: "Leeds", delayMinutes: 20,
            isCancelled: false, nextDeparture: "10.45"
        )
        #expect(DelayNotice.text(for: departure) == """
            The 09.15 service to Leeds is delayed by about 20 minutes. \
            We are sorry for the inconvenience, and we will update this notice as soon as we know more.
            """)
    }
}
