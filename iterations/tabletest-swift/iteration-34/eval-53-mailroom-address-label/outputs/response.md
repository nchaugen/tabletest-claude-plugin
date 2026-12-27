I wrote one table-driven test in `Tests/MailroomTests/AddressLabelTests.swift`. It builds, and all 8 rows pass.

The table is titled "Builds the label lines from the recipient and where the parcel comes from". Its columns are Name, Company, Care Of, From Abroad and the expected Label Lines. The label lines appear as a list in each row, so the head of the mailroom can read the exact label. A blank Company or Care Of cell means the recipient has none.

It has one row for every combination of company, care-of and from-abroad. The three change the same label independently, so a single table with all 8 combinations shows how they combine. The rows are named by situation, for example "Business guest of a resident, import".

My assumptions, since I couldn't ask:
- **One table, not three:** I kept company, care-of and abroad in one table instead of one table per rule. That keeps the order of the lines visible, such as where the care-of line sits relative to the company and name lines.
- **Fixed name:** The name is always "Ada Lind", with company "Nordvik AS" and care-of "Ola Berg". The rules never read the name's content, so I didn't vary it.
- **Fixed street and town:** The street and town (Havnegata 12, 7010 Trondheim) appear in every expected label rather than in a column. The doc comment says they are the same for every parcel.