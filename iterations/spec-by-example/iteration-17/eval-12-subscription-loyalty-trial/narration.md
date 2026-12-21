# Narration — 12

The agent's visible narration, thinking cost and file writes, in order, distilled from
`conversation.jsonl`. Thinking text appears when the run asked the CLI for a summary
(`thinking_display: "summarized"`); the per-block token counts appear either way.

_[~2,802 thinking tokens (375 deltas)]_

> (thinking) I'm working out the pricing: monthly at £9.99 and annual at £95.88, which works out to a 20% discount on a twelve-month total. Next I'm checking the free trial terms for new subscribers.
> 
> I'm checking the trial against the annual plan: new monthly subscribers get 30 days free before converting, while annual plans start charging right away, so a loyalty member on annual gets no trial. I'm also weighing how refunds should be calculated for the loyalty-discounted annual price, and whether switching from trial to annual mid-trial forfeits the trial.
> 
> I'm settling the edge cases around refunds: whether a cancellation inside 24 hours of a conversion charge counts, how unused days are counted and rounded, and where the boundary falls at exactly 24 hours. I'm also noting that a loyalty discount that lapses mid-term stays locked until renewal, and that a discount joined after purchase doesn't apply retroactively.
> 
> I'm laying out the spec as a table, with one row per plan and loyalty status showing the trial length, first charge, and renewal price. Monthly ignores the loyalty discount, so I can collapse those rows into one. That leaves the annual rows to check separately, since the trial and charge differ by membership.
> 
> I'm deciding whether the trial and the loyalty discount belong in one table or two, since they only ever apply to different plans. The question is whether the combination does anything neither rule shows alone, and because the trial is monthly-only and the discount is annual-only, they never overlap in ordinary cases, so they can stay as separate concerns.
> 
> I'm turning the sign-up terms into a table, with trial days, first charge, and recurring price for each plan. For the refund table, I'm listing the inputs: plan, amount paid, term length, unused days, hours since the charge, and whether a refund applies.
> 
> I'm settling how the refund cutoff is measured, weighing whether to use whole hours or something finer so that "exactly 24 hours" is handled clearly.
> 
> I'm finishing the refund table, using a per-day proration where the refund is the amount paid times unused days over term length. For a monthly plan with 15 of 30 days unused, that comes to about £4.995, which I'll round down to the penny.
> 
> I'm filling in the refund table with a few worked examples: a monthly plan with 29 unused days comes to about £9.65, one with 15 unused days to £4.99 after rounding down, and one with no unused days to nothing. For the annual plan without loyalty, I'm checking 182 unused days of a 365-day term against the £95.88 price.
> 
> I'm working through the refund figures for the annual plan, a standard charge of £95.88 and a discounted one of £86.29, both prorated over 182 unused days of a 365-day term. The standard annual comes to about £47.80 and the discounted one to about £43.02, with the discounted refund based on the amount actually paid. I'm dropping a separate loyalty column, since the plan names already carry that distinction.
> 
> I'm now building the refund table out by hand: for each plan, the amount paid and the unused days against the term length, giving a prorated figure. Then I'm checking whether the annual plans with a loyalty discount still get a smaller, correctly based refund, and I'm leaving the leap-year term and the end-of-term edge cases as open questions rather than adding rows for them.
> 
> I'm setting the refund table aside for now and moving on to the edge cases: switching from a monthly trial to annual mid-trial, and whether a returning subscriber should get a trial again. I'm tracking those in a short open-questions table, with assumptions noted where I can make them.
> 
> I'm now sketching a second table for the refund window, with a column for the charge type, covering sign-up, renewal, and trial conversion, and I'm planning to check both plans against that boundary.
> 
> I'm laying out the refund window as a small table, with the charge type, such as renewal or trial conversion, and whether the refund is allowed at the 24-hour mark and just past it. The first sign-up charge doesn't fit that pattern cleanly, so I'm leaving it as an open row to confirm later.
> 
> I'm finalizing the sign-up terms table by plan and loyalty status, then picking the scenario names and the table columns.
> 
> I'm filling in the rest of the sign-up table: the monthly plan has a 30-day trial, £0.00 at sign-up, then £9.99 after the trial, while the annual rows have no trial and a sign-up charge of £95.88 or £86.29 for loyalty members, with the post-trial column left blank.
> 
> I'm now checking the annual renewal price against loyalty status at the point of renewal. The assumption is that the discount is read from whether the member is a loyalty member at renewal, so I'll mark it as an assumption and sort the combinations by sign-up status.
> 
> I'm settling on the final form of the renewal pricing: the annual rate follows loyalty status at sign-up, with two rows marked as assumptions.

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

