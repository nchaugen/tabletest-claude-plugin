### Include All Outputs of a Concern

When an operation produces several observable outputs, include them all as expectation columns in one
table. Each {{row}} then gives the complete picture of what happens for that scenario. Splitting the
outputs of one concern forces the reader to cross-reference several tables to understand one
behaviour.

Separate tables are for separate **concerns**, never for separate outputs of the same concern.

**Every expectation column must be exercised by the {{rows}} the table varies.** A column that is
constant down every {{row}}, or that changes only as a side effect of another column, is not decided
by this table's axis. Two repairs, and which is right depends on the rule:

- **Give it {{rows}} that vary it**, when the column does belong to this table's axis and the {{rows}}
  were missing.
- **Move it to the table whose axis varies it**, and drop it here rather than keeping it "for
  completeness".

**An outcome that is the same in every {{row}} is a claim that the varied input does not decide it —
a state that every refused request leaves unchanged is the usual case.** State the claim so that a
{{row}} can contradict it. Keep a {{row}} where the outcome differs: the strike test of *Model
Rejection as an Expected Column* keeps the accepted case in the table, and that {{row}} also shows
that the test can see a change. Or state it as one {{row}}, with a value set over the inputs that do
not move the outcome (*Show That an Input Does Not Change the Outcome*).

{{example}}

**Check:** **Complete outputs**: all observable outputs of the same rule sit in one table, and every expectation column there is exercised by the {{rows}} that table varies — one constant down all {{rows}}, or moving only as a side effect of another, belongs to a different rule's table
