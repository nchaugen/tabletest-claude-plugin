I split the rules into four small tables, one rule each. I assumed a base ticket price of 100 so the discount arithmetic is easy to follow.

## 1. Rejects a registration with a missing name or malformed email

| Scenario                        | Name | Email           | Dietary Requirements | Accessibility Needs | Valid? | Rejection Reason?  |
|---------------------------------|------|-----------------|----------------------|---------------------|--------|--------------------|
| Name and email only             | Ada  | ada@example.com |                      |                     | yes    |                    |
| Optional fields filled in       | Ada  | ada@example.com | {vegan, none, halal} | {wheelchair access, step-free route, hearing loop} | yes | |
| Name absent                     |      | ada@example.com |                      |                     | no     | Name is required   |
| Name present but empty          | ''   | ada@example.com |                      |                     | ?      | see open question 1 |
| Email without @                 | Ada  | ada.example.com |                      |                     | no     | Email is malformed |
| Email without domain            | Ada  | ada@            |                      |                     | no     | Email is malformed |
| Email absent                    | Ada  |                 |                      |                     | no     | Email is required  |
| Both invalid                    |      | ada.example.com |                      |                     | ?      | see open question 2 |

- The dietary and accessibility cells in row 2 are value sets. They claim the optional fields never affect validity. Blank means the attendee didn't provide the field.
- "Email absent" is my assumption. You said the email must be a valid format, so I treated a missing one as invalid.

## 2. Applies the early-bird discount to registrations before the cutoff

| Scenario                  | Registration Date | Cutoff Date | Early-Bird Discount? |
|---------------------------|-------------------|-------------|----------------------|
| Day before cutoff         | 2027-02-28        | 2027-03-01  | 20%                  |
| Day after cutoff          | 2027-03-02        | 2027-03-01  | none                 |
| Exactly on cutoff date    | 2027-03-01        | 2027-03-01  | ?                    |

"Before the cutoff" suggests the cutoff day itself gets no discount. That is open question 3.

## 3. Applies the group discount to groups of 5 or more

| Scenario                  | Group Size | Minimum Group Size (Policy) | Group Discount? |
|---------------------------|------------|-----------------------------|-----------------|
| Just under the minimum    | 4          | 5                           | none            |
| Exactly at the minimum    | 5          | 5                           | 15%             |
| Single attendee           | 1          | 5                           | none            |

Larger groups such as 6 or 20 would be extra rows past the same boundary, so I left them out.

## 4. Sets the ticket price when both discounts could apply

This is the one table that needs a stacking decision. It is a combining table, so it only shows interactions. Each single-discount case is already pinned down above. The base ticket price is 100.

| Scenario              | Early-Bird Discount | Group Discount | Stacking Rule (Policy) | Ticket Price? |
|-----------------------|---------------------|----------------|------------------------|---------------|
| Early-bird only       | 20%                 | none           | {any}                  | 80            |
| Group only            | none                | 15%            | {any}                  | 85            |
| Neither               | none                | none           | {any}                  | 100           |
| Both apply, add up    | 20%                 | 15%            | additive               | 65            |
| Both apply, compound  | 20%                 | 15%            | multiplicative         | 68            |
| Both apply, best only | 20%                 | 15%            | best single discount   | 80            |
| Both apply, no stack  | 20%                 | 15%            | early-bird takes precedence | 80       |

The three "Both apply" rows with different prices (65, 68, 80) are the stacking options. Once you pick one, only that row stays and the Stacking Rule column goes away.

## Open questions

1. **Empty name:** does `''` or a whitespace-only name count as missing? I'd assume yes.
2. **Multiple errors:** does a registration with two problems report one reason or both? If both, the reason column becomes a list.
3. **Cutoff day:** is a registration on the cutoff date itself early-bird? Is the cutoff compared by date or by timestamp, and in which time zone?
4. **Stacking:** the main question, with the options in table 4. Note that 20% + 15% = 35% off, while compounding gives 32% off. The policies differ by 3 points, or 15 points against "best only".
5. **Group definition:** does group size mean attendees in one booking? Is the discount applied per attendee or to the whole booking?
6. **Mixed timing:** if a group registers together, does the early-bird date depend on when the booking was made or when each person was added?
7. **Email format:** how strict should it be (plus-addressing, subdomains, length limits)? I'd keep it to a simple structural check.
8. **Rounding:** how are discounted prices rounded, for example 68.00 against a base like 99.99?

Once you settle questions 3 and 4, the tables can go to `/tabletest` for executable `@TableTest` code. Tables 2 and 3 should be implemented as separate functions from table 4.