# Test-Driven Development

In **test-driven development (TDD)**, we write a test before the code it tests. The work moves in short cycles called **red, green, refactor**, named after the colors many tools use for failing and passing tests.

Suppose members should get free shipping, and `shippingCost` always returns 8 so far.

**1. Red: write a test that fails.** The test describes the next small piece of behavior:

```java
@Test
void memberShipsFree() {
    assertEquals(0.00, calculator.shippingCost(20.00, true));
}
```
*A test for behavior that doesn't exist yet.*

Seeing it fail is part of the step. It shows that the behavior really is missing and that the test is able to detect that. A test that passes before we've written anything isn't checking what we think it is.

**2. Green: write just enough code to pass.**

```java
double shippingCost(double orderTotal, boolean isMember) {
    if (isMember) {
        return 0.00;
    }
    return 8.00;
}
```
*The simplest code that passes the test and all of the earlier ones.*

The aim is working behavior, not polished code. Stopping here keeps us from adding features nobody has asked for.

**3. Refactor: improve the code without changing what it does.** We might rename something or remove duplication. The tests are run again after each change, so a mistake shows up immediately.

Then the cycle starts again with the next piece of behavior, such as free shipping at $50.

## How It Influences Design

Writing the test first means that we use the code before it exists. That puts us in the position of the caller, deciding what the method should be named, what it needs, and what it should return.

It also makes awkward designs uncomfortable early. If a test needs a database and six other objects just to check a price, we notice before the class is built around them. The easy way out is usually a smaller class that's given what it needs, which is also easier to change later.

TDD doesn't replace the test design techniques from earlier units. The person writing the test and the code has one understanding of the requirement, and if it's wrong, both will be wrong together.
