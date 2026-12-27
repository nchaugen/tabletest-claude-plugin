I wrote the tests in `Tests/MailroomTests/AddressLabelTests.swift`. `swift test` passes: 4 tests, 8 cases. The change on disk is the table formatter's column alignment, and I've kept it.

The head of the mailroom reads the tables in the report, so I put the rules in the tables. Each expected label is a list of lines, top to bottom, so the order is checked.

| Table title | What it shows |
|---|---|
| Puts the company first and the name below it | The company is line 1 and the name becomes "Att: …". It also shows a label without a company. |
| Adds a care-of line below the name | "c/o …" is a line of its own. It also shows a label without a care-of. |
| Marks a label for a parcel from abroad with NO- and NORWAY | "NO-" goes before the postcode and NORWAY is the last line. It also shows a parcel sent within Norway. |
| Keeps the care-of line below the name when a label has every part | With company and care-of, "c/o" sits below the "Att:" line, not below the company. A second row adds from-abroad, so NORWAY stays last. |

**Assumptions**
- **Separate tables:** I gave each optional part its own table, because the three rules are independent. The last table is the only one that shows them together.
- **Fixed values:** each table varies only its own part. The other parts are absent and the parcel is domestic, and a doc comment above the tests says so.
- **Test values:** the name, company and care-of values (Kari Nordmann, Nordhavn Shipping, Ola Hansen) are made up for the tests.
- **Recipient:** `Recipient` is built in the test body from the table's columns.
- **Not covered:** the doc comment doesn't say what happens with an empty name, company or care-of string, so I didn't test it.