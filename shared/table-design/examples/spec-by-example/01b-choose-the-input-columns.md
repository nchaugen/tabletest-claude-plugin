Before — two whole prescriptions per row, and only the scenario name says what the nurse did:

| Scenario                      | Ward           | Prescription On File | Prescription On Screen | Sign-offs?               |
|-------------------------------|----------------|----------------------|------------------------|--------------------------|
| Dose raised on the ward       | general ward   | paracetamol 1 g x 4  | paracetamol 2 g x 4    | second nurse             |
| Dose raised in intensive care | intensive care | paracetamol 1 g x 4  | paracetamol 2 g x 4    | second nurse, pharmacist |
| Drug stopped                  | general ward   | paracetamol 1 g x 4  |                        | second nurse             |

After — the situation and the action are the columns. The standing order is paracetamol 1 g, four
times a day:

| Scenario                      | Ward                           | Change          | Sign-offs?               |
|-------------------------------|--------------------------------|-----------------|--------------------------|
| Prescription unchanged        | {general ward, intensive care} | no change       | none                     |
| Dose raised on a general ward | general ward                   | raises the dose | second nurse             |
| Dose raised in intensive care | intensive care                 | raises the dose | second nurse, pharmacist |
| Dose lowered                  | {general ward, intensive care} | lowers the dose | second nurse             |
| Drug stopped                  | {general ward, intensive care} | stops the drug  | second nurse             |

The value sets show that the ward does not change three of the outcomes.
