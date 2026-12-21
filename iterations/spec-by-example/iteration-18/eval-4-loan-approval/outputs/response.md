I worked the rule into three small tables, one per concern. Approval is "credit score clears the bar AND income is stable", and each condition gets its own table with the other held at a passing value. I couldn't ask you anything, so the assumptions below are mine. Please confirm or correct them.

## Assumptions
- **"Above" is strict.** A score of exactly 650 (or 600 for seniors) is not approved. Table 2 shows this boundary, so it is easy to flip.
- **"65+" includes 65.** An applicant aged 65 gets the senior threshold.
- **Missing income** is the open question. I haven't guessed an outcome. Table 3 marks it `?` and lists the options.

## 1. Sets the minimum credit score from applicant age

| Scenario                  | Applicant Age | Minimum Credit Score? |
|---------------------------|---------------|-----------------------|
| Working-age applicant     | 30            | 650                   |
| Day before senior age     | 64            | 650                   |
| First day of senior age   | 65            | 600                   |
| Long-standing senior      | 80            | 600                   |

Open: under-18 applicants. Are they rejected outright, or never reach this rule?

## 2. Approves only a credit score above the applicant's minimum

Income is held at stable, so only the score decides.

| Scenario                      | Credit Score | Minimum Credit Score | Income Status | Approved? |
|-------------------------------|--------------|----------------------|---------------|-----------|
| At the standard minimum       | 650          | 650                  | stable        | no        |
| Just above the standard minimum | 651        | 650                  | stable        | yes       |
| At the senior minimum         | 600          | 600                  | stable        | no        |
| Just above the senior minimum | 601          | 600                  | stable        | yes       |

The two thresholds sit at different positions, so each one needs its own pair of rows. A score of 620 is not a separate row. It follows from tables 1 and 2: 620 fails at a minimum of 650 but passes at 600.

## 3. Approves only applicants with stable income

The credit score is held at 700, which clears both thresholds, so only income decides. The age claim is that income handling doesn't depend on age, so age varies across a value set.

| Scenario                  | Applicant Age | Credit Score | Income Status | Approved? |
|---------------------------|---------------|--------------|---------------|-----------|
| Stable income             | {30, 70}      | 700          | stable        | yes       |
| Unstable income           | {30, 70}      | 700          | unstable      | no        |
| Income information absent | {30, 70}      |  700         |               | ?         |

The blank means the income information was not provided. It is not "unstable" and not a default.

## Decisions for you
1. **Missing income.** The options are:
   - **Reject**, with a reason like "Income information required". This is the safest and simplest.
   - **Refer for manual review**, which makes the outcome a third value alongside approved and rejected. The `Approved?` column would become `Decision?`.
   - **Treat as unstable.** This is the same result as rejecting but hides the reason.

   Once you choose, table 3's `?` becomes a concrete value. I'd also check whether seniors should be treated differently here, which the `{30, 70}` set currently claims they shouldn't.
2. **What counts as "stable"?** If the system derives it, for example from months in the current job, that is its own table with boundary rows. Table 3 would then take the derived status as its input.
3. **Missing credit score or age.** Table 2 assumes both are present. Should an absent score or age be rejected, or is that handled upstream?
4. **Strict versus inclusive.** If a score of exactly 650 should be approved, only the "At the ... minimum" rows in table 2 change.

Once these are settled, the tables convert directly to `@TableTest` (JVM) or to parametrized tests in another ecosystem. Table 1 maps to a threshold function, table 2 to the score check, and table 3 to the income check.