Before — two whole prescriptions per row, and only the scenario name says what the nurse did:

```
Scenario                      | Ward           | Prescription On File   | Prescription On Screen | Sign-offs?
Dose raised on the ward       | general ward   | [paracetamol: 1 g x 4] | [paracetamol: 2 g x 4] | [secondNurse]
Dose raised in intensive care | intensive care | [paracetamol: 1 g x 4] | [paracetamol: 2 g x 4] | [secondNurse, pharmacist]
Drug stopped                  | general ward   | [paracetamol: 1 g x 4] |                        | [secondNurse]
```

After — the situation and the action are the columns:

```java
// Fixture: the standing order is paracetamol 1 g, four times a day.
@TableTest("""
    Scenario                      | Ward                           | Change          | Sign-offs?
    Prescription unchanged        | {general ward, intensive care} | no change       | []
    Dose raised on a general ward | general ward                   | raises the dose | [secondNurse]
    Dose raised in intensive care | intensive care                 | raises the dose | [secondNurse, pharmacist]
    Dose lowered                  | {general ward, intensive care} | lowers the dose | [secondNurse]
    Drug stopped                  | {general ward, intensive care} | stops the drug  | [secondNurse]
    """)
void asksForTheSignOffsAChangeNeeds(Ward ward, Change change, List<SignOff> signOffs) { ... }
```

A converter reads each word: `raises the dose` becomes the change it names, applied to the standing
order. The value sets show that the ward does not change three of the outcomes.
