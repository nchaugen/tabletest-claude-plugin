# Narration — 16

The agent's visible narration, thinking cost and file writes, in order, distilled from
`conversation.jsonl`. Thinking text appears when the run asked the CLI for a summary
(`thinking_display: "summarized"`); the per-block token counts appear either way.

_[~219 thinking tokens (17 deltas)]_

> (thinking) I'm treating this as a request to map out scenarios as test cases, and no language or existing project is specified, so the directory is probably empty. The spec-by-example skill fits this vague request, so I'll invoke it.

_[~1,824 thinking tokens (241 deltas)]_

> (thinking) I'm going to answer in chat rather than writing a document, with example tables and stated assumptions. I'm grouping items into shipments by their fulfilment constraints, which could be one table of items with their method, address, and availability date, producing shipments as output.
> 
> I'm now settling on one table that covers how each item is fulfilled, with its method, address, and availability date, and I'll mention the shipment-grouping and warehouse-allocation concerns in brief.
> 
> I'm now setting up the allocation table: for each order, the quantity needed, the stock held by each warehouse, and the shipment split as a map of warehouse to quantity. The first case is where one warehouse holds enough to fill the whole order, so it ships as a single shipment, with the tie-break between warehouses still left open. The second case is a stock layout where a greedy pick by largest stock would need three shipments, while the minimal answer uses two, which shows why minimising shipments matters more than taking the biggest warehouse first.
> 
> Now I'm working through the allocation cases: a combination of warehouses that covers the whole order, with the insufficient-stock case still open as to whether it gets rejected or backordered. I'm also noting the tie-break question for equally minimal combinations, which I'll leave marked as open rather than decide it here.
> 
> I'm working out the companion-item cases now: a camera body and its lens at the same warehouse ship together, but if they sit in different warehouses I'd get two shipments, with the "if possible" fallback still unresolved. I'm leaving open whether to hold one until the other is available, and I'm skipping the exact split for the partial-stock case.
> 
> I'm working through a companion case now: if one shirt order needs stock from two warehouses, I'd like to see whether the camera and lens can still sit together in one shipment.
> 
> I'm working through a case where the shirt is only at Chicago, and the camera is at Chicago and LA, with the lens only at LA. I'm checking whether keeping the companions together adds a shipment compared with the fewest-shipments plan, and I haven't settled on an example where it does yet.
> 
> I'm checking a companion case where the camera and lens can't both be in one warehouse, so I'm looking for an example where keeping them together costs an extra shipment compared with the fewest-shipments plan.
> 
> I'm laying out the delivery scenarios for the grouping table: everything in stock to one address as a single shipment, a mix of pickup and delivery, a gift going to a second address, and backordered items with different or shared availability dates.
> 
> I'm sketching the order-line notation for the grouping table, with each line given as an item, its method, its address, and how many days until it's available. I'm also leaving open whether a companion item fulfilled differently from its partner should be split out, and noting it as a question to raise.
> 
> I'm settling on the answer format now: no code, since no language or stack has been named, and I'll offer to turn the tables into test cases if that's useful.

I haven't written any code, because there's no codebase or language here yet. Below is a set of example tables to confirm or correct with the team. Once they're settled, they convert directly into `@TableTest` or a parametrised test in whatever language you use.

I split the behaviour into four rules, one table each, because they vary along different axes:

1. **Grouping lines into shipments** (pickup vs delivery, address, availability)
2. **Allocating one line's quantity across warehouses** (fewest shipments)
3. **Keeping companion items together**
4. **Precedence between companions and fewest shipments**

## Assumptions

- A shipment is the combination of fulfilment method, destination (address or store) and availability date. Lines that share all three go together.
- Pre-orders and backorders are treated the same. Only the date they become available matters.
- **Companions beat "fewest shipments".** You said companions should ship together "if possible". I read that as taking priority over the count, and table 4 shows what that costs.
- If companions can't be co-located, they ship separately rather than being held back.
- In the notation, `(delivery, Home, 0)` means method, destination, and days until available. Day 0 means in stock.

## 1. Groups order lines into shipments by method, destination and availability

