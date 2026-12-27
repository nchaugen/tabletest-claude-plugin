I wrote the tests in `Tests/MailroomTests/AddressLabelTests.swift` as one table, and all six rows pass under `swift test`. The file on disk is the formatter's re-aligned version, which only changed column spacing.

The table has columns for name, company, care-of name and whether the parcel is from abroad. The expected label is shown as a block of lines, one per line of the label, which is what the head of the mailroom will see in the HTML report. The rows are:

| Scenario | What it covers |
|---|---|
| Private recipient | A plain label with the name, street and postcode. |
| Recipient at a company | The company comes first and the name becomes "Att: …". |
| Recipient staying with host | The care-of name gets a "c/o " line below the name. |
| Company and host together | The order of the company, name and care-of lines. |
| Parcel posted abroad | "NO-" before the postcode, with NORWAY as the last line. |
| Company and host from abroad | All three rules at once. |

**Assumptions**
- I treated the company, care-of name and origin as contributions to one label rather than three separate rules. That is why they share one table, with rows that combine them. If you'd rather have one table per rule, the rows split cleanly.
- I didn't cover every combination of the three inputs (there are eight). The six rows cover each rule alone and the combinations that show ordering. For example, company with abroad and no care-of name isn't a row.
- I kept the name constant ("Kari Nordmann"), since the doc comment doesn't say it affects the layout.
- A blank company or care-of cell means the recipient has none.