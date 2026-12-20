# Subscription billing: example tables

I worked from the six rules as written and made the assumptions listed at the end. Where a cell depends on an assumption, it is marked in the open questions.

**Loyalty discount and free trial can't apply to the same subscription.** The trial exists only on monthly plans, and the loyalty discount exists only on annual plans. A new subscriber who is a loyalty member either:

- takes monthly, gets the trial, and converts at the full £9.99 with no discount, or
- takes annual, gets no trial, and is charged £86.29 immediately.

The real edge cases are the transitions between those two paths, which are in the last section.

I split the spec into five rules, each in its own table. Tables 1 and 2 claim that loyalty doesn't change the trial, and they vary it to show that.

## 1. Offers a free trial only to new subscribers on the monthly plan

| Scenario                  | Plan             | New Subscriber | Loyalty Member | Free Trial Days? |
|---------------------------|------------------|----------------|----------------|------------------|
| First-time monthly signup | monthly          | yes            | {yes, no}      | 30               |
| First-time annual signup  | annual           | yes            | {yes, no}      | 0                |
| Already subscribed before | {monthly, annual} | no             | {yes, no}      | 0                |

## 2. Converts an ended free trial to a monthly charge

| Scenario           | Plan    | Days Since Signup | Loyalty Member | Subscription State? | Charge (£)? |
|--------------------|---------|-------------------|----------------|---------------------|-------------|
| Last day of trial  | monthly | 29                | {yes, no}      | Free trial          | 0.00        |
| First day after it | monthly | 30                | {yes, no}      | Monthly             | 9.99        |

## 3. Charges the list price, less 10% for loyalty members on the annual plan

| Scenario                    | Plan    | List Price (£) | Loyalty Member | Annual Loyalty Discount (Policy) | Charge (£)? |
|-----------------------------|---------|----------------|----------------|----------------------------------|-------------|
| Monthly, any membership     | monthly | 9.99           | {yes, no}      | 10%                              | 9.99        |
| Annual, not a member        | annual  | 95.88          | no             | 10%                              | 95.88       |
| Annual, partner loyalty member | annual | 95.88          | yes            | 10%                              | 86.29       |

95.88 × 0.90 = 86.292, rounded to the nearest penny.

## 4. Withholds the refund when cancelling within 24 hours of a renewal charge

| Scenario                 | Plan              | Hours Since Renewal Charge | Refund Window (Policy, hours) | Refund Given? |
|--------------------------|-------------------|----------------------------|-------------------------------|---------------|
| Shortly after the charge | {monthly, annual} | 23                         | 24                            | no            |
| Exactly at the window    | {monthly, annual} | 24                         | 24                            | no            |
| Just past the window     | {monthly, annual} | 25                         | 24                            | yes           |

The 24-hour row is an assumption: I treated "within 24 hours" as inclusive. A row that cancels an annual plan 23 hours in shows the exception beating proration. It gets no refund, even though 364 days are unused.

## 5. Refunds the unused days of the amount actually paid

| Scenario                            | Plan    | Amount Paid (£) | Days In Cycle | Days Used | Refund (£)? |
|-------------------------------------|---------|-----------------|---------------|-----------|-------------|
| Monthly, a third used               | monthly | 9.99            | 30            | 10        | 6.66        |
| Monthly, one day unused             | monthly | 9.99            | 30            | 29        | 0.33        |
| Monthly, cancelled on the last day  | monthly | 9.99            | 30            | 30        | 0.00        |
| Annual at list price                | annual  | 95.88           | 365           | 100       | 69.61       |
| Annual with loyalty discount paid   | annual  | 86.29           | 365           | 100       | 62.65       |
| Cancelled during the free trial     | monthly | 0.00            | 30            | 10        | 0.00        |

Refund = Amount Paid × (Days In Cycle − Days Used) ÷ Days In Cycle, rounded to the nearest penny. The loyalty row refunds from £86.29, the amount the subscriber actually paid, not from £95.88.

## Assumptions I made

- **Amounts:** discounted amounts and refunds are rounded to the nearest penny.
- **Discount timing:** loyalty status is checked at each charge, so it applies at signup and at every annual renewal. It is not applied retroactively.
- **Cycle length:** monthly cycles are 30 days for these examples, and annual cycles are 365.
- **Trial end:** a trial signed up on day 0 converts when 30 days have elapsed.
- **Trial cancellation:** cancelling during the trial costs and refunds nothing.

## Open questions

1. **24-hour boundary.** Is exactly 24 hours inside or outside the no-refund window? Table 4 assumes inside.
2. **Partial days.** Does a partly used day count as used? This sets the "Days Used" value for a cancellation at, say, hour 25. It probably needs its own small table once decided.
3. **First charge after the trial.** Does the 24-hour no-refund rule also cover the first monthly charge when the trial converts? I assumed yes, since it is a charge like any renewal.
4. **Switching from trial to annual.** What happens if a trial subscriber switches to annual on day 10?
   - My proposal is that the trial ends immediately and annual is charged now at £95.88, or £86.29 for loyalty members.
   - The alternative is to let them finish the trial first. That would give a trial before an annual plan, which rule 6 forbids.
5. **Loyalty status changes during an annual term.** I assumed the discount isn't clawed back or granted mid-term and is re-evaluated only at renewal. Is that right?
6. **"New subscriber".** Does someone who had a trial, cancelled, and came back count as new? If they do, the trial can be repeated indefinitely.
7. **Discount on switching.** If a loyalty member moves from monthly to annual mid-cycle, do they get the discount and a prorated monthly refund? The second part would use Table 5 unchanged.

Once you've settled questions 1–4, these tables can go straight to `/tabletest` for executable `@TableTest` code.