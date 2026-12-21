import TableTest
import Testing
@testable import ParcelLocker

struct PickupTests {
    /// A parcel that is still inside its pickup window (delivered 24 hours ago).
    /// The recipient has three attempts: the third wrong code in a row blocks the parcel,
    /// and a right code before that opens the locker.
    ///
    /// Assumption: `wrongCodesInARow` of 3 is how a blocked parcel shows up on the `Parcel`.
    @TableTest("""
        Scenario                         | Wrong Codes In A Row | Pickup Code | Code Typed       | Result?
        Before the third mistake         | {0, 1, 2}            | 482913      | 482913           | opens
        First mistake                    | 0                    | 482913      | 000000           | wrongCode(attemptsLeft: 2)
        Second mistake                   | 1                    | 482913      | 000000           | wrongCode(attemptsLeft: 1)
        Third mistake in a row           | 2                    | 482913      | 000000           | blocked
        Already blocked, any code typed  | 3                    | 482913      | {482913, 000000} | blocked
        """)
    func answersACodeFromTheRecipient(
        wrongCodesInARow: Int, pickupCode: String, codeTyped: String, result: PickupResult
    ) throws {
        let parcel = Parcel(pickupCode: pickupCode, wrongCodesInARow: wrongCodesInARow, hoursSinceDelivery: 24)
        #expect(try Locker.pickUp(parcel, code: codeTyped) == result)
    }

    /// The recipient has made no mistakes yet, so the only thing that varies is the age of the parcel.
    /// Assumption: `hoursSinceDelivery` is whole hours, and exactly 72 is still inside the window.
    /// The window length is shown as a column; the locker takes only the hours, so the column is not passed on.
    @TableTest("""
        Scenario                    | Hours Since Delivery | Pickup Window (hours) | Pickup Code | Code Typed       | Result?
        Last hour of the window     | 72                   | 72                    | 482913      | 482913           | opens
        First hour after the window | 73                   | 72                    | 482913      | {482913, 000000} | returnedToDepot
        """)
    func sendsAnOverdueParcelBackToTheDepot(
        hoursSinceDelivery: Int, pickupWindow _: Int, pickupCode: String, codeTyped: String, result: PickupResult
    ) throws {
        let parcel = Parcel(pickupCode: pickupCode, wrongCodesInARow: 0, hoursSinceDelivery: hoursSinceDelivery)
        #expect(try Locker.pickUp(parcel, code: codeTyped) == result)
    }

    /// Open question for the product owner: the rules do not say what a parcel that is both blocked
    /// and overdue gets. Assumption: the depot message wins, because the parcel is no longer in the
    /// locker. Without it, a code that would be the third mistake could still block an overdue parcel.
    @TableTest("""
        Scenario                         | Hours Since Delivery | Wrong Codes In A Row | Pickup Code | Code Typed       | Result?
        Overdue with attempts used up    | 73                   | {2, 3}               | 482913      | {482913, 000000} | returnedToDepot
        """)
    func answersAnOverdueParcelBeforeCheckingTheCode(
        hoursSinceDelivery: Int, wrongCodesInARow: Int, pickupCode: String, codeTyped: String, result: PickupResult
    ) throws {
        let parcel = Parcel(
            pickupCode: pickupCode, wrongCodesInARow: wrongCodesInARow, hoursSinceDelivery: hoursSinceDelivery)
        #expect(try Locker.pickUp(parcel, code: codeTyped) == result)
    }
}
