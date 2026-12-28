# Requirements, Verification and Validation

## What Makes a Requirement Testable

A **requirement** states something the product must do or a quality it must have. Testing depends on requirements because a test compares what happened with what should have happened, and the requirement is where "should" comes from. Without one, we can describe what the application does, but we can't say whether it's right.

A requirement is **testable** when two people could check it separately and reach the same verdict. That means it has to be specific, and its result has to be something we can observe.

| Hard to test | Testable |
| :--- | :--- |
| Usernames should be a reasonable length. | Usernames must be 5 to 30 characters long. |
| The search page should be fast. | Search results appear within 2 seconds for 95% of searches. |
| Invalid orders are handled properly. | An order with no items is rejected with the message "Your cart is empty." |

The statements on the left aren't useless. They show what somebody wants, but someone has to turn them into the form on the right before they can be tested.

## Missing and Conflicting Requirements

Sooner or later we'll find a rule that nobody wrote down, or two rules that can't both be true. Guessing is risky, because the test then checks our guess instead of the real expectation. A better approach is to:

1. **Write down the gap or conflict** in specific terms: "The specification doesn't say what happens when a discount code has expired."
2. **Ask the person who owns the requirement**, usually a business analyst or stakeholder, and propose an answer if we have one.
3. **Look for supporting evidence** while we wait, such as how similar features behave.
4. **Record the answer** where the whole team can see it, so that the code and the tests are based on the same decision.

If testing has to continue before there's an answer, we write down the assumption we made so that it can be checked later. An unclear requirement is a finding in its own right. Raising it early can prevent the defect it would have caused.

## Verification and Validation

**Verification** asks, "Are we building the product right?" It compares the work with its specification.

**Validation** asks, "Are we building the right product?" It compares the work with what users actually need.

A product can pass one and fail the other. Suppose a specification says that a delivery form must require a postal code. The form is built exactly that way, so it passes verification. Then customers in a country without postal codes try to order and can't. The form matches its specification, but it doesn't meet the need, so it fails validation.

The reverse can happen too. A page might leave out a field the specification asks for, while users complete their task without ever missing it. It serves the need, but it doesn't match the specification.

## Errors, Defects and Failures

These three words describe a chain of cause and effect:

- An **error** is a mistake made by a person, such as misreading a rule.
- A **defect** is the flaw that the mistake leaves in the product, such as a wrong comparison in the code. "Bug" means the same thing.
- A **failure** is the incorrect behavior that can be seen when the defect is triggered.

Suppose the requirement says that orders of $50 or more ship free.

```java
boolean shipsFree(double orderTotal) {
    return orderTotal > 50;
}
```
*A shipping rule with a defect: the comparison should be `>=`, so an order of exactly $50 is charged for shipping.*

The developer's error was reading "$50 or more" as "more than $50". The defect is the `>` in the code. The failure happens when a customer with a $50 order is charged for shipping.

An order of $40 or $60 gives the correct result, so the defect stays hidden until someone places an order of exactly $50. This is why not every defect causes a failure. The faulty code might rarely be executed, might need one particular value or sequence to matter, or might sit in a feature nobody uses. The defect is there all along, waiting for the conditions that expose it.

## Static and Dynamic Testing

**Static testing** examines work without executing it. Reviewing requirements, reviewing code and running code analysis tools are all static testing.

**Dynamic testing** executes the software and observes what it does.

The two find different things. Static testing finds defects directly, at the place where they exist. Dynamic testing finds failures, which then have to be traced back to the defect.

| Static testing tends to find | Dynamic testing tends to find |
| :--- | :--- |
| Ambiguous, missing or contradictory requirements | Wrong results for particular inputs |
| Code that can never be reached | Problems between components that only appear when they interact |
| Security mistakes visible in the code, such as a hard-coded password | Slow responses and excessive memory use |
| Departures from coding standards | Problems caused by the environment or by timing |

Static testing can begin as soon as there's a document to read, so it catches some defects before any code exists. It can't show how the running system behaves, so we need both.
