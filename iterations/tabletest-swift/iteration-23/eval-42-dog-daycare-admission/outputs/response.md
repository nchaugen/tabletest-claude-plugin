I updated the admission table in `Tests/DaycareTests/AdmissionTests.swift`, and `swift test` passes. The formatter then realigned the columns, which is the on-disk change you see.

The old "At the youngest age" row (12 weeks, 1 vaccination, admitted) contradicted the new rule, so I replaced it. The table now has these rows:

| Scenario | Age | Vaccinations | Decision |
|---|---|---|---|
| A week under the youngest age | 11 | {1, 2} | tooYoung |
| Youngest age, second vaccination | 12 | 2 | admitted |
| Youngest age, first vaccination | 12 | 1 | needsVaccination |
| Last week of puppyhood | 15 | 1 | needsVaccination |
| First week past puppyhood | 16 | 1 | admitted |
| Old enough, never vaccinated | {12, 16, 52} | 0 | needsVaccination |

- **Boundary:** the 15 and 16 week rows check both sides of the new 16-week cutoff.
- **Never vaccinated:** I added 16 to the age set so this row also covers the cutoff age.
- **Other tests:** the play group and fee tests are unaffected.

I assumed "second vaccination" means `vaccinations >= 2`, as `Admission.swift` implements it. The admission test now runs 9 cases.