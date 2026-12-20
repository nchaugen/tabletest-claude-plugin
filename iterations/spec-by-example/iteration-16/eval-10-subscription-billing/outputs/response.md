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