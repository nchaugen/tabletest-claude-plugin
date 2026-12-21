# Shipping cost calculator: spec by example

I split this into two rules. The cost depends on method, order value and destination. Whether a method is offered at all is a separate rule: overnight is refused outside the UK and Ireland, and that refusal isn't a cost. Both tables use `Order Value (£)` and `Destination`, and failures are spelled as a rejection reason.

## Assumptions

I couldn't ask questions, so I assumed the following. Each one is also listed under open questions.

- **Order value:** the basket total after discounts and before shipping, in £.
- **£50 boundary:** exactly £50.00 gets free express. The rule says "£50 and over".
- **Destination:** "UK" means Great Britain and Northern Ireland, and "Ireland" means the Republic of Ireland. Crown Dependencies and Overseas Territories aren't covered.
- **Standard and express:** both are offered to every destination. Only overnight is restricted.
- **Overnight price:** it is a flat £14.99 whatever the order value.

## Table 1: Sets the shipping cost from method, order value and destination

Every row is a combination where the method is available. Rejections are in table 2.

| Scenario                              | Method   | Order Value (£)            | Destination                       | Free Express Threshold (£) | Shipping Cost (£)? |
|---------------------------------------|----------|----------------------------|-----------------------------------|----------------------------|--------------------|
| Standard, any value or destination    | standard | {0.01, 49.99, 50, 500}     | {UK, Ireland, Germany, USA}       |                            | 3.99               |
| Express, one penny under threshold    | express  | 49.99                      | {UK, Ireland, Germany}            | 50                         | 9.99               |
| Express, exactly at threshold in UK   | express  | 50                         | UK                                | 50                         | 0.00               |
| Express, at threshold outside UK      | express  | 50                         | {Ireland, Germany}                | 50                         | 9.99               |
| Overnight, any value in covered area  | overnight| {0.01, 49.99, 50, 500}     | {UK, Ireland}                     |                            | 14.99              |

- **Value sets:** the standard and overnight rows claim that order value and destination don't change the cost. Each value in a set has to give the same result.
- **Express boundary:** the pair at £49.99 and £50.00 is the only place the free tier changes. In the UK it goes from £9.99 to £0.00.
- **Destination and the boundary:** the £50 row outside the UK shows that destination alone removes the free tier.
- **Threshold column:** it is blank for standard and overnight because the threshold doesn't apply to them.
- **Rows I left out:** a UK express order at £500, and a UK express order at £0.01. Each lies further past the same boundary as a row already there.

## Table 2: Rejects overnight shipping outside the UK and Ireland

| Scenario                        | Method                | Destination                 | Available? | Rejection Reason?                                 |
|---------------------------------|-----------------------|-----------------------------|------------|---------------------------------------------------|
| Overnight to UK                 | overnight             | UK                          | yes        |                                                   |
| Overnight to Ireland            | overnight             | Ireland                     | yes        |                                                   |
| Overnight to another country    | overnight             | {Germany, USA}              | no         | Overnight is only available to the UK and Ireland |
| Slower methods, no restriction  | {standard, express}   | {UK, Ireland, Germany, USA} | yes        |                                                   |

Rows 3 and 4 together show that the restriction applies only to overnight.

## Open questions

Each of these needs an answer before coding. The first three decide what a cell in the tables says.

| Question                                                                                    | Affects                        |
|---------------------------------------------------------------------------------------------|--------------------------------|
| Is "UK" Great Britain plus Northern Ireland? What about the Channel Islands, Isle of Man and Overseas Territories? | Both tables (destination values) |
| Does order value include VAT and discounts? Does it include or exclude shipping itself?     | Express boundary               |
| Is express available worldwide, or only to some destinations?                               | Table 2                        |
| What happens if the destination or order value is missing? Reject it, or default it?        | Both tables (blank cells)      |
| Can order value be £0 or negative (full discount, refund)? Does a £0 order still pay shipping? | Express and standard rows   |
| Should free express apply to Northern Ireland, if it is excluded from "UK" in some systems? | Express rows                   |

## Next step

When you're ready to implement, run `/tabletest` for Java or Kotlin, or the table-driven-testing skill for other languages. The column structure carries over directly. Table 1 suggests a cost function and table 2 an availability check, and the cost function only ever sees combinations the availability check has accepted.