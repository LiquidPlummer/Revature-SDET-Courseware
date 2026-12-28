# Statement and Branch Coverage

## White Box Testing

**White box testing** designs tests from the structure of the code. Instead of asking what the system should do, we look at the statements and decisions in the code and ask which of them our tests have executed.

It can reveal things that black box testing can't:

- **Code that no test has reached.** A developer may have added special handling for orders over 1,000 items without it appearing in any requirement. Tests based on the requirements have no reason to try it.
- **Code that can't be reached at all**, because an earlier condition always prevents it.

It also has a blind spot. White box testing can only examine code that exists. If a requirement was never implemented, there's no code for it, and nothing in the code shows that it's missing. Tests based on requirements would catch that, so we use both.

**Coverage** is the percentage of some part of the code that was executed while the tests were run. Different kinds of coverage count different parts.

## Statement Coverage

**Statement coverage** is the percentage of executable statements that were executed. We'll use this method as an example:

```java
double shippingCost(double orderTotal, boolean isMember) {
    double cost = 8;
    if (orderTotal >= 50 || isMember) {
        cost = 0;
    }
    return cost;
}
```
*A shipping rule: orders of $50 or more ship free, and members always get free shipping.*

One test with a $60 order from a non-member executes every statement, including `cost = 0`. That's 100% statement coverage from a single test. Yet we've never tested a customer who has to pay. If the first line set the cost to 80 instead of 8, this test would still pass.

## Branch Coverage

Every decision in the code has outcomes, and each outcome is a **branch**. An `if` has two: one for when its condition is true and one for when it's false. **Branch coverage** is the percentage of those branches that were taken.

The $60 test takes only the true branch, so branch coverage is 50%. The false branch has no statements of its own, which is why statement coverage didn't reveal that it was missing. Adding a $20 order from a non-member takes the false branch and brings branch coverage to 100%.

Full branch coverage includes full statement coverage, because every reachable statement sits on some branch. If every branch was taken, every statement along the way was executed. It doesn't work in reverse, because a branch can be skipped without leaving any statement unexecuted, as the $60 test shows.

## Testing Each Condition

The decision in our example is a **compound decision**, because it's built from two conditions: `orderTotal >= 50` and `isMember`. Branch coverage looks only at the overall outcome. **Condition testing** goes further and checks that each condition has been both true and false.

| Test | `orderTotal >= 50` | `isMember` | Overall outcome |
| :--- | :--- | :--- | :--- |
| $60, non-member | True | Not evaluated | True |
| $20, non-member | False | False | False |
| $20, member | False | True | True |

The first two tests give full branch coverage, but neither one is for a member. If the developer had forgotten `|| isMember`, both would still pass. The third test is the one that would fail.

The first row says "Not evaluated" because Java stops evaluating an `||` as soon as the left side is true. The same thing happens with `&&` when the left side is false. This makes it easy to believe that a condition has been tested when it was never evaluated.

## What Coverage Doesn't Show

Coverage shows that code was executed. It doesn't show that the code is right. A suite can reach 100% and still miss defects, because:

- **The result may not have been checked.** A test that calls `shippingCost` and ignores the answer gives the same coverage as one that checks it.
- **The revealing value may not have been used.** Tests with $20 and $60 take both branches whether the code says `>=` or `>`. Only a test with exactly $50 shows the difference.
- **Code may be missing.** A rule that was never implemented doesn't lower the percentage.

Low coverage is the more useful signal. If an important method has 10% coverage, we know that it's mostly untested. If it has 100%, we still have to ask how good the tests are.

## Coverage as a Goal

When a team is judged on a percentage, people find the quickest way to raise it. They write tests that call code without checking the result, or test simple getters and setters while a complicated payment rule stays at 40%. The number goes up and the suite takes longer to run and maintain, but it isn't any better at finding defects.

Coverage works better as a question than as a target. We look at what wasn't executed, ask whether it matters, and add a test if it does.
