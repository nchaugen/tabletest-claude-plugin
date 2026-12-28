I updated the admission table in `Tests/DaycareTests/AdmissionTests.swift` for the new rule, and `swift test` passes.

The old row "At the youngest age | 12 | 1 | admitted" no longer holds under the new rule, so I changed it. The table now covers these cases:
- **11 weeks** with 1 or 2 vaccinations is `tooYoung`.
- **12 weeks** with 1 vaccination is `needsVaccination`, and with 2 it is `admitted`.
- **15 weeks** (the last week of the "under 16" range) with 1 vaccination is `needsVaccination`, and with 2 it is `admitted`.
- **16 weeks** with 1 vaccination is `admitted`, which is the boundary where the second vaccination stops being required.
- **52 weeks** with 1 vaccination is `admitted`.
- **0 vaccinations** at 12, 16 or 52 weeks is `needsVaccination`.

I didn't touch the play group and fee tests.

I assumed the rule means "under 16 weeks needs 2 vaccinations", and that anyone with more than the required number is still admitted. That matches the `Admission.swift` code and doc comment.