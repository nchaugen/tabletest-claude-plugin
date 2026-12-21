I updated the admission table in `Tests/DaycareTests/AdmissionTests.swift` for the new rule, and `swift test` passes.

**What changed**
- The old row "12 weeks, 1 vaccination → admitted" was wrong under the new rule. It is now `needsVaccination`.
- I added rows for 12 weeks with 2 vaccinations (admitted) and for 15 weeks with 1 vaccination (`needsVaccination`) and with 2 (admitted).
- I added a row for 16 weeks with 1 vaccination (admitted), since 16 is where the extra requirement stops.
- I added an adult row, 52 weeks with 1 vaccination (admitted).
- The never-vaccinated row now covers ages 12, 16 and 52. The 11-week `tooYoung` row is unchanged.

The other tests, play group and fee, weren't affected. The play-group test uses an adult dog (52 weeks, 1 vaccination), who is still admitted.

The new rows make some table columns uneven. The 15-week second-vaccination row is slightly wider than the others, and `{12, 16, 52}` sits tight against its separator. The parser accepts both, but you may want to realign them.