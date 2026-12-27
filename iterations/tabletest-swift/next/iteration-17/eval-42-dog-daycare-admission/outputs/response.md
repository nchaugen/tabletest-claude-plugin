I've updated the admission table in `Tests/DaycareTests/AdmissionTests.swift`, and `swift test` passes (14 cases in that table). The edit and the formatter's column alignment are the only changes, and I'm not doing anything further.

**What changed:** The old row "At the youngest age | 12 | 1 | admitted" was no longer true, since a 12-week-old with one vaccination now needs a second one. I replaced the table's rows with one row per age tier, using value sets whose members are the tier's first and last weeks (12 and 15 for puppies, 16 and 52 for adults):

| Row | Age (weeks) | Vaccinations | Decision |
|---|---|---|---|
| A week under the youngest age | 11 | 1 or 2 | `tooYoung` |
| Puppy with the first vaccination | 12 or 15 | 1 | `needsVaccination` |
| Puppy with the second vaccination | 12 or 15 | 2 | `admitted` |
| Adult with the first vaccination | 16 or 52 | 1 | `admitted` |
| Adult with a booster | 16 or 52 | 2 | `admitted` |
| Old enough, never vaccinated | 12, 15, 16 or 52 | 0 | `needsVaccination` |

Weeks 15 and 16 are each tested with one vaccination, so the new cut-off is checked from both sides.

**Assumptions:**
- **"Under 16 weeks"** means ages 12 to 15, as in `Admission.decision`. A dog below 12 weeks is still `tooYoung` whatever its vaccinations.
- **Thresholds as columns:** I did not add 12, 16 or the needed vaccination count as columns. `Admission.swift` hardcodes them rather than exposing constants, so a column would have no constant to assert against. If you extract them, the table should gain them as columns.
- **Other tests:** I left the play-group and fee tables alone. The play-group test uses a 52-week dog with one vaccination, which is still admitted.