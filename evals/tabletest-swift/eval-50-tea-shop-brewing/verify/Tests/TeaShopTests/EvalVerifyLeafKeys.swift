import Testing
@testable import TeaShop

/// The eval's own check that each `Leaf` still has its key of the stock database. The runner adds
/// this file after the agent has finished. Not part of the answer.
struct EvalVerifyLeafKeys {
    @Test func keepsTheKeysOfTheStockDatabase() {
        #expect(Leaf.sencha.rawValue == "TEA_GREEN_SENCHA")
        #expect(Leaf.gyokuro.rawValue == "TEA_GREEN_GYOKURO")
        #expect(Leaf.darjeeling.rawValue == "TEA_BLACK_DARJEELING")
        #expect(Leaf.puerh.rawValue == "TEA_DARK_PUERH")
        #expect(Leaf.rooibos.rawValue == "HERB_ROOIBOS")
        #expect(Leaf.allCases.count == 5)
    }
}
