Below is a spec as example tables. I split it into five rules, each with its own table. Where your rules were silent, I made an assumption and listed it. I also flagged one rule that looks inverted.

## Assumptions

1. **Trial conversion:** every new subscriber starts a 30-day free trial and converts to **Monthly**. Annual is reached some other way, such as a later switch or a direct purchase. See open question 2.
2. **Trial end:** the first charge happens when 30 full days have passed since sign-up.
3. **Refund window:** "within 24 hours" is **inclusive**. A cancellation exactly 24h 00m after a charge gets no refund.
4. **Trial conversion counts as a renewal charge.** The 24-hour rule applies to the first £9.99 as well.
5. **Cycle length** is the real number of days from the charge to the next renewal (28–31 for monthly, 365 or 366 for annual). It is not a fixed 30.
6. **Unused days:** a day that has started counts as used. Unused days are the cycle days minus the days started.
7. **Rounding:** refunds are rounded **down** to the penny, so the company never over-refunds.
8. A cancellation during the trial costs nothing and refunds nothing.

## 1. Charges the plan price at each renewal

| Scenario       | Plan    | Renewal Charge (£)? |
|----------------|---------|---------------------|
| Monthly plan   | Monthly | 9.99                |
| Annual plan    | Annual  | 95.88               |

£95.88 equals 12 × £7.99, so the annual plan works out about 20% cheaper than 12 monthly payments.

## 2. Converts the trial to Monthly when it ends

| Scenario                | Time Since Sign-up | Trial Length (days) | Plan?   | Charge (£)? |
|-------------------------|--------------------|---------------------|---------|-------------|
| Sign-up moment          | 0d 00h 00m         | 30                  | Trial   | 0.00        |
| Last minute of the trial| 29d 23h 59m        | 30                  | Trial   | 0.00        |
| Trial length elapsed    | 30d 00h 00m        | 30                  | Monthly | 9.99        |

## 3. Decides whether a cancellation is refundable

| Scenario                     | Plan                | Time Since Charge | No-Refund Window | Refund Applies? |
|------------------------------|---------------------|-------------------|------------------|-----------------|
| Cancelled during free trial  | Trial               |                   | 24h              | no              |
| At the edge of the window    | {Monthly, Annual}   | 1d 00h 00m        | 24h              | no              |
| One minute past the window   | {Monthly, Annual}   | 1d 00h 01m        | 24h              | yes             |

- The trial row leaves Time Since Charge blank because nothing has been charged.
- The value sets on Plan state that the plan doesn't change the decision.

## 4. Counts the unused days of the cycle

| Scenario                     | Cycle Days | Time Since Charge | Unused Days? |
|------------------------------|------------|-------------------|--------------|
| Second day just begun        | 30         | 1d 00h 01m        | 28           |
| Exactly two days elapsed     | 30         | 2d 00h 00m        | 28           |
| Third day just begun         | 30         | 2d 00h 01m        | 27           |
| Final day of a 30-day cycle  | 30         | 29d 23h 59m       | 0            |
| 31-day monthly cycle         | 31         | 5d 00h 00m        | 26           |
| Annual cycle                 | 365        | 100d 00h 00m      | 265          |

## 5. Calculates the refund from the unused days

Refund = price × unused days ÷ cycle days, rounded down to the penny.

| Scenario                        | Plan    | Price (£) | Cycle Days | Unused Days | Refund (£)? |
|---------------------------------|---------|-----------|------------|-------------|-------------|
| Half a monthly cycle left       | Monthly | 9.99      | 30         | 15          | 4.99        |
| Monthly, nearly all unused      | Monthly | 9.99      | 30         | 28          | 9.32        |
| Monthly, 31-day cycle           | Monthly | 9.99      | 31         | 10          | 3.22        |
| Monthly, final day              | Monthly | 9.99      | 30         | 0           | 0.00        |
| Annual, part-way through        | Annual  | 95.88     | 365        | 200         | 52.53       |
| Annual, nearly all unused       | Annual  | 95.88     | 365        | 363         | 95.35       |

- The first row (£4.995 → £4.99) is the one that pins down the rounding rule.
- Tables 3, 4 and 5 are meant to run in that order for a cancellation. Table 3 decides if a refund applies, table 4 counts the days, and table 5 turns the days into money. I left out an end-to-end table because it would only repeat these three.

## Open questions

1. **The 24-hour exception looks inverted.** Most services give a *full* refund if you cancel soon after a charge, and prorate after that. As written, a subscriber gets nothing on day 1 but a refund on day 2. I specced it literally. Please confirm it's intended, and have legal check it against UK consumer cancellation rights.
2. **Annual sign-up:** can a new subscriber start on Annual? Does Annual get a trial? Can a Monthly subscriber switch to Annual, and how is that prorated?
3. **Trial conversion and the 24-hour rule:** should a cancellation within 24 hours of the first paid charge be refundable? Subscribers are most likely to forget the trial in this window.
4. **Day counting:** should a partly used day count as used (assumed here)? Or should it be prorated by the hour?
5. **Rounding:** should refunds round down (assumed), round to nearest, or use another rule?
6. **Failed payment, VAT, currency and refund destination** aren't covered. I didn't spec them.
7. **After cancellation:** does access end immediately or at the end of the paid period? A prorated refund implies immediate, but this isn't stated.

If you want, I can turn these tables into executable parameterised tests once you pick a language.