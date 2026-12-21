I've worked the rules through as four small tables, plus the assumptions I made and the questions still open. I didn't write any code or files. Where the rules were silent I picked the most likely reading and marked it, so please challenge those rows.

## Assumptions

1. **Hours arrive already sorted by day type** (weekday, Sunday or holiday). Table 4 covers the case where they arrive as dated entries instead.
2. **Only weekday hours count toward the 40.** Sunday and holiday hours never push weekday hours into overtime.
3. **Saturday is an ordinary weekday.** Only Sunday is special in your rules.
4. **A holiday that falls on a Sunday is paid 2× once, not 4×.**
5. **Hours can be fractional** (7.5 and so on), and a rate of 0 is allowed because only negative rates are rejected.

## 1. Splits weekday hours into regular and overtime at the weekly threshold

The Sunday and holiday columns hold value sets. They state that those hours don't change the split. If they did count toward the 40, the 40-hour row would show 8 overtime hours.

| Scenario | Weekday Hours | Overtime Threshold | Sunday Hours | Holiday Hours | Regular Hours? | Overtime Hours? |
|---|---|---|---|---|---|---|
| No hours worked | 0 | 40 | 0 | 0 | 0 | 0 |
| Below the threshold | 39 | 40 | 0 | 0 | 39 | 0 |
| Exactly at the threshold | 40 | 40 | 0 | 0 | 40 | 0 |
| First hour past the threshold | 41 | 40 | 0 | 0 | 40 | 1 |
| Weekend and holiday work alongside a full week | 40 | 40 | {0, 8} | {0, 8} | 40 | 0 |

## 2. Sums weekly pay from regular, overtime, Sunday and holiday hours

The multipliers are fixed by the rule and don't vary: regular 1×, overtime 1.5×, Sunday and holiday 2×. In the fractional row the Sunday hours are 1.5 and the rate is 18.50, so 1.5 × 18.50 × 2 = 55.50.

| Scenario | Hourly Rate | Regular Hours | Overtime Hours | Sunday Hours | Holiday Hours | Weekly Pay? |
|---|---|---|---|---|---|---|
| No hours worked | 20 | 0 | 0 | 0 | 0 | 0 |
| Part week, regular only | 20 | 25 | 0 | 0 | 0 | 500 |
| Full regular week | 20 | 40 | 0 | 0 | 0 | 800 |
| Full week plus overtime | 20 | 40 | 5 | 0 | 0 | 950 |
| Sunday only | 20 | 0 | 0 | 8 | 0 | 320 |
| Holiday only | 20 | 0 | 0 | 0 | 8 | 320 |
| All four kinds of hours | 20 | 40 | 2 | 6 | 8 | 1420 |
| Fractional hours and rate | 18.50 | 7.5 | 0 | 1.5 | 0 | 194.25 |
| Zero rate | 0 | 40 | 5 | 8 | 8 | 0 |
| Overtime that lands on a fraction of a cent | 10.01 | 0 | 1 | 0 | 0 | **open: 15.015 rounds to ?** |

The "All four kinds" row is the one that shows the pieces combining. The row with 0, 25 and 40 regular hours shows that regular hours are paid per hour and not as a flat amount.

## 3. Rejects a negative hourly rate

| Scenario | Hourly Rate | Rejection Reason? |
|---|---|---|
| Just below zero | -0.01 | Negative hourly rate |
| Exactly zero | 0 | |

## 4. Classifies a worked day as weekday, Sunday or holiday

This table is only needed if the system receives dated entries, which is open question 3.

| Scenario | Day | Public Holiday | Day Type? |
|---|---|---|---|
| Ordinary working day | Wednesday | no | weekday |
| Saturday | Saturday | no | weekday |
| Holiday on a working day | Wednesday | yes | holiday |
| Sunday | Sunday | no | Sunday |
| Holiday on a Sunday | Sunday | yes | holiday |

## Open questions

1. **Floor at zero.** With a non-negative rate and non-negative hours, pay can never go below zero, so the floor rule can't trigger. It only matters if negative hours (corrections) are allowed. If they are, I need to know whether the floor applies to the total or to each category. The two readings differ in the second row below.

   | Scenario | Hourly Rate | Weekday Hours | Sunday Hours | Holiday Hours | Weekly Pay? |
   |---|---|---|---|---|---|
   | Correction exceeds all earnings | 20 | -5 | 0 | 0 | 0 |
   | Correction offset by Sunday work | 20 | -5 | 2 | 0 | **open: 0 if floored per category, otherwise -20, which floors to 0** |

   My proposal is to floor only the total. The alternative is to reject negative hours outright, which makes the floor unreachable.

2. **Rounding.** What is the rule for fractions of a cent, and does rounding happen per hour category or on the total?
3. **Dated entries.** Does the system receive hours already sorted by day type, or dated entries? Table 4 is only needed for dated entries.
4. **Hour granularity.** Are hours measured in quarter-hours or minutes? That decides which row straddles the 40-hour boundary. I used whole hours, with 41 as the first value past 40.

If you agree on tables 1–3 and the open questions get answers, the tables map directly onto `@TableTest` classes. The three tables suggest three units: a classifier for hours, a pay calculator and a rate validator.