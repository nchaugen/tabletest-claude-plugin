### Choose the Input Columns by What Decides the Result

**Before you write an input column, ask what the rule reads to decide the result.** Each such input
is a column. An input is one of three kinds:

- **the situation** the {{row}} starts in — where a request came from, the state of a record;
- **the action** the user takes — adds an item, stops a drug, changes nothing;
- **the data** that the rule judges.

A column that only holds the data that builds the situation is not an input.

**The sign of a wrong column: the {{name}} states what decides the {{row}}, and no column does.**
The columns hold two whole records, and the reader must compare them to find the difference that the
{{name_noun}} states. Make that difference the column. The {{name_noun}} stays: it now says in a
reader's words what the columns hold.

**Data is the input only when the rule is about that data.** A rule about what a record contains
takes the record. A rule about what the user did to the record takes the action.

**Name a situation or an action in domain words.** The word is the concrete value of that input. It
is not a placeholder.

{{example}}

**Check:** **Inputs that decide**: each input column is something the rule reads to decide the result — a situation, an action or judged data — and no {{name}} states a deciding input that no column holds
