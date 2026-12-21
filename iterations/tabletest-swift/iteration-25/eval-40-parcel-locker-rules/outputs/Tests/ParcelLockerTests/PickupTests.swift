import TableTest
import Testing
@testable import ParcelLocker

struct PickupTests {
    /// Decision made when the parcel is still inside its pickup window.
    ///
    /// The recipient's code is the six-digit code from the text message. Any typed code that is not
    /// exactly that code is wrong, whether other digits, too short, too long or not digits at all.
    /// The wrong codes in a row are the ones given since the last right code, so a right code never
    /// needs a count of its own. Three wrong codes in a row block the parcel.
    ///
    /// Assumption: `Locker.pickUp` is a pure decision. It returns the outcome and does not return
    /// the parcel's new count, so the count after the attempt is not tested here.
    @TableTest("Opens, refuses or blocks the parcel from the code typed and the wrong codes so far", table: """
        Scenario                          | Pickup Code | Code Typed                        | Wrong Codes In A Row | Hours Since Delivery | Result?
        First try with the right code     | 483920      | 483920                            | 0                    | 12                   | opens
        Right code before the limit       | 483920      | 483920                            | {0, 1, 2}            | 12                   | opens
        First miss                        | 483920      | {112233, 48392, 4839201, abcdef}  | 0                    | 12                   | wrongCode(attemptsLeft: 2)
        Second miss in a row              | 483920      | 112233                            | 1                    | 12                   | wrongCode(attemptsLeft: 1)
        Miss that reaches the limit       | 483920      | 112233                            | 2                    | 12                   | blocked
        Limit already reached             | 483920      | {483920, 112233}                  | 3                    | 12                   | blocked
        """)
    func decidesPickupFromTheCodeTyped(
        pickupCode: String, codeTyped: String, wrongCodesInARow: Int, hoursSinceDelivery: Int, result: PickupResult
    ) throws {
        let parcel = Parcel(
            pickupCode: pickupCode, wrongCodesInARow: wrongCodesInARow, hoursSinceDelivery: hoursSinceDelivery)
        #expect(try Locker.pickUp(parcel, code: codeTyped) == result)
    }

    /// Decision made from the time since delivery. The pickup window is 72 hours; the locker is not
    /// given it, so it is stated here as a column.
    ///
    /// Assumptions: the hour count is whole hours, and hour 72 is still inside the window (up to 72
    /// hours), so hour 73 is the first one past it. Once the window has passed, the depot wins over
    /// everything else, also over a parcel that was blocked: the courier has taken it back.
    @TableTest("Returns an overdue parcel to the depot whatever code is typed", table: """
        Scenario                           | Pickup Code | Code Typed       | Wrong Codes In A Row | Hours Since Delivery | Pickup Window (hours) | Result?
        Delivery day up to the last hour   | 483920      | 483920           | 0                    | {0, 72}              | 72                    | opens
        First hour past the window         | 483920      | {483920, 112233} | {0, 1, 2}            | 73                   | 72                    | returnedToDepot
        Past the window with limit reached | 483920      | {483920, 112233} | 3                    | 73                   | 72                    | returnedToDepot
        """)
    func returnsAnOverdueParcelToTheDepot(
        pickupCode: String, codeTyped: String, wrongCodesInARow: Int, hoursSinceDelivery: Int,
        pickupWindowHours: Int, result: PickupResult
    ) throws {
        let parcel = Parcel(
            pickupCode: pickupCode, wrongCodesInARow: wrongCodesInARow, hoursSinceDelivery: hoursSinceDelivery)
        #expect(try Locker.pickUp(parcel, code: codeTyped) == result)
    }
}
