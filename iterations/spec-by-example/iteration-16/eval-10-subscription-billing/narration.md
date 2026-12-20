# Narration — 10

The agent's visible narration, thinking cost and file writes, in order, distilled from
`conversation.jsonl`. Thinking text appears when the run asked the CLI for a summary
(`thinking_display: "summarized"`); the per-block token counts appear either way.

_[~192 thinking tokens (11 deltas)]_

> (thinking) I need to set up a spec by example for billing, and the spec-by-example skill is the right fit, so I'll invoke it.

_[~2,264 thinking tokens (342 deltas)]_

> (thinking) The user wants the spec in chat, not a document, so I'll lay it out directly with my assumptions stated. For the trial, I'm sketching a table by day: days 1 through 29 are trial with no charge, and on day 30 the subscriber converts to monthly and is charged £9.99.
> 
> I'm settling the edge cases now: the trial always converts to monthly, with annual only reached by switching later. For refunds, I'm weighing whether exactly 24 hours counts as inside the window, and I'm leaning toward treating it as inclusive. I still need to decide how the prorated amount is calculated and how the rounding works.
> 
> I'm checking the refund edge cases next: a cancellation during the trial has nothing to refund, so it's zero. I'm also assuming the 24-hour no-refund window covers the first conversion charge and the annual plan too, and that cancelling ends access immediately. The annual price works out to £95.88, which is £24 less than twelve months at the monthly rate.
> 
> I'm laying out the trial as a small table: days 0 and 29 stay in trial with no charge, and day 30 is where the subscriber converts to an active monthly plan at £9.99. I'm still unsure whether day 30 counts as the point of conversion or whether conversion only happens after it, so I'm leaning toward treating 30 full elapsed days as the trigger.
> 
> I'm now setting up the refund table: the refund window is 1440 minutes, and I only need the two boundary values, 0 and 1440, since the rest is covered by them. Plan type doesn't change eligibility, so I'm treating the plan as a separate check rather than a column. A trial cancellation is a special case with no charge on record, so it gets its own row and the result is no refund.
> 
> I'm laying out the refund decision as a column, REFUND or NO_REFUND, driven by whether there was a last charge at all. The open question is whether the trial conversion charge counts as a renewal for the 24-hour rule, so I'm leaving that to the "last charge" row. Next I'm working through the prorated amounts, starting with the monthly plan: £9.99 over 30 days with 15 unused, which comes to about £5.00 once rounded.
> 
> I'm working out the refund rule as a table of minutes since the last charge, with 1440 as the cutoff, and I'm assuming a cancellation exactly at 1440 minutes still counts as inside the window. Next I'm deciding how to prorate the amount: I'll use whole days remaining in the billing period, with any partial day treated as used and not refunded.
> 
> Next I'm setting up the prorated refund calculation, which needs a count of unused days, so I'll add a small table that turns hours remaining in the billing period into whole unused days, with a partial day counting as used.
> 
> I'm working through the prorated refund amounts for each plan and period length, checking the rounding on each one, including a row that lands exactly on a half penny.
> 
> I'm checking the refund arithmetic for the monthly plan, where £9.99 over 29 unused days of a 30-day period comes to 9.66, and over 15 of 31 days comes to 4.83. I'll also verify the 28-day row, which lands exactly on a half penny and rounds up to 5.00.
> 
> I'm settling the table titles now, using actions and keeping the same shape for each. I'll also set up a small table giving each plan's renewal charge and billing period, since the plan price shows up in several calculations.
> 
> I'm setting up the next tables: one for how a trial converts to monthly billing after 30 days, and one for withholding refunds when someone cancels within 24 hours of a charge, with the boundary values and plan type noted.
> 
> Next I'm filling in the refund table: a charge taken just now and one just past the 1440-minute window, plus a row for a cancellation during the trial, where there's no charge, so the decision is no refund. I'm also setting up a table that turns hours left in the billing period into whole unused days.
> 
> I'm settling on the last pieces now: a table that turns hours left in the billing period into whole unused days, with the boundary at 24 hours counting as one full day. I'm also deciding to keep the answer compact and note that I haven't saved any files, so I'll offer to put the spec into one if the user wants.

# Subscription billing: spec by example

I haven't written any code or files. Because I couldn't ask questions, I made assumptions where the rules were silent. They're listed first so you can confirm or overturn them. Anything marked **(open)** is a decision for you, not something I've settled.

## Assumptions

