I updated the admission table in `Tests/DaycareTests/AdmissionTests.swift`, and `swift test` passes with all 3 tests (22 cases in total).

The old "At the youngest age" row (12 weeks, 1 vaccination, admitted) contradicted the new rule, so I replaced it. The table now has these rows:

| Scenario | Age (weeks) | Vaccinations | Decision |
|---|---|---|---|
| A week under the youngest age | 11 | 1 or 2 | tooYoung |
| Puppy with a single vaccination | 12 or 15 | 1 | needsVaccination |
| Puppy with a second vaccination | 12 or 15 | 2 | admitted |
| First week past the puppy stage | 16 | 1 | admitted |
| Old enough, never vaccinated | 12, 16 or 52 | 0 | needsVaccination |

- **Boundaries:** 12 and 15 weeks cover both ends of the puppy range. The 16-week row with 1 vaccination checks that the extra requirement stops at 16.
- **Case count:** the admission test went from 5 cases to 10.
- **Formatting:** I ran the project's table formatter, which also realigned the columns. I didn't touch the play-group and fee tests, because the rule change doesn't affect them.
- **Assumption:** I took "a second vaccination" to mean at least 2, which matches `vaccinations >= needed` in `Admission.swift`. Dogs with 3 or more vaccinations aren't tested separately.