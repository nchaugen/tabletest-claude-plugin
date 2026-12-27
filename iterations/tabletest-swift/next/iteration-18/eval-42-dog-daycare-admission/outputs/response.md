I updated the admission table in `Tests/DaycareTests/AdmissionTests.swift`, and `swift test` passes (all 3 tests, 10 rows in the admission table).

The old row "At the youngest age | 12 | 1 | admitted" no longer holds, since a 12-week-old now needs a second vaccination. I replaced it and added rows for the new 16-week boundary:

| Scenario | Age | Vaccinations | Decision |
|---|---|---|---|
| A week under the youngest age | 11 | {1, 2} | tooYoung |
| Youngest age, first vaccination only | 12 | 1 | needsVaccination |
| Youngest age, second vaccination given | 12 | 2 | admitted |
| A week under the adult age, one shot | 15 | 1 | needsVaccination |
| A week under the adult age, two shots | 15 | 2 | admitted |
| At the adult age | 16 | 1 | admitted |
| Old enough, never vaccinated | {12, 16, 52} | 0 | needsVaccination |

I made two assumptions:
- **Under 16 weeks:** I read "under 16 weeks" as `ageWeeks < 16`, which matches the code. So 15 weeks needs two vaccinations and 16 weeks needs one.
- **Names and scope:** The scenario names are my own wording. The play-group and fee tables don't depend on this rule, so I left them alone.