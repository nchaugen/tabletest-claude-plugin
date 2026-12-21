# Narration — 6

The agent's visible narration, thinking cost and file writes, in order, distilled from
`conversation.jsonl`. Thinking text appears when the run asked the CLI for a summary
(`thinking_display: "summarized"`); the per-block token counts appear either way.

_[~201 thinking tokens (14 deltas)]_

> (thinking) I need to work out how the discounts interact, and this is a case where the spec-by-example skill fits, since the requirements are vague and involve combinations. I'll invoke it.

_[~629 thinking tokens (81 deltas)]_

> (thinking) I'll lay out the discount interaction spec inline as tables, covering assumptions and open questions, without a separate doc. The core issue is how the bulk and loyalty discounts combine, and the rate rules for each are still unknown, so I'll state illustrative values. I need to pick between stacking additively, stacking multiplicatively, taking only the higher discount, or applying a cap, and I'm weighing those options now.
> 
> I'm comparing the combining options on a 100.00 example with bulk at 10% and loyalty at 5%, where additive gives 85.00, multiplicative 85.50, and higher-only 90.00. Then I'll set up a spec table for a proposed additive rule with a 30% cap, including boundary rows around the cap.
> 
> I'm laying out the cap behavior now: a 30% ceiling on the combined discount, with boundary cases at exactly the cap and just over it. I also still need to decide whether the cap applies to the total or per line, and whether to include a separate order-total column or keep the arithmetic apart.

I've assumed example numbers (bulk 10%, loyalty 5%) because I can't see your rules. Swap in the real ones. I'd settle this in two steps: first pick the combining rule, then pin down the cap.

## 1. Decision: how do the two discounts combine?

Every row uses the same order of 100.00. Only the combining rule varies.

| Scenario                            | Bulk Discount % | Loyalty Discount % | Max Combined % (Policy) | Combining Rule | Combined Discount %? | Price? |
|-------------------------------------|-----------------|--------------------|-------------------------|----------------|----------------------|--------|
| Both apply, add percentages         | 10              | 5                  | none                    | additive       | 15                   | 85.00  |
| Both apply, one after the other     | 10              | 5                  | none                    | multiplicative | 14.5                 | 85.50  |
| Both apply, better one only         | 10              | 5                  | none                    | higher only    | 10                   | 90.00  |
| Large discounts, add, no cap        | 20              | 15                 | none                    | additive       | 35                   | 65.00  |
| Large discounts, add, capped        | 20              | 15                 | 30                      | additive       | 30                   | 70.00  |
| Large discounts, multiply, capped   | 20              | 15                 | 30                      | multiplicative | 30                   | 70.00  |
| Large discounts, better one only    | 20              | 15                 | 30                      | higher only    | 20                   | 80.00  |

The three rules give different prices as soon as both discounts apply (85.00, 85.50 or 90.00). That is why the choice matters.

## 2. Proposed spec: stack additively, capped (placeholder: cap 30%)

I'm proposing this as the default because it's the easiest for customers and support staff to explain. It isn't a decision.

| Scenario                          | Bulk Discount % | Loyalty Discount % | Max Combined % (Policy) | Combined Discount %? |
|-----------------------------------|-----------------|--------------------|-------------------------|----------------------|
| Neither applies                   | 0               | 0                  | 30                      | 0                    |
| Bulk only                         | 10              | 0                  | 30                      | 10                   |
| Loyalty only                      | 0               | 5                  | 30                      | 5                    |
| Both apply, under the cap         | 10              | 5                  | 30                      | 15                   |
| Sum exactly at the cap            | 20              | 10                 | 30                      | 30                   |
| Sum one point past the cap        | 20              | 11                 | 30                      | 30                   |

The two cap rows are the boundary pair, so a "cap applies at ≥ 30" bug versus "> 30" would show up. The calculator should do the calculation in two steps: first decide the combined percentage (this table), then apply it to the price. That keeps the arithmetic out of the rule.

## Assumptions

- Each discount is already calculated as a percentage before they interact. How bulk tiers or loyalty levels are chosen is a separate rule and isn't covered here.
- Both discounts apply to the same pre-discount order total, not per line item.
- The cap is on the combined percentage, not on a currency amount.

## Questions for the team

1. **Stack, or higher only?** If they stack, is it additive or multiplicative? The difference is small (0.5 points in the example) but it will show up on invoices.
2. **Is there a cap?** If so, what is it, and is it inclusive (exactly 30% allowed)? Does it apply to everyone, or only to some loyalty tiers?
3. **Does the cap trim only the stack, or each discount?** Example: with a 25% bulk and a 5% loyalty discount, does a 20% cap give 20%, or does it cut each one first?
4. **Do other promotions count toward the cap?** Examples are coupons and sale prices.
5. **Is a minimum floor needed?** Examples are discounts that must leave a margin, or must never take the price to zero.
6. **What should invoices show?** One combined line or two separate lines? This affects rounding when you apply the percentages one after the other.

Once the team answers 1–3, I can update table 2. I can also turn it into an executable parameterized test for your stack.

