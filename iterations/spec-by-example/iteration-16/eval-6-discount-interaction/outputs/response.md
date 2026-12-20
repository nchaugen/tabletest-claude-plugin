I couldn't ask you anything, so I assumed a few things and wrote the discount rules as example tables for the team to confirm or correct.

**Assumptions**
- Both discounts are percentages off the order total.
- The rates (10%, 5%) and the 20% cap are placeholders I made up. I haven't seen your real rules or code.
- There are three open policy questions: stack or take the higher one, how stacking is calculated, and whether a cap exists. Table 1 shows all the stacking options side by side so the team can pick one.

## 1. Combines the bulk and loyalty discounts before any cap

Each of the last three columns is a candidate policy. Once the team picks one, the other two columns go away.

| Scenario                | Bulk Discount % | Loyalty Discount % | Stacked Additively? | Stacked Multiplicatively? | Higher Only? |
|-------------------------|-----------------|--------------------|---------------------|---------------------------|--------------|
| Neither applies         | 0               | 0                  | 0                   | 0                         | 0            |
| Bulk order, no loyalty  | 10              | 0                  | 10                  | 10                        | 10           |
| Loyalty member, small order | 0           | 5                  | 5                   | 5                         | 5            |
| Both, bulk is larger    | 10              | 5                  | 15                  | 14.5                      | 10           |
| Both, loyalty is larger | 5               | 10                 | 15                  | 14.5                      | 10           |
| Both, same rate         | 10              | 10                 | 20                  | 19                        | 10           |

- **Multiplicative** means the second discount applies to the price left after the first: 1 − (0.90 × 0.95) = 14.5%.
- **Where the options agree**, when only one discount applies, the policy doesn't matter.
- **Where they differ**, the "Both" rows are the ones the team needs to decide.
- **Row 5 (loyalty larger)** is there to show that "higher only" doesn't favour bulk by default.

## 2. Caps the combined discount at the maximum

The cap is a column so the team can see where the boundary sits. Table 1's output feeds this table as its input.

| Scenario                | Combined Discount % | Max Discount % (Policy) | Applied Discount %? |
|-------------------------|---------------------|-------------------------|---------------------|
| Well under the cap      | 15                  | 20                      | 15                  |
| Exactly at the cap      | 20                  | 20                      | 20                  |
| Just past the cap       | 21                  | 20                      | 20                  |

If the team picks "higher only", the combined discount is a single discount's rate. Then the cap only matters if one discount can exceed the cap on its own. Table 2 would also be pointless if there is no cap.

## Questions for the team

1. **Stack or higher only?** Do customers who qualify for both get both?
2. **If stacked, additive or multiplicative?** At 10% and 5% the difference is 0.5 points, and it grows with the rates.
3. **Is there a cap, and what is it?** Should it apply to the combined discount only, or to each discount too?
4. **Does a non-member count as 0% or as no discount?** Table 1 uses 0. If your system treats absent loyalty differently, for example as a missing value, add a row with a blank loyalty cell.
5. **Do other discounts exist or are planned?** If so, the "higher only" and cap rules need to work for any number of discounts. Table 1 would then have a column per discount type.

## Proposed default

If nobody objects, I'd start with **additive stacking, with a cap**. It's the easiest rule to explain to customers and support staff. The cap limits the margin risk of stacking. I'd implement it as two small pure functions, one for each table, so each table maps to one function and later to one `@TableTest`.

Once you've settled the questions, send me the answers. I'll collapse Table 1 to the chosen policy, fill in the real numbers, and turn both tables into executable tests.