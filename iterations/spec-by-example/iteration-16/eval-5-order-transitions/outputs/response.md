I used a state-transition table for the status rules and a separate table for the return window. They are separate concerns: the return window depends on elapsed time, and the status rules don't. Every row stands alone, so none depends on a previous row having run.

## Assumptions (change any you disagree with)

- The actions are `confirm`, `ship`, `deliver` and `cancel`. The happy path is PENDING → CONFIRMED → SHIPPED → DELIVERED.
- A rejected action leaves the order in its current state.
- Flagging a return does not change the status. The order stays DELIVERED and gets a return flag.
- The 30 days are counted from the moment of delivery. I used hours because a boundary expressed in whole days can't show whether day 30 is in or out. 30 days is 720 hours.
- Day 30 is inclusive. That is flagged below as an open question.

## 1. Applies a status action only from a state that allows it

| Scenario                         | Status Before | Action                  | Status After? | Rejection Reason?        |
|----------------------------------|---------------|-------------------------|---------------|--------------------------|
| Fresh order                      | PENDING       | confirm                 | CONFIRMED     |                          |
| Confirmed order                  | CONFIRMED     | ship                    | SHIPPED       |                          |
| Order in transit                 | SHIPPED       | deliver                 | DELIVERED     |                          |
| Cancel before confirmation       | PENDING       | cancel                  | CANCELLED     |                          |
| Cancel after confirmation        | CONFIRMED     | cancel                  | CANCELLED     |                          |
| Cancel once in transit           | SHIPPED       | cancel                  | SHIPPED       | Order already shipped    |
| Cancel after arrival             | DELIVERED     | cancel                  | DELIVERED     | Order already shipped    |
| Skip confirmation                | PENDING       | {ship, deliver}         | PENDING       | Invalid transition       |
| Skip shipping                    | CONFIRMED     | deliver                 | CONFIRMED     | Invalid transition       |
| Go backwards                     | SHIPPED       | {confirm, ship}         | SHIPPED       | Invalid transition       |
| Act on a completed order         | DELIVERED     | {confirm, ship, deliver}| DELIVERED     | Invalid transition       |
| Act on a cancelled order         | CANCELLED     | {confirm, ship, deliver}| CANCELLED     | Invalid transition       |

The straddling pair for cancellation is CONFIRMED (allowed) against SHIPPED (rejected). Every status appears as a starting state.

The cancel-after-arrival row uses the reason "Order already shipped". That is an assumption, because DELIVERED is past SHIPPED. See open question 1.

## 2. Flags a delivered order for return within the return window

| Scenario                         | Status    | Hours Since Delivery | Return Window (hours) | Return Flagged? | Rejection Reason?     |
|----------------------------------|-----------|----------------------|-----------------------|-----------------|-----------------------|
| Last moment of the window        | DELIVERED | 720                  | 720                   | yes             |                       |
| First moment after the window    | DELIVERED | 721                  | 720                   | no              | Return window closed  |
| Order not yet delivered          | {PENDING, CONFIRMED, SHIPPED} |  | 720                   | no              | Order not delivered   |
| Cancelled order                  | CANCELLED |                      | 720                   | no              | Order not delivered   |

Hours Since Delivery is blank where the order was never delivered. Blank means absent, not zero. The not-delivered rows are collapsed into one value set because this rule reads only whether the order was delivered. A further row such as "delivered 24 hours ago, flagged" would repeat the first row's obligation, so I left it out.

## Open questions

1. **Cancelling a DELIVERED order.** Should the rejection reason be "Order already shipped", or something more specific like "Order already delivered"? Should it point the caller to the return flow?
2. **Cancelling an already CANCELLED order.** Is it rejected (my assumption), or is it an idempotent no-op that succeeds? Table 1 doesn't include this case. I left it out so I wouldn't guess.
3. **Is day 30 inclusive?** If the window closes at exactly 30 days, the 720 and 721 rows flip, which is a one-cell change.
4. **Is the window measured from delivery or from the end of the delivery day?** This decides what "Hours Since Delivery" means.
5. **Flagging the same order twice.** Is a second flag rejected, ignored, or allowed? That would need a column for the existing flag.
6. **Does flagging a return change the order's status?** If it should become something like RETURN_REQUESTED, Table 2 needs a `Status After?` column, and the state list grows.
7. **Rejection vocabulary.** I used short reason strings. If you'll throw typed errors instead, replace the reasons with the error names, in both tables.

Once these are settled, the tables carry over to `@TableTest` almost unchanged. The value sets expand into one case per member.