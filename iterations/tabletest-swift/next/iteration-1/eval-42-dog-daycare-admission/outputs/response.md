I updated the admission table in `Tests/DaycareTests/AdmissionTests.swift` for the new rule, and all tests pass.

- **Changed row:** "At the youngest age" (12 weeks, 1 vaccination) used to expect `admitted`. It now expects `needsVaccination`, since a puppy under 16 weeks needs two vaccinations.
- **New rows:**
  - 12 weeks with 2 vaccinations is `admitted`.
  - 15 weeks with 1 vaccination is `needsVaccination`.
  - 15 weeks with 2 vaccinations is `admitted`.
  - 16 weeks with 1 vaccination is `admitted`, which covers the cutoff.
  - 52 weeks with 1 vaccination is `admitted`.
- **Extended row:** "Never vaccinated" now covers ages 12, 15, 16 and 52.
- **Left alone:** the play-group and fee tests, which the rule doesn't touch. The play-group test builds its dog at 52 weeks with 1 vaccination, which is still admitted.

The last row's cells aren't column-aligned, because the value set is wider than the column. It parses and passes. I didn't run `tabletest-format`, so run it if you want the table tidied.