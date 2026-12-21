# Narration — 16

The agent's visible narration, thinking cost and file writes, in order, distilled from
`conversation.jsonl`. Thinking text appears when the run asked the CLI for a summary
(`thinking_display: "summarized"`); the per-block token counts appear either way.

_[~222 thinking tokens (20 deltas)]_

> (thinking) I'm working out that the user wants test cases mapped for order splitting, with no language specified and probably an empty directory. The spec-by-example skill looks like a good fit for clarifying the behaviour through concrete example tables, so I'll invoke it.

_[~1,107 thinking tokens (149 deltas)]_

> (thinking) I'm treating this as an in-chat answer rather than a document, with example tables and a concise but complete treatment. I'm breaking the problem into concerns, starting with how items get grouped into shipment streams by fulfilment method, destination address, and availability date, then moving on to how quantity gets allocated across warehouses.
> 
> Now I'm laying out the order-splitting table, where items are listed with their destination and availability day, and sketching the warehouse-allocation table with stock by location for a few quantity cases.
> 
> I'm sketching the warehouse examples now: one warehouse that covers the whole quantity, a case needing three warehouses, and a case where two warehouses exactly cover the order. I'm also checking a tie between several pairs, which I'm leaving as an open question for the tiebreak rule, and one boundary case where total stock only just falls short.
> 
> I'm working through the warehouse examples, including a case where one location can't cover the whole order and a boundary case where stock falls just short. For the shortfall, I'm leaving open whether to ship what's available and backorder the rest or reject the order outright. I'm also noting the companion-item case, where a camera body and lens either stay together in one warehouse or have to split across locations.
> 
> I'm now sketching the companion-item cases: a camera body and lens in the same warehouse, a body in one place and its lens in another, and a quantity where the fewest-shipments rule pulls against keeping companions together. I'm also flagging two open questions, whether shirts should travel with a camera kit, and whether a body in stock should wait for a pre-ordered lens.
> 
> I'm settling on the presentation now: a few tables, the assumptions, and the open questions, with no code and no file written, and I'll keep it tight and offer to turn it into a table test afterward.

I've mapped this as example tables rather than code, since your message doesn't mention a language or an existing codebase. The scenarios split into four rules, each with its own table. Where your description left a choice open, I've marked the cell `?` and listed the question at the end.

## 1. Splits an order into shipments by method, address and availability

Today is day 0. Items with the same fulfilment method, address and availability day travel together.

| Scenario                         | Order Lines                                                                              | Shipments?                                                                    |
|----------------------------------|------------------------------------------------------------------------------------------|-------------------------------------------------------------------------------|
| All lines alike                  | [jacket: home 12 Elm St, day 0; scarf: home 12 Elm St, day 0]                            | [[jacket, scarf]]                                                             |
| Pickup mixed with delivery       | [jacket: store pickup Oslo, day 0; scarf: home 12 Elm St, day 0]                         | [[jacket], [scarf]]                                                           |
| Two items for the same store     | [jacket: store pickup Oslo, day 0; scarf: store pickup Oslo, day 0]                      | [[jacket, scarf]]                                                             |
| Gift to a different address      | [jacket: home 12 Elm St, day 0; scarf: home 9 Oak Ave, day 0]                            | [[jacket], [scarf]]                                                           |
| Pre-order alongside in-stock     | [jacket: home 12 Elm St, day 0; boots: home 12 Elm St, day 30]                           | [[jacket], [boots]]                                                           |
| Backorder alongside in-stock     | [jacket: home 12 Elm St, day 0; hat: home 12 Elm St, day 14]                             | [[jacket], [hat]]                                                             |
| Two pre-orders, same day         | [boots: home 12 Elm St, day 30; gloves: home 12 Elm St, day 30]                          | [[boots, gloves]]                                                             |
| Two pre-orders, different days   | [boots: home 12 Elm St, day 30; gloves: home 12 Elm St, day 45]                          | [[boots], [gloves]]                                                           |
| Several reasons at once          | [jacket: pickup Oslo, day 0; scarf: home 12 Elm St, day 0; boots: home 9 Oak Ave, day 30] | [[jacket], [scarf], [boots]]                                                  |
| Pickup with a later availability | [jacket: pickup Oslo, day 0; boots: pickup Oslo, day 30]                                 | [[jacket], [boots]]                                                           |

## 2. Chooses the fewest warehouses that cover a quantity

This table is for a single product with no companions. Each warehouse supplies at most what it has, and the order never takes more than it needs.

