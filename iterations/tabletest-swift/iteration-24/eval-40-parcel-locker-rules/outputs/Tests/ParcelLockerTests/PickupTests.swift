import TableTest
import Testing
@testable import ParcelLocker

/// Tests for the pickup step of the parcel lockers.
///
/// Assumptions where the rules leave room:
/// - `wrongCodesInARow` counts the wrong codes given *before* the code now typed.
/// - A parcel with three wrong codes in a row is blocked.
/// - "Up to 72 hours" includes the 72nd whole hour; the first whole hour past it is 73.
/// - A parcel past the pickup period is gone from the locker, so the courier's return
///   takes precedence over a block (see `sendsAnExpiredParcelBackWhateverItsAttempts`).
struct PickupTests {
    /// Held fixed: the parcel is 10 hours old, well inside the pickup period.
    @TableTest("""
        Scenario                  | Pickup Code | Code Typed       | Wrong Codes In A Row | Result?
        Right code                | 482913      | 482913           | {0, 1, 2}            | opens
        First wrong code          | 482913      | 482914           | 0                    | wrongCode(attemptsLeft: 2)
        Second wrong code         | 482913      | 482914           | 1                    | wrongCode(attemptsLeft: 1)
        Third wrong code          | 482913      | 482914           | 2                    | blocked
        Three wrong codes already | 482913      | {482913, 482914} | 3                    | blocked
        """)
    func answersATypedCodeFromTheWrongCodesSoFar(
        pickupCode: String, codeTyped: String, wrongCodesInARow: Int, result: PickupResult
    ) throws {
        let parcel = Parcel(pickupCode: pickupCode, wrongCodesInARow: wrongCodesInARow, hoursSinceDelivery: 10)
        #expect(try Locker.pickUp(parcel, code: codeTyped) == result)
    }

    /// Held fixed: no wrong code has been given before.
    @TableTest("""
        Scenario                   | Pickup Code | Code Typed       | Pickup Period (hours) | Hours Since Delivery | Result?
        Inside the pickup period   | 482913      | 482913           | 72                    | {0, 72}              | opens
        First hour past the period | 482913      | {482913, 482914} | 72                    | 73                   | returnedToDepot
        """)
    func sendsAParcelBackToTheDepotAfterThePickupPeriod(
        pickupCode: String, codeTyped: String, pickupPeriod: Int, hoursSinceDelivery: Int, result: PickupResult
    ) throws {
        let parcel = Parcel(pickupCode: pickupCode, wrongCodesInARow: 0, hoursSinceDelivery: hoursSinceDelivery)
        #expect(try Locker.pickUp(parcel, code: codeTyped) == result)
    }

    /// Where the two rules meet, the depot return wins: the parcel is no longer in the locker.
    @TableTest("""
        Scenario                        | Pickup Code | Code Typed       | Wrong Codes In A Row | Hours Since Delivery | Result?
        Blocked before the period ended | 482913      | {482913, 482914} | 3                    | 73                   | returnedToDepot
        Wrong code on the last attempt  | 482913      | 482914           | 2                    | 73                   | returnedToDepot
        """)
    func sendsAnExpiredParcelBackWhateverItsAttempts(
        pickupCode: String, codeTyped: String, wrongCodesInARow: Int, hoursSinceDelivery: Int, result: PickupResult
    ) throws {
        let parcel = Parcel(pickupCode: pickupCode, wrongCodesInARow: wrongCodesInARow, hoursSinceDelivery: hoursSinceDelivery)
        #expect(try Locker.pickUp(parcel, code: codeTyped) == result)
    }
}