1. **Trial length:** the trial converts once 30 full days have elapsed since signup. Day 30 is the first charged day.
2. **Trial plan:** every new subscriber starts on a free trial that converts to **monthly**. Annual is something a subscriber moves to later, and I haven't specified that switch. **(open)**
3. **Access:** cancelling ends access immediately. That is the only reading under which "unused days" means anything.
4. **24-hour window:** it is inclusive, so a cancellation exactly 24 hours (1440 minutes) after a charge gets no refund. **(open)**
5. **Which charge:** the window counts from the most recent charge of any kind. That includes the first charge when the trial converts. **(open)**
6. **Unused days:** only whole days remaining count. A partial day is treated as used. **(open)**
7. **Period length:** proration divides by the actual days in the billing period (28–31 for monthly, 365 or 366 for annual), not a flat 30 or 365. **(open)**
8. **Rounding:** refunds round half-up to the nearest penny. **(open)**
9. **Trial cancellation:** nothing has been charged, so there is nothing to refund.
10. **Annual price check:** £95.88 is 12 × £7.99. That is £24.00 less than 12 × £9.99, which is £119.88.

## Tables

### 1. Charges the plan price at each renewal

| Scenario       | Plan    | Renewal Charge (£)? | Period Covered? |
|----------------|---------|---------------------|-----------------|
| Monthly plan   | monthly | 9.99                | 1 month         |
| Annual plan    | annual  | 95.88               | 12 months       |

### 2. Converts a trial to monthly billing after 30 days

| Scenario              | Days Since Signup | Trial Length Days (Policy) | Plan?      | Charge (£)? |
|-----------------------|-------------------|----------------------------|------------|-------------|
| Trial still running   | {0, 29}           | 30                         | Free trial | 0.00        |
| Trial length reached  | 30                | 30                         | Monthly    | 9.99        |

### 3. Withholds a refund when cancelling within 24 hours of a charge

| Scenario                    | Minutes Since Last Charge | Refund Window Minutes (Policy) | Plan             | Refund Decision? |
|-----------------------------|---------------------------|--------------------------------|------------------|------------------|
| Charge just taken or at 24h | {0, 1440}                 | 1440                           | {monthly, annual} | No refund        |
| One minute past 24h         | 1441                      | 1440                           | {monthly, annual} | Refund           |
| Cancelled during the trial  |                           | 1440                           | Free trial       | No refund        |

- The blank in the last row means no charge has been made. It isn't zero minutes.
- Plan is a value set because the window doesn't depend on it.
- Even with 29 unused days, a row inside the window gets no refund. The window takes precedence over proration.

### 4. Counts the whole days left in the paid period

| Scenario             | Hours Remaining In Period | Days Unused? |
|----------------------|---------------------------|--------------|
| Less than a full day | {0, 23}                   | 0            |
| One full day left    | 24                        | 1            |

### 5. Prorates the refund by unused days

Refund = Price Paid × Days Unused ÷ Days In Period, rounded half-up to the penny.

| Scenario                    | Price Paid (£) | Days In Period | Days Unused | Refund (£)? |
|-----------------------------|----------------|----------------|-------------|-------------|
| Monthly, 30-day month       | 9.99           | 30             | 29          | 9.66        |
| Monthly, 31-day month       | 9.99           | 31             | 15          | 4.83        |
| Monthly, 28-day month       | 9.99           | 28             | 14          | 5.00        |
| Annual, ordinary year       | 95.88          | 365            | 200         | 52.54       |
| Annual, leap year           | 95.88          | 366            | 183         | 47.94       |
| Final day of period         | 9.99           | 30             | 0           | 0.00        |

- The 28-day row is exactly £4.995, so it pins down the rounding rule (assumption 8).
- The leap-year row is exactly half the price, so it shows that the period length matters.

## Open questions

| # | Question                                                                                                  | Affects |
|---|-----------------------------------------------------------------------------------------------------------|---------|
| 1 | Can a new subscriber start on annual? Does the trial still apply?                                         | Table 2 |
| 2 | Is the 24-hour window inclusive at exactly 24h?                                                           | Table 3 |
| 3 | Does the first charge after a trial count as a "renewal charge" for the no-refund exception?              | Table 3 |
| 4 | Are partial days refunded (floor, round, or hourly proration)?                                            | Table 4 |
| 5 | What happens when someone switches from monthly to annual or back? Is there a credit, a refund, or neither? | Not specified |
| 6 | Is the refund rounding half-up, and is the refund paid back to the original payment method?              | Table 5 |
| 7 | What happens if the renewal charge fails? Is there a grace period before cancellation?                    | Not specified |
| 8 | Do VAT or taxes change the "price paid" that is prorated?                                                 | Table 5 |

Once the open items are settled, these tables can go straight into the `tabletest` or `table-driven-testing` skill, depending on your language. I can write them up as a doc or a file if you want.

