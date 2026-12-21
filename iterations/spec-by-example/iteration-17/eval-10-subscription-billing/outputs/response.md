# Subscription billing spec

I couldn't ask questions in this run, so the assumptions are listed first. Each one is also shown in a table cell or in the open questions at the end.

## Assumptions

1. **Currency and tax:** prices are in GBP and treated as final amounts. VAT, payment failures, plan switching and price changes are out of scope.
2. **The trial always converts to monthly,** as written. Annual is reachable by choosing it at signup or by switching plans. What happens when someone chooses annual at signup is open question 2.
3. **Time is measured from the charge.** "Time Since Charge" is measured to the minute, and "within 24 hours" includes exactly 24h 00m.
4. **A started day counts as used.** Unused days are the days in the period minus the days already started.
5. **The refund is amount paid × unused days ÷ days in period,** rounded to the nearest penny, with half a penny rounding up. The period length is the real calendar length, not a flat 30 days. The same rules apply to both plans.
6. **Access after cancelling:** a refunded cancellation ends access immediately. A cancellation inside the 24-hour window gets no refund, so access runs to the end of the paid period. Either way, no further renewals happen.
7. **Trial cancellation:** nothing has been charged, so nothing is refunded.

Annual is £95.88, which is exactly 12 × £7.99. That is £24.00 cheaper than twelve monthly payments.

## Tables

Each table covers one rule. Durations are written `24h 01m`. Blank means absent.

### 1. Converts the trial to a monthly charge after 30 days

| Scenario                      | Plan Chosen at Signup | Days Since Signup | Trial Length (Days) | Plan Charged? | Amount Charged? | Open Question          |
|-------------------------------|-----------------------|-------------------|---------------------|---------------|-----------------|------------------------|
| Day before the trial runs out | monthly               | 29                | 30                  |               |                 |                        |
| Trial has run its full length | monthly               | 30                | 30                  | monthly       | £9.99           |                        |
| Annual chosen at signup       | annual                | 30                | 30                  | ?             | ?               | Monthly or annual? (Q2) |

### 2. Charges the plan price on each renewal

| Scenario           | Plan    | Amount Charged? |
|--------------------|---------|-----------------|
| Pay as you go      | monthly | £9.99           |
| Pay a year ahead   | annual  | £95.88          |

### 3. Withholds the refund within 24 hours of a charge

The charge kind is shown as a value set because I assumed the first charge after the trial counts as a renewal charge (Q3). The plan is also a value set, because the exception is assumed to apply to both plans.

| Scenario                        | Plan                | Charge Kind                   | Time Since Charge   | Refund Window (Policy) | Refund Allowed? |
|---------------------------------|---------------------|-------------------------------|---------------------|------------------------|-----------------|
| Anywhere in the first 24 hours  | {monthly, annual}   | {trial conversion, renewal}   | {0h 00m, 24h 00m}   | 24h 00m                | no              |
| One minute beyond the window    | {monthly, annual}   | {trial conversion, renewal}   | 24h 01m             | 24h 00m                | yes             |

### 4. Counts unused days from the time since the charge

This table only covers times after the window. Inside the window there is no refund (table 3).

| Scenario                      | Time Since Charge   | Days In Period | Unused Days? |
|-------------------------------|---------------------|----------------|--------------|
| Second day of the period      | {24h 01m, 48h 00m}  | 30             | 28           |
| First minute of the third day | 48h 01m             | 30             | 27           |
| Last day of the period        | 719h 59m            | 30             | 0            |
| Month longer than 30 days     | 25h 00m             | 31             | 29           |

### 5. Prorates the refund over the unused days of the period

The rule reads the amount paid, not the plan.

| Scenario                      | Amount Paid | Days In Period | Unused Days | Refund? |
|-------------------------------|-------------|----------------|-------------|---------|
| Result lands on a half penny  | £9.99       | 30             | 15          | £5.00   |
| Cancelled early in the cycle  | £9.99       | 30             | 28          | £9.32   |
| Longer month, same unused days| £9.99       | 31             | 15          | £4.83   |
| Cancelled on the final day    | £9.99       | 30             | 0           | £0.00   |
| Paid a year ahead             | £95.88      | 365            | 200         | £52.54  |
| Nothing paid yet              | £0.00       | 30             | 12          | £0.00   |

### 6. Counts the days in a billing period from the charge date

| Scenario                          | Plan    | Charge Date | Next Charge Date? | Days In Period? |
|-----------------------------------|---------|-------------|-------------------|-----------------|
| Period starting in January        | monthly | 2027-01-15  | 2027-02-15        | 31              |
| Period starting in February       | monthly | 2027-02-15  | 2027-03-15        | 28              |
| Period starting in April          | monthly | 2027-04-15  | 2027-05-15        | 30              |
| Annual period spanning 29 Feb 2028| annual  | 2027-03-01  | 2028-03-01        | 366             |
| Annual period with no leap day    | annual  | 2026-03-01  | 2027-03-01        | 365             |
| Charge on the 31st of a month     | monthly | 2027-01-31  | ?                 | ?               |

The last row is open (Q7).

## Design notes

- **Split into six tables:** whether a refund is allowed (3), how many days are unused (4), how much is refunded (5) and how long the period is (6) are separate rules. Splitting them keeps every cell predictable in one step. Tables 4 and 5 take the output of the table before them as an input.
- **No end-to-end table:** I left out an "end-to-end cancellation" table. Combining tables 3 and 5 would only re-run rows already shown. If you want one, a single wiring row is enough.
- **Boundary rows:**
  - The refund window has its straddling pair at 24h 00m and 24h 01m.
  - The day-counting boundary sits at 48h 00m and 48h 01m.

## Open questions

1. **The 24-hour exception looks inverted.** As written, a subscriber who cancels an hour after being charged gets £0. One who cancels on day 2 gets about £9.32. Cooling-off rules usually work the other way, with a full refund in the first 24 hours. I specified it as written, so please confirm.
2. **Annual chosen at signup:** does the trial then convert to monthly, or to the chosen plan?
3. **First charge after the trial:** does it count as a "renewal charge" for the 24-hour exception? I assumed it does.
4. **Cancelling inside the window:** does access really continue to the end of the paid period?
5. **Day counting:** should a started day count as used? Counting only whole days used would refund slightly more.
6. **Rounding:** is half a penny rounding up (£4.995 → £5.00) acceptable, or should refunds round down?
7. **Month-end charge dates:** when a subscriber is charged on the 31st, where does the next charge fall in a shorter month? It could be the 28th, or the 3rd of the next month.
8. **Trial cancellation:** does access end immediately, or at the end of the 30 days?

When you move to implementation, tell me the language. I can then turn these tables into executable tests: TableTest for Java or Kotlin, or the table-driven skill for other languages. Money should use a decimal type, not floating point, because table 5 depends on exact half-penny rounding.