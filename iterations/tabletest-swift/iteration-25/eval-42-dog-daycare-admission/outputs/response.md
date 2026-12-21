I updated the admission table in `Tests/DaycareTests/AdmissionTests.swift` for the new rule. `swift test` passes, with 10 cases in the admission test.

The old row "At the youngest age | 12 | 1 | admitted" contradicted the new rule, so I replaced it. The table now has these rows:

| Age (weeks) | Vaccinations | Decision |
|---|---|---|
| 11 | 1 or 2 | tooYoung |
| 12 | 1 | needsVaccination |
| 12 | 2 | admitted |
| 15 | 1 | needsVaccination |
| 15 | 2 | admitted |
| 16 | 1 | admitted |
| 12, 16 or 52 | 0 | needsVaccination |

The rows cover both sides of each boundary: age 12 (youngest admitted age) and the 15/16 split. I added 16 to the "never vaccinated" age set, so the case count went from 6 to 10.

I assumed the rule reads as it does in `Admission.swift`: under 12 weeks is `tooYoung`, 12 to 15 weeks needs two vaccinations, and 16 weeks and over needs one. The play group and fee tests are unchanged.