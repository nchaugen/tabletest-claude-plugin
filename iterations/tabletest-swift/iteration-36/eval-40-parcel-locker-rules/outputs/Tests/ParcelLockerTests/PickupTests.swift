import TableTest
import Testing
@testable import ParcelLocker

struct PickupTests {
    /// Fixture: the parcel's pickup code is 123456, and the recipient types one code.
    ///
    /// Assumptions: a parcel with three wrong codes already behind it is blocked for any code, and
    /// the third wrong code in a row is itself answered with `blocked`, not `wrongCode`. The
    /// window has not ended, which the hours column shows at both its ends.
    @TableTest("Refuses a wrong code and blocks the parcel on the third in a row", table: """
        Scenario                          | Pickup Code | Typed Code       | Wrong Codes In A Row | Hours Since Delivery | Wrong Codes To Block (Policy) | Result?
        Right code with attempts to spare | 123456      | 123456           | {0, 1, 2}            | {0, 72}              | 3                             | opens
        First wrong code                  | 123456      | {654321, 123457} | 0                    | {0, 72}              | 3                             | wrongCode(attemptsLeft: 2)
        Second wrong code in a row        | 123456      | {654321, 123457} | 1                    | {0, 72}              | 3                             | wrongCode(attemptsLeft: 1)
        Third wrong code in a row         | 123456      | {654321, 123457} | 2                    | {0, 72}              | 3                             | blocked
        Three wrong codes already typed   | 123456      | {123456, 654321} | 3                    | {0, 72}              | 3                             | blocked
        """)
    func refusesAWrongCodeAndBlocksTheParcelOnTheThird(
        pickupCode: String, typedCode: String, wrongCodesInARow: Int, hoursSinceDelivery: Int,
        wrongCodesToBlock: Int, result: PickupResult
    ) throws {
        #expect(Locker.wrongCodesToBlock == wrongCodesToBlock)
        let parcel = Parcel(
            pickupCode: pickupCode, wrongCodesInARow: wrongCodesInARow, hoursSinceDelivery: hoursSinceDelivery)
        #expect(try Locker.pickUp(parcel, code: typedCode) == result)
    }

    /// Fixture: the parcel's pickup code is 123456. Hours are whole hours since delivery, and the
    /// window is inclusive: 72 hours is still inside it.
    ///
    /// Assumption (open question for the product owner): when the window has ended, the depot
    /// message wins over a block, because the courier has taken the parcel away.
    @TableTest("Returns an expired parcel to the depot whatever code is typed", table: """
        Scenario                               | Pickup Code | Typed Code       | Wrong Codes In A Row | Hours Since Delivery | Pickup Window Hours (Policy) | Result?
        Last hour of the window                | 123456      | 123456           | 0                    | 72                   | 72                           | opens
        Window ended, whatever happened before | 123456      | {123456, 654321} | {0, 1, 2, 3}         | 73                   | 72                           | returnedToDepot
        """)
    func returnsAnExpiredParcelToTheDepot(
        pickupCode: String, typedCode: String, wrongCodesInARow: Int, hoursSinceDelivery: Int,
        pickupWindowHours: Int, result: PickupResult
    ) throws {
        #expect(Locker.pickupWindowHours == pickupWindowHours)
        let parcel = Parcel(
            pickupCode: pickupCode, wrongCodesInARow: wrongCodesInARow, hoursSinceDelivery: hoursSinceDelivery)
        #expect(try Locker.pickUp(parcel, code: typedCode) == result)
    }
}
