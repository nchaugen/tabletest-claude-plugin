A test-local enum with `String` raw values reads the word, and builds the fixture from it.

**An output is a projection of the actual result** — the property of the result that the rule
decides, such as `review.signOffs`. Never compute the expectation from the inputs in the test. **An
enum result is not split into projections**: compare the whole case, written as Swift spells it (see
*Enums with Associated Values*).

**Cross the input columns to find the missing rows.** List the values of each input column, and look
at each combination. A combination with no row is a missing row, or a value set on a row that shows
the input does not matter.

Before — two whole prescriptions per row, and only the scenario name says what the nurse did:

```
Scenario                      | Ward           | Prescription On File   | Prescription On Screen | Sign-offs?
Dose raised on the ward       | general ward   | [paracetamol: 1 g x 4] | [paracetamol: 2 g x 4] | [secondNurse]
Dose raised in intensive care | intensive care | [paracetamol: 1 g x 4] | [paracetamol: 2 g x 4] | [secondNurse, pharmacist]
Drug stopped                  | general ward   | [paracetamol: 1 g x 4] |                        | [secondNurse]
```

After — the situation and the action are the columns:

```swift
/// Fixture: the standing order is paracetamol 1 g, four times a day.
struct MedicationChartReviewTests {
    enum Ward: String {
        case general = "general ward"
        case intensiveCare = "intensive care"

        var isIntensiveCare: Bool { self == .intensiveCare }
    }

    enum Change: String {
        case none = "no change"
        case raisesTheDose = "raises the dose"
        case lowersTheDose = "lowers the dose"
        case stopsTheDrug = "stops the drug"

        func applied(to order: MedicationOrder) -> MedicationOrder? {
            switch self {
            case .none: order
            case .raisesTheDose: order.withDose(grams: order.doseGrams * 2)
            case .lowersTheDose: order.withDose(grams: order.doseGrams / 2)
            case .stopsTheDrug: nil
            }
        }
    }

    static let standingOrder = MedicationOrder(drug: "paracetamol", doseGrams: 1, timesPerDay: 4)

    @TableTest("""
        Scenario                       | Ward                           | Change          | Sign-offs?
        Prescription unchanged         | {general ward, intensive care} | no change       | []
        Dose raised on a general ward  | general ward                   | raises the dose | [secondNurse]
        Dose raised in intensive care  | intensive care                 | raises the dose | [secondNurse, pharmacist]
        Dose lowered                   | {general ward, intensive care} | lowers the dose | [secondNurse]
        Drug stopped                   | {general ward, intensive care} | stops the drug  | [secondNurse]
        """)
    func asksForTheSignOffsAChangeNeeds(ward: Ward, change: Change, signOffs: [SignOff]) {
        let review = ChartReview(onFile: Self.standingOrder, onScreen: change.applied(to: Self.standingOrder),
                                 intensiveCare: ward.isIntensiveCare)
        #expect(review.signOffs == signOffs)
    }
}
```

The `switch` and the comparison with a case are members of the test-local enums, which build the
fixture. The test function has no branch, and no helper that takes the enum branches on it.
The value sets show that the ward does not change three of the outcomes. Crossing the two columns
finds every combination, so no row is missing.
