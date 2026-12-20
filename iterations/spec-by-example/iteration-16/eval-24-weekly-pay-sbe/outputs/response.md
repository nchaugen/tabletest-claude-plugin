I worked the rules into four small tables, one per rule, plus a list of questions I couldn't settle from your description. The weekday split, the pay arithmetic and the rate validation are separate rules, so I kept them in separate tables. Row counts are kept low: where one row already shows a boundary or a per-hour effect, I haven't added a second.

## 1. Splits weekday hours into regular and overtime at 40

| Scenario            | Weekday Hours | Overtime Threshold | Regular Hours? | Overtime Hours? |
|---------------------|---------------|--------------------|----------------|-----------------|
| Part-time week      | 32            | 40                 | 32             | 0               |
| Exactly at the limit | 40           | 40                 | 40             | 0               |
| Just past the limit | 40.5          | 40                 | 40             | 0.5             |

I used 40.5 rather than 41 because the rule is about hours past 40, so the pair should straddle the boundary at the finest unit. A row with 45 hours would add nothing.

## 2. Calculates weekly pay from hours in each pay category

Multipliers are fixed by the rules: regular 1×, overtime 1.5×, Sunday 2×, holiday 2×.

| Scenario                   | Base Rate | Regular Hours | Overtime Hours | Sunday Hours | Holiday Hours | Weekly Pay? |
|----------------------------|-----------|---------------|----------------|--------------|---------------|-------------|
| Regular hours only         | 20        | 40            | 0              | 0            | 0             | 800         |
| Overtime on top of regular | 20        | 40            | 5              | 0            | 0             | 950         |
| Sunday work only           | 20        | 0             | 0              | 8            | 0             | 320         |
| Holiday work only          | 20        | 0             | 0              | 0            | 8             | 320         |
| All categories in one week | 20        | 40            | 2              | 4            | 3             | 1140        |
| Zero base rate             | 0         | 40            | 5              | 8            | 8             | 0           |

- **Combined row:** 800 + 2×30 + 4×40 + 3×40 = 1140. This is the one row where the categories combine.
- **Per hour, not flat:** overtime appears with 0, 2 and 5 hours, and Sunday with 0, 4 and 8. That shows the premium is paid per hour and not as a flat bonus.

## 3. Rejects a negative hourly rate

| Scenario          | Base Rate | Accepted? | Rejection Reason?    |
|-------------------|-----------|-----------|----------------------|
| Zero rate         | 0         | yes       |                      |
| Just below zero   | -0.01     | no        | Negative hourly rate |

I kept the pair together. Without the rejected row, the accepted row states nothing about the rule.

## 4. Floors weekly pay at zero (open)

| Scenario                      | Base Rate | Regular Hours | Sunday Hours | Weekly Pay? | Open Question                                    |
|-------------------------------|-----------|---------------|--------------|-------------|--------------------------------------------------|
| Net correction exceeds hours  | 20        | -5            |              | 0           | Are negative hours allowed at all?               |
| Correction smaller than hours | 20        | 40            | -10          | 400         | Is the floor on the total, or on each category?  |

With a non-negative rate and non-negative hours, pay can never go below zero, so the floor does nothing. It only matters if negative hours (corrections) can be submitted. Row 2 shows the floor applied to the total: 800 − 400 = 400 (not floored per category).

## Assumptions I made

- **The 40-hour threshold counts weekday hours only.** Sunday and holiday hours don't count toward it.
- **Hours arrive already classified by day type.** The caller supplies the weekday, Sunday and holiday hours.
- **Fractional hours and decimal rates are allowed.** I haven't specified rounding.

## Questions I need you to settle

1. **Negative hours:** are they allowed (corrections)? If not, the "never below zero" rule has no observable effect, and we should say so or drop it.
2. **Holiday on a weekday:** do those hours count toward the 40 weekday hours? I assumed they don't.
3. **Holiday on a Sunday:** I assume 2×, not 4×. Is that right?
4. **Rounding:** should pay round to cents, and if so how (half-up or banker's)? For example, 33.33 × 1.5 × 1 hour gives a fraction of a cent.
5. **Zero rate:** I assumed it's valid, shown by the 0 boundary in table 3.
6. **Error type:** what should the rejection throw or return? I wrote a descriptive reason as a placeholder.

Once you've confirmed or corrected these, we can turn the tables into an executable table test and start coding.