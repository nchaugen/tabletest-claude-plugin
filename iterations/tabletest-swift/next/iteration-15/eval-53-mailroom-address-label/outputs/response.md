I wrote the tests in `Tests/MailroomTests/AddressLabelTests.swift` as one `@TableTest`, `writesTheLinesOfAParcelLabel`, and all six rows pass under `swift test`. The file on disk now has the table aligned by the formatter. I didn't touch the formatted version.

I used one table because company, care-of and abroad each add lines to a single label. The head of the mailroom can see them combine in the rows.

| Scenario | What it shows |
|---|---|
| Private recipient | Name, street and postcode only |
| Recipient at a firm | Company is the first line and the name becomes `Att: …` |
| Recipient staying with a host | A `c/o …` line below the name |
| Firm's recipient staying with host | Company and care-of together, with `c/o` below the `Att:` line |
| Private recipient from abroad | `NO-` before the postcode and `NORWAY` as the last line |
| Firm's recipient from abroad | Every optional line at once |

- **Columns:** the columns are Name, Company, Care Of and From Abroad, with the label as the expected result. A blank Company or Care Of means the recipient has none.
- **Report layout:** the label column uses `@ColumnRole(.lines)`, so the report shows it as a block of text, one line per row, as it would print on the parcel.
- **Held constant:** the doc comment says the street and postcode are the same on every label.
- **Assumptions:** the names are made up (Kari Nilsen, Ola Hansen, Fjord AS, Per Berg). I read "from top to bottom" in the doc comment as an ordered list, so line order is checked.
- **Coverage:** I kept to one row per distinct outcome. The abroad suffix is checked with and without the other optional lines. I didn't cross every combination, because the abroad rule doesn't depend on company or care-of.