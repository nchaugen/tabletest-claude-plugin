I've worked out the bulk and loyalty interaction as example tables for the team to confirm or change. I couldn't ask you anything, so I made some assumptions. The percentages are illustrative, and the real tier values come from the separate bulk and loyalty rules. Nothing was run or written to a file.

## Assumptions
- The bulk % and loyalty % arrive already worked out, from quantity and from membership. Each of those is its own rule with its own table, so I'm not covering them here.
- Both percentages apply to the same pre-discount price.
- The three candidate policies are additive stacking, compounding, and higher-only. "Combined Discount %" means the total percentage taken off the price.

## Table 1: Combines bulk and loyalty discounts under each candidate policy

This is the decision table. Every row has the same inputs, and each policy column shows what that policy would give.

| Scenario                      | Bulk Discount % | Loyalty Discount % | Stacked (add)? | Stacked (compound)? | Higher Only? |
|-------------------------------|-----------------|--------------------|----------------|---------------------|--------------|
| Bulk only                     | 10              | 0                  | 10             | 10                  | 10           |
| Loyalty only                  | 0               | 5                  | 5              | 5                   | 5            |
| Both, bulk is larger          | 10              | 5                  | 15             | 14.5                | 10           |
| Both, loyalty is larger       | 5               | 15                 | 20             | 19.25               | 15           |
| Both, same percentage         | 10              | 10                 | 20             | 19                  | 10           |
| Both, each from a high tier   | 20              | 15                 | 35             | 32                  | 20           |

The last row is where the policies differ most, and it is why a cap matters. Under additive stacking, a high-tier customer gets 35% off.

## Table 2: Caps the stacked discount at the maximum

I drafted this with additive stacking, since it's the easiest to explain to customers. If the team picks higher-only, no cap is needed and this table goes away.

| Scenario                         | Bulk Discount % | Loyalty Discount % | Max Combined % (Policy) | Combined Discount %? | Capped? |
|----------------------------------|-----------------|--------------------|-------------------------|----------------------|---------|
| Well under the cap               | 10              | 5                  | 30                      | 15                   | no      |
| Exactly at the cap               | 20              | 10                 | 30                      | 30                   | no      |
| One point past the cap           | 20              | 11                 | 30                      | 30                   | yes     |
| Single discount past the cap     | 35              | 0                  | 30                      | ?                    | ?       |

The last row is open. The question is whether the cap also limits a single discount. I'd guess it does, giving 30, but that is for the team to decide.

## Decisions for the team
1. **Stack or best-of?** The additive, compound and higher-only columns differ in every row where both discounts apply.
2. **Is there a cap, and what is it?** The 30% is a placeholder. A cap is only needed if the policy stacks.
3. **Does the cap apply to a single discount?** See the open row in Table 2.
4. **Additive or compounded?** The two differ by about 0.5 to 3 points. Compounding can never go over 100%, but it is harder to explain on an invoice.
5. **Rounding.** Do we round the combined percentage or the final price, and to what precision?
6. **Other discounts.** Do promo codes or other discounts fall under the same cap?

My recommendation is additive stacking with a cap. It is predictable, it's easy to say to customers, and the cap limits the margin risk. If margin is the main concern, higher-only is the simplest rule and needs no cap.

Once the team settles these, I can turn the agreed table into executable tests. Table 2 is written so it can go straight into a `@TableTest` for Java or Kotlin, or a parametrised test in another language.