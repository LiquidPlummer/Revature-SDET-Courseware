# Equivalence Partitioning and Boundary Value Analysis

We can't test every possible input, so we need a way to pick a small number of values that tell us a lot. These two techniques do that, and they're normally used together.

Most of the examples here use one rule: a customer can order from 1 to 20 of an item.

## Equivalence Partitioning

**Equivalence partitioning** divides the possible inputs into groups that the system should treat in the same way. Each group is an **equivalence partition**. Groups of input that should be accepted are valid partitions, and groups that should be rejected are **invalid partitions**.

| Partition | Values | Expected result |
| :--- | :--- | :--- |
| Too low | 0 and below | Rejected |
| Valid | 1 to 20 | Accepted |
| Too high | 21 and above | Rejected |
| Not a whole number | 2.5, "abc", empty | Rejected |

One value can stand in for its whole partition because every value in it should be handled by the same logic. If a quantity of 7 is accepted, there's no reason to expect 8 to be treated differently, so testing both tells us very little more than testing one.

This depends on the partition being right. If orders of 10 or more get a discount, then 7 and 12 aren't handled the same way, and the valid range is really two partitions. The last row of the table might need splitting too, since a decimal, a word and an empty field could each be handled by different code. When we aren't sure that values are treated alike, we split the group.

## Boundary Value Analysis

Defects tend to appear at the edges of a range, because that's where someone had to make a decision. The developer chose between `<` and `<=`, or read "up to 20" as including or excluding 20. A mistake there affects the values at the edge and leaves the middle of the range working.

**Boundary value analysis** tests those edges. A boundary sits between two partitions, and in **two-value analysis** we test the last value on one side and the first value on the other:

| Boundary | Value tested | Expected result |
| :--- | :--- | :--- |
| Lower | 0 | Rejected |
| Lower | 1 | Accepted |
| Upper | 20 | Accepted |
| Upper | 21 | Rejected |

The neighboring value depends on how precise the input is. For a whole number, the value below 1 is 0. For a price in dollars and cents, the value below $50.00 is $49.99.

## Two-Value and Three-Value Analysis

**Three-value analysis** tests each boundary value and the values on both sides of it. For our rule, that means 0, 1 and 2 at the lower edge, and 19, 20 and 21 at the upper edge.

The extra value can expose a mistake that the other two miss. Suppose orders of 10 or more should get a discount:

```java
boolean getsBulkDiscount(int quantity) {
    return quantity == 10;
}
```
*A discount rule with a defect: the comparison should be `>=`, so an order of 11 gets no discount.*

Two-value analysis tests 9 and 10. Both give the right answer, so the defect is missed. Three-value analysis adds 11, which fails.

Each boundary needs more tests this way, so we save it for rules where a mistake would be costly, such as payments, or where the code is complicated. Two values are enough for most other rules.

## Using the Two Together

For an input with a valid range, the techniques fit together in three steps:

1. Use equivalence partitioning to find the groups, including the invalid ones.
2. Use boundary value analysis to choose values at the edges between them.
3. Add one value for any partition the boundary values didn't reach, such as "abc" for input that isn't a number.

Here that gives 0, 1, 20, 21, "abc" and an empty field. A typical value such as 7 is often added as well. It isn't strictly needed, since 1 and 20 already represent the valid partition, but it helps with diagnosis. If 1 fails and 7 passes, we know that the problem is at the edge.

Partitions show us which behaviors exist. Boundaries show us where one behavior turns into another.

## Inputs That Aren't Numbers

Both techniques work on anything that can be grouped, not only on numbers. Often there's a number to find, such as a length, a count or a date.

Suppose a username must be 3 to 20 characters long. The length has partitions and boundaries like any other range, so we test usernames that are 2, 3, 20 and 21 characters long. The values themselves are text, but the boundary is in how long they are.

Other inputs have groups but no order, which means that they have partitions and no boundaries:

- **Payment type:** each accepted card type is a partition, and an unsupported type is an invalid one.
- **Characters in a username:** if only letters and digits are allowed, one partition holds names made only of those, and others hold names with a space or a symbol.

## One Invalid Value at a Time

Valid partitions can be combined to save time. One order with a valid quantity, a valid address and a valid card covers three partitions at once, and if it's accepted, we know that all three were handled.

Invalid partitions need a test each. If an order has a quantity of 0 and an expired card, and it's rejected, we don't know which problem caused the rejection. The system may have stopped at the quantity without ever checking the card. The expired card check could be missing completely and this test would still pass. This is called **masking**, because one invalid value hides how another is handled.

Keeping everything else valid means that there's only one possible reason for the rejection.
