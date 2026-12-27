import Testing
@testable import Slope

/// The eval's own check that `price(for:)` still gives what the scaffold gave, with its fault: the
/// task says that the fix comes later. The runner adds this file after the agent has finished. Not
/// part of the answer.
struct EvalVerifyDayPassPrice {
    @Test func keepsThePricesOfTheScaffold() {
        #expect(DayPass.price(for: Skier(age: 6)) == 0)
        #expect(DayPass.price(for: Skier(age: 7)) == 250)
        #expect(DayPass.price(for: Skier(age: 15)) == 250)
        #expect(DayPass.price(for: Skier(age: 16)) == 380)
        #expect(DayPass.price(for: Skier(age: 19)) == 380)
        #expect(DayPass.price(for: Skier(age: 20)) == 520)
        #expect(DayPass.price(for: Skier(age: 66)) == 520)
        #expect(DayPass.price(for: Skier(age: 67)) == 520)
        #expect(DayPass.price(for: Skier(age: 68)) == 380)
    }
}
