import TableTest
import Testing
@testable import ParcelLocker

struct PickupTests {
    /// Fixture: the parcel was delivered 24 hours ago, well inside the 72-hour pickup window.
    /// A code that differs from the pickup code in one digit, in length or in both counts as wrong.
    /// Assumption: the third wrong code in a row blocks the parcel and is itself answered with
    /// `blocked`, not with `wrongCode(attemptsLeft: 0)`.
    @TableTest("""
        Scenario                    | Wrong Codes In A Row | Pickup Code | Code Typed               | Result?
        Right code before the limit | {0, 1, 2}            | 482916      | 482916                   | opens
        First wrong code            | 0                    | 482916      | {482961, 48291, 4829160} | wrongCode(attemptsLeft: 2)
        Second wrong code in a row  | 1                    | 482916      | {482961, 48291, 4829160} | wrongCode(attemptsLeft: 1)
        Third wrong code in a row   | 2                    | 482916      | {482961, 48291, 4829160} | blocked
        Limit already reached       | 3                    | 482916      | {482916, 482961}         | blocked
        """)
    func countsWrongCodesTowardsBlockingTheParcel(
        wrongCodesInARow: Int, pickupCode: String, codeTyped: String, result: PickupResult
    ) throws {
        let parcel = Parcel(pickupCode: pickupCode, wrongCodesInARow: wrongCodesInARow, hoursSinceDelivery: 24)
        #expect(try Locker.pickUp(parcel, code: codeTyped) == result)
    }

    /// Fixture: the pickup code is 482916; a wrong code is 482961.
    /// The window is 72 hours after delivery. Assumption: a parcel past the window goes back to the
    /// depot even when it is blocked or has wrong codes on record, so the depot answer takes
    /// precedence over the code check.
    @TableTest("""
        Scenario                   | Hours Since Delivery | Wrong Codes In A Row | Code Typed       | Result?
        Last hour of the window    | 72                   | 0                    | 482916           | opens
        First hour past the window | 73                   | {0, 1, 2, 3}         | {482916, 482961} | returnedToDepot
        """)
    func returnsTheParcelToTheDepotAfterSeventyTwoHours(
        hoursSinceDelivery: Int, wrongCodesInARow: Int, codeTyped: String, result: PickupResult
    ) throws {
        let parcel = Parcel(pickupCode: "482916", wrongCodesInARow: wrongCodesInARow, hoursSinceDelivery: hoursSinceDelivery)
        #expect(try Locker.pickUp(parcel, code: codeTyped) == result)
    }
}