| Scenario                         | Order Lines                                                                  | Shipments?                              |
|----------------------------------|------------------------------------------------------------------------------|-----------------------------------------|
| Everything alike                 | [shirt (delivery, Home, 0), mug (delivery, Home, 0)]                         | [[shirt, mug]]                          |
| Pickup mixed with delivery       | [shirt (pickup, Oslo Store, 0), mug (delivery, Home, 0)]                     | [[shirt], [mug]]                        |
| Gift to a second address         | [shirt (delivery, Home, 0), mug (delivery, Mum's House, 0)]                  | [[shirt], [mug]]                        |
| Pickup at two different stores   | [shirt (pickup, Oslo Store, 0), mug (pickup, Bergen Store, 0)]               | [[shirt], [mug]]                        |
| In stock plus a later arrival    | [shirt (delivery, Home, 0), console (delivery, Home, 14)]                    | [[shirt], [console]]                    |
| Two later arrivals, same day     | [console (delivery, Home, {14}), game (delivery, Home, {14})]                | [[console, game]]                       |
| Two later arrivals, different days | [console (delivery, Home, 14), game (delivery, Home, 30)]                  | [[console], [game]]                     |
| All three differences at once    | [shirt (pickup, Oslo Store, 0), mug (delivery, Mum's House, 0), console (delivery, Home, 14)] | [[shirt], [mug], [console]] |

- **Two later arrivals, same day:** this should hold whether the lines are pre-orders or backorders. I wrote the value set `{14}` as a placeholder, and the real row should use `{pre-order, backorder}` as a column.
- **Last row:** it only shows that the splits add up. If you want it dropped as redundant, say so.

## 2. Splits one line's quantity across the fewest warehouses

| Scenario                                  | Quantity Ordered | Stock By Warehouse                                                     | Shipments?                          |
|-------------------------------------------|------------------|------------------------------------------------------------------------|-------------------------------------|
| One warehouse covers it                   | 6                | [Chicago: 6, LA: 2]                                                    | [Chicago: 6]                        |
| Only a three-way combination covers it    | 6                | [Chicago: 4, LA: 1, Houston: 1]                                        | [Chicago: 4, LA: 1, Houston: 1]     |
| Two small warehouses beat one big one     | 6                | [Chicago: 4, LA: 1, Houston: 1, Philadelphia: 3, Washington: 3]       | [Philadelphia: 3, Washington: 3]    |
| Stock short by one unit                   | 6                | [Chicago: 4, LA: 1]                                                    | rejected (insufficient stock)       |
| Exactly enough in total                   | 6                | [Chicago: 4, LA: 1, Houston: 1]                                        | see row 2                           |

- **Row 3:** this is the key row. Picking the biggest warehouse first (Chicago with 4) would need three shipments. The minimum is two.
- **Last row:** it duplicates row 2, so drop it. Row 2 is already the "exactly enough" boundary, and row 4 is "one short".
- **Open:** ties between equally small combinations. Philadelphia 3 + Washington 3 vs Chicago 4 + LA 2 both make two shipments. Which wins: nearest to the customer, cheapest, or the most stock left over?
- **Open:** insufficient stock. Should it reject the order, or backorder the remainder as a later shipment (table 1)?

## 3. Ships companion items from one warehouse when one can supply both

| Scenario                         | Camera Body Stock                | Matching Lens Stock    | Shipments?                              |
|----------------------------------|----------------------------------|------------------------|-----------------------------------------|
| Both at the same warehouse       | [Chicago: 1]                     | [Chicago: 1]           | [Chicago: [camera, lens]]               |
| Several can supply both          | [Chicago: 1, LA: 1]              | [Chicago: 1, LA: 1]    | [{Chicago, LA}: [camera, lens]]         |
| Body at one, lens at another     | [Chicago: 1]                     | [LA: 1]                | [Chicago: [camera], LA: [lens]]         |
| Only one warehouse has both      | [Chicago: 1, LA: 1]              | [LA: 1]                | [LA: [camera, lens]]                    |

- **Row 2:** `{Chicago, LA}` means either answer is acceptable. The tie-break is the same open question as in table 2.
- **Row 3:** this is the fallback when companions can't be co-located. It is where my "ship separately" assumption applies.

## 4. Keeps companions together even when it costs an extra shipment

| Scenario                                        | Stock By Warehouse                                                                 | Companions        | Shipments?                                                       |
|-------------------------------------------------|------------------------------------------------------------------------------------|-------------------|------------------------------------------------------------------|
| Co-locating the pair adds a shipment            | shirt [Chicago], hat [LA], camera [Chicago, Houston], lens [LA, Houston]           | [camera, lens]    | [Houston: [camera, lens], Chicago: [shirt], LA: [hat]]          |
| Same stock, no companion link                   | shirt [Chicago], hat [LA], camera [Chicago, Houston], lens [LA, Houston]           | none              | [Chicago: [shirt, camera], LA: [hat, lens]]                     |

Without the companion link, two shipments are enough. With it, the pair must ship from Houston, so the total is three.

## Open questions

1. Is the companion-first precedence in table 4 correct?
2. What is the tie-break between equally small warehouse combinations?
3. What happens when stock is short? Reject the order, or backorder the remainder?
4. What happens to companions that have different fulfilment, such as a lens for pickup and the body for delivery? Do they stay together, or does fulfilment win?
5. Do pickup lines need to come from the warehouse that serves that store, or can they be transferred? That would add a warehouse-to-store column.
6. What if the camera is in stock and the lens is a backorder? Is the camera held until the lens arrives, or does it ship now?
7. Is there any limit or cost trade-off, such as a fourth warehouse being acceptable if it avoids a very long delay?

Tell me the language and test framework and I'll turn the confirmed tables into executable tests. A few corrections to these tables first would save rework.