| Scenario                              | Quantity Ordered | Stock by Warehouse                                                   | Shipments From?                                     |
|---------------------------------------|------------------|----------------------------------------------------------------------|-----------------------------------------------------|
| One warehouse covers it               | 6                | [Chicago: 8, LA: 1]                                                  | [Chicago: 6]                                        |
| Exactly enough in one warehouse       | 6                | [Chicago: 6, LA: 1]                                                  | [Chicago: 6]                                        |
| One short in the biggest warehouse    | 6                | [Chicago: 5, LA: 1]                                                  | [Chicago: 5, LA: 1]                                 |
| Only a three-way split works          | 6                | [Chicago: 4, LA: 1, Houston: 1]                                      | [Chicago: 4, LA: 1, Houston: 1]                     |
| Two warehouses beat three             | 6                | [Chicago: 4, LA: 1, Houston: 1, Philadelphia: 3, Washington: 3]     | [Philadelphia: 3, Washington: 3]                    |
| Two big warehouses, one small         | 6                | [Chicago: 4, Dallas: 4, Philadelphia: 2]                             | ?                                                   |

The last row is an open question, because three different pairs all give two shipments.

### Stock that falls short of the order

If you strike these rows, the table above still states the rule, so they get their own table.

| Scenario                     | Quantity Ordered | Stock by Warehouse                  | Outcome?                 |
|------------------------------|------------------|-------------------------------------|--------------------------|
| Total stock equals the order | 6                | [Chicago: 4, LA: 1, Houston: 1]     | ships from all three     |
| Total stock one short        | 6                | [Chicago: 4, LA: 1]                 | ?                        |
| No stock anywhere            | 6                | [:]                                 | ?                        |

## 3. Keeps companion items together when one warehouse can supply both

The camera body and lens are companions. Each row orders one of each unless it says otherwise.

| Scenario                        | Items Ordered                   | Stock by Warehouse                                                                 | Shipments?                                      |
|---------------------------------|---------------------------------|------------------------------------------------------------------------------------|-------------------------------------------------|
| Both in the same warehouse      | [body: 1, lens: 1]              | [Chicago: [body: 1, lens: 1]]                                                      | [Chicago: [body, lens]]                         |
| Each in a different warehouse   | [body: 1, lens: 1]              | [Chicago: [body: 1], LA: [lens: 1]]                                                | [Chicago: [body], LA: [lens]]                   |
| Only one warehouse has both     | [body: 1, lens: 1]              | [Chicago: [body: 1], LA: [body: 1, lens: 1]]                                       | [LA: [body, lens]]                              |
| Companion pair beats a bigger stock | [body: 1, lens: 1]          | [Chicago: [body: 5, lens: 0], LA: [body: 1, lens: 1]]                              | [LA: [body, lens]]                              |
| Several pairs, one warehouse covers all | [body: 2, lens: 2]      | [Chicago: [body: 2, lens: 1], Houston: [body: 2, lens: 2]]                         | [Houston: [body, body, lens, lens]]             |
| Lens is a pre-order, body in stock | [body: 1 day 0, lens: 1 day 30] | [Chicago: [body: 1]]                                                            | ?                                               |
| Pair mixed with unrelated shirts | [body: 1, lens: 1, shirt: 6]   | [Chicago: [body: 1, lens: 1, shirt: 3], LA: [shirt: 3], Houston: [shirt: 6]]       | ?                                               |

## 4. Ships to different destinations as separate shipments, and companions too

This is the one interaction between Tables 1 and 3, and the only combined table I think is needed. Which rule wins when they collide?

| Scenario                              | Items Ordered                                                   | Shipments?                                      |
|---------------------------------------|-----------------------------------------------------------------|-------------------------------------------------|
| Companions to the same address        | [body: home 12 Elm St, lens: home 12 Elm St]                    | [[body, lens]]                                  |
| Companions to different addresses     | [body: home 12 Elm St, lens: home 9 Oak Ave]                    | ?                                               |
| Companions, one pickup and one delivery | [body: pickup Oslo, lens: home 12 Elm St]                     | ?                                               |

## Assumptions I made

- Table 1 treats availability by date. Items with different availability days go in different shipments, even for the same address.
- Table 2 minimises shipments and only then looks at anything else. I assumed an order never takes more than it needs from a warehouse.
- Companions are a preference, not a hard rule ("if possible"). They fall back to separate warehouses when no one location has both.
- A pickup counts as one destination per store.

## Open questions

1. **Tiebreak between equal splits.** When several warehouse pairs give the same shipment count, which wins? The nearest to the customer, the fewest units from a small warehouse, or the highest stock?
2. **Shortfall.** When total stock is less than the order, do we reject the order, ship what we have, or backorder the rest? This probably ties into how backorder dates work.
3. **Companion with a later availability date.** Do we hold the body until the lens arrives, or ship it now? Your "ship when available" rule and your companion rule conflict here.
4. **Companions with different destinations.** If a customer sends the body and lens to different places, do we respect that or override it? I assumed the customer's choice wins, but the table leaves it open.
5. **Companion pair against fewest shipments.** If keeping a pair together costs an extra shipment, which wins? I assumed the pair takes priority over the shipment count, but only for the pair's own items.

If you tell me the language and test framework, I can turn these into executable table-driven tests. Once you've settled the open questions, the `?` cells become real expectations.

