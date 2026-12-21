import TableTest
import Testing
@testable import ParcelLocker

/// Pickup rules of the parcel locker. Each table is one rule; the other rules' inputs are held at a
/// valid value (a parcel delivered 10 hours ago, a code not yet misses-counted).
///
/// Assumptions where the description is silent:
/// - `Wrong Codes In A Row` counts the wrong codes *before* this attempt. The third wrong code in a
///   row is therefore answered with `blocked`, not with `wrongCode(attemptsLeft: 0)`.
/// - A code that is not the pickup code, including one with too few digits, is a wrong code.
/// - "Up to 72 hours" is inclusive: 72 whole hours after delivery the parcel can still be picked up.
/// - An expired parcel is returned to the depot even when it was also blocked.
struct PickupTests {
    /// A wrong code is refused with the attempts left; the right code opens the locker and
    /// does not count against the recipient, also after earlier wrong codes.
    @TableTest("""
        Scenario                  | Pickup Code | Wrong Codes In A Row | Code Typed | Result?
        Attempt 1, code matches   | 482913      | 0                    | 482913     | opens
        Attempt 3, code matches   | 482913      | 2                    | 482913     | opens
        Attempt 1, other code     | 482913      | 0                    | 482915     | wrongCode(attemptsLeft: 2)
        Attempt 1, short code     | 482913      | 0                    | 48291      | wrongCode(attemptsLeft: 2)
        Attempt 2, other code     | 482913      | 1                    | 482915     | wrongCode(attemptsLeft: 1)
        Attempt 3, other code     | 482913      | 2                    | 482915     | blocked
        """)
    func refusesAWrongCodeAndCountsTheAttemptsLeft(
        pickupCode: String, wrongCodesInARow: Int, codeTyped: String, result: PickupResult
    ) throws {
        let parcel = Parcel(pickupCode: pickupCode, wrongCodesInARow: wrongCodesInARow, hoursSinceDelivery: 10)
        #expect(try Locker.pickUp(parcel, code: codeTyped) == result)
    }

    /// Once three wrong codes have been typed in a row, nothing the recipient types opens the locker.
    @TableTest("""
        Scenario                 | Pickup Code | Wrong Codes In A Row | Code Typed       | Result?
        Third attempt used up      | 482913      | 3                    | {482913, 482915} | blocked
        """)
    func keepsABlockedParcelBlocked(
        pickupCode: String, wrongCodesInARow: Int, codeTyped: String, result: PickupResult
    ) throws {
        let parcel = Parcel(pickupCode: pickupCode, wrongCodesInARow: wrongCodesInARow, hoursSinceDelivery: 10)
        #expect(try Locker.pickUp(parcel, code: codeTyped) == result)
    }

    /// After the pickup window the parcel goes back to the depot, whatever code is typed and whether or
    /// not the parcel was blocked. Within the window the code decides (see the tables above).
    /// The window length is shown as a column; the locker is not given it, so it is not asserted.
    @TableTest("""
        Scenario               | Pickup Code | Hours Since Delivery | Pickup Window (hours) | Wrong Codes In A Row | Code Typed       | Result?
        Last hour of window    | 482913      | 72                   | 72                    | 0                    | 482913           | opens
        First hour past window | 482913      | 73                   | 72                    | {0, 1, 2, 3}         | {482913, 482915} | returnedToDepot
        """)
    func closesThePickupWindow72HoursAfterDelivery(
        pickupCode: String, hoursSinceDelivery: Int, pickupWindowHours: Int,
        wrongCodesInARow: Int, codeTyped: String, result: PickupResult
    ) throws {
        let parcel = Parcel(
            pickupCode: pickupCode, wrongCodesInARow: wrongCodesInARow, hoursSinceDelivery: hoursSinceDelivery)
        #expect(try Locker.pickUp(parcel, code: codeTyped) == result)
    }
}
