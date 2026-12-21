# Subscription billing: spec by example

## The loyalty discount and the free trial don't overlap

The two new rules apply to different plans, so they never compete for the same subscriber:

- The trial applies only to monthly sign-ups, and the loyalty discount applies only to annual ones.
- A loyalty member on monthly gets the trial and no discount. A loyalty member on annual gets the discount and no trial.
- The real edge cases come from plan changes, returning subscribers and refunds on a discounted charge. I've listed these at the end.

## Assumptions

I couldn't ask, so I made these calls. Please confirm or correct them.

1. The discount is 10% off £95.88, which is £86.292, rounded to **£86.29**.
2. A refund is calculated on the **amount actually paid**, not the list price. A discounted annual subscriber is refunded from £86.29.
3. Refund = amount paid × unused whole days ÷ days in the term, **rounded down to the penny**.
4. The 24-hour no-refund window is **inclusive**. A cancellation at exactly 24h00m gets no refund, and one at 24h01m does.
5. The charge when a trial converts to monthly counts as a "renewal charge" for the 24-hour exception.
6. Loyalty status is checked **at each annual renewal**. The discount is not locked in at sign-up.

## Table 1: Sets the trial and sign-up charge from plan and loyalty membership

| Scenario                    | Plan    | Loyalty Member | Trial Days? | Sign-up Charge? | Charge After Trial? |
|-----------------------------|---------|----------------|-------------|-----------------|---------------------|
| New monthly subscriber      | monthly | {yes, no}      | 30          | £0.00           | £9.99               |
| Annual without membership   | annual  | no             | 0           | £95.88          |                     |
| Annual with membership      | annual  | yes            | 0           | £86.29          |                     |

- The value set on the monthly row claims that membership makes no difference to monthly pricing or the trial.
- The blank in the annual rows means there is no conversion charge, because there is no trial.

## Table 2: Sets the annual renewal charge from loyalty status at renewal

This table rests on assumption 6.

| Scenario                | Plan   | Loyalty Member At Sign-up | Loyalty Member At Renewal | Renewal Charge? |
|-------------------------|--------|---------------------------|---------------------------|-----------------|
| Membership held         | annual | {yes, no}                 | yes                       | £86.29          |
| Membership not held     | annual | {yes, no}                 | no                        | £95.88          |

## Table 3: Withholds the refund within 24 hours of a charge

| Scenario                          | Charge Type                    | Hours Since Charge | Refund Window (Policy) | Refund Allowed? |
|-----------------------------------|--------------------------------|--------------------|------------------------|-----------------|
| Exactly at the window limit       | {renewal, trial conversion}    | 24h 00m            | 24h                    | no              |
| One minute beyond the window      | {renewal, trial conversion}    | 24h 01m            | 24h                    | yes             |
| First charge at the window limit  | sign-up                        | 24h 00m            | 24h                    | ?               |

The `?` in the last row is open question 1 below.

## Table 4: Prorates the refund from amount paid and unused days

The refund is only calculated when Table 3 allows it.

| Scenario                          | Amount Paid | Term Days | Unused Days | Refund? |
|-----------------------------------|-------------|-----------|-------------|---------|
| Monthly, one day used             | £9.99       | 30        | 29          | £9.65   |
| Monthly, half the term unused     | £9.99       | 30        | 15          | £4.99   |
| Monthly, nothing unused           | £9.99       | 30        | 0           | £0.00   |
| Annual, full price paid           | £95.88      | 365       | 182         | £47.80  |
| Annual, discounted charge paid    | £86.29      | 365       | 182         | £43.02  |
| Cancelled during free trial       | £0.00       | 30        | 12          | £0.00   |

The workings:

- 9.99 × 29/30 = 9.657, which rounds down to £9.65.
- 9.99 × 15/30 = 4.995, which rounds down to £4.99. Rounding half up would give £5.00, so this is a business decision.
- 95.88 × 182/365 = 47.8086, which rounds down to £47.80.
- 86.29 × 182/365 = 43.0267, which rounds down to £43.02.

The two annual rows show that the discounted subscriber is refunded from what they paid. The trial row shows there is nothing to refund when nothing was charged.

## Open questions

1. **Does the 24-hour exception apply to the first sign-up charge?** The rule says "renewal charge". I've left that cell as `?` in Table 3.
2. **Can a returning subscriber get a second trial?** The rule says "new subscribers". Assumed no, but not confirmed.
3. **What happens to the trial if a trialling subscriber switches to annual?** I'd suggest the trial ends and the annual price is charged immediately, because trials aren't available on annual.
4. **Does joining the loyalty programme mid-term trigger a partial discount refund?** I've assumed no. The discount applies from the next renewal.
5. **How many days are in an annual term in a leap year?** 365 or 366 changes the refund. For example, 95.88 × 100/366 = £26.19.
6. **How is a monthly term counted?** I've used 30 days. If it follows calendar months, the term days vary from 28 to 31.
7. **Which loyalty programmes qualify?** And is membership checked live or from a synced list? A stale list would change Table 2.

Once these are settled, the tables can go to `/tabletest` as `@TableTest`s. Tables 1 to 4 suggest four separate functions: sign-up terms, renewal price, refund eligibility and refund amount.