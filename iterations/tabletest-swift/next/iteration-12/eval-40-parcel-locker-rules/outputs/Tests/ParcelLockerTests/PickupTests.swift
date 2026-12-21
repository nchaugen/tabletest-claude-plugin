import TableTest
import Testing
@testable import ParcelLocker

struct PickupTests {
    /// Rule: three wrong codes in a row block the parcel, and a blocked parcel stays blocked.
    ///
    /// The parcel is inside its pickup window in every row (delivered 10 hours ago); the window has
    /// its own table. `Wrong Codes In A Row` is the count before this attempt. A right code
    /// opens the locker unless the parcel is already blocked.
    @TableTest("""
        Scenario                      | Pickup Code | Wrong Codes In A Row | Code Typed         | Result?
        Right code, clean record      | 123456      | {0, 1, 2}            | 123456             | opens
        First wrong code              | 123456      | 0                    | {654321, 123457}   | wrongCode(attemptsLeft: 2)
        Second wrong code in a row    | 123456      | 1                    | {654321, 123457}   | wrongCode(attemptsLeft: 1)
        Third wrong code in a row     | 123456      | 2                    | {654321, 123457}   | blocked
        Parcel blocked earlier        | 123456      | 3                    | {654321, 123456}   | blocked
        """)
    func blocksTheParcelAfterThreeWrongCodes(
        pickupCode: String, wrongCodesInARow: Int, codeTyped: String, result: PickupResult
    ) throws {
        let parcel = Parcel(pickupCode: pickupCode, wrongCodesInARow: wrongCodesInARow, hoursSinceDelivery: 10)
        #expect(try Locker.pickUp(parcel, code: codeTyped) == result)
    }

    /// Rule: the parcel can be picked up for up to 72 hours after delivery, so 72 hours is still
    /// inside the window. Past it the courier takes the parcel back to the depot, whatever code is
    /// typed and whatever the record of wrong codes, also for a parcel that was blocked.
    ///
    /// Assumption: `Hours Since Delivery` counts whole hours, as the parcel does, so 73 is the first
    /// value past the window.
    @TableTest("""
        Scenario                    | Pickup Code | Hours Since Delivery | Wrong Codes In A Row | Code Typed       | Result?
        Last hour of the window     | 123456      | 72                   | 0                    | 123456           | opens
        First hour past the window  | 123456      | 73                   | {0, 1, 2, 3}         | {123456, 654321} | returnedToDepot
        """)
    func returnsTheParcelToTheDepotAfter72Hours(
        pickupCode: String, hoursSinceDelivery: Int, wrongCodesInARow: Int, codeTyped: String, result: PickupResult
    ) throws {
        let parcel = Parcel(
            pickupCode: pickupCode, wrongCodesInARow: wrongCodesInARow, hoursSinceDelivery: hoursSinceDelivery
        )
        #expect(try Locker.pickUp(parcel, code: codeTyped) == result)
    }
}
