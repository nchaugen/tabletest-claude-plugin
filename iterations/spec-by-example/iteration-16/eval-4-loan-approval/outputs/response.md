I worked out three small tables, one per rule. I split them because "approved if score is high enough **and** income is stable" is two independent conditions, and the senior threshold is a separate rule that feeds the score check. The tables are inline only. I didn't create files or code, because you didn't ask for any.

## Assumptions
- "Above 650" means strictly above, so 650 is rejected and 651 is approved.
- I assumed the senior threshold works the same way. "Approved with a lower threshold of 600" could also mean 600 is enough, so this is an open question below.
- "65+" includes 65.
- Income is a known state (stable or not) supplied by the caller.

## Sets the credit score threshold from applicant age

| Scenario                  | Applicant Age | Credit Score Threshold? |
|---------------------------|---------------|-------------------------|
| Day before senior bracket | 64            | 650                     |
| First year of senior      | 65            | 600                     |

## Rejects a credit score at or below the threshold

Income is held at a stable value in every row. The next table owns that rule.

| Scenario                         | Credit Score | Credit Score Threshold | Approved? |
|----------------------------------|--------------|------------------------|-----------|
| Exactly at the standard threshold | 650          | 650                    | no        |
| One point above standard         | 651          | 650                    | yes       |
| Exactly at the senior threshold  | 600          | 600                    | no        |
| One point above senior           | 601          | 600                    | yes       |

The threshold is its own column, taken from the first table. This table never sees age.

## Rejects an applicant without stable income

The credit score is held at 700, well above either threshold.

| Scenario                      | Income Status | Approved? |
|-------------------------------|---------------|-----------|
| Income confirmed stable       | stable        | yes       |
| Income confirmed not stable   | unstable      | no        |
| Income information not given  |               | ?         |

The blank cell means absent. It is not "unstable" and not a default.

## Open questions

1. **Missing income is the real decision.** There are three options:
   - **Reject** with a reason such as "Income information missing". This is the safest default and the one I'd propose.
   - **Treat it as unstable.** This gives the same outcome but loses the distinction for the customer.
   - **Refer for manual review.** This adds a third outcome, so `Approved?` would become something like `Decision?` with `APPROVED`, `REJECTED` and `REFER`.
2. **Is the senior threshold inclusive?** If a score of exactly 600 should pass for seniors, the senior rows change to 599 (no) and 600 (yes).
3. **What counts as stable income?** It might be a flag from upstream, or it might be derived, for example from months in the same job. If it's derived, that needs its own table with its own boundaries.
4. **What if age or credit score is missing?** A missing age forces a choice between the 650 and 600 thresholds. It probably should reject, but nobody has said so.
5. **Is there a minimum age?** For example, should an applicant under 18 be rejected outright?

Once you've settled question 1, I can fill in the `?` cell. If you'd like executable tests, I can turn the tables into `@TableTest` code, or the equivalent for another language, once I know your stack.