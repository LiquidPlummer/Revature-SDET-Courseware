# Reviewing and Refactoring AI-Generated Tests

## Reviewing Generated Code

Generated tests are easy to trust. They compile, they have sensible names, and they pass. None of that shows that they'd catch a defect. Whoever commits the tests is responsible for them, whether a person or a model wrote them.

We review generated tests with four questions:

1. Can each test fail?
2. Does each expected result come from the requirement?
3. Does the data cover the cases that matter?
4. Would we be able to maintain this code?

The first three need the most care, because the mistakes they look for don't show up when the tests are run. The fourth is the same review we'd give anyone's code: unused parts, repeated steps, invented methods, and names that don't match what the test does.

The examples below use a class that applies discount codes. SAVE10 takes 10% off the total, so $40 becomes $36. SPRING20 has expired, so it's refused with an exception whose message is "This code has expired."

## Tests That Verify Nothing

A test can pass without checking anything useful. These are the usual ways.

**There's no assertion.** The method is called and the result is ignored, so the test passes unless an exception is thrown:

```java
@Test
void appliesDiscount() {
    discounts.totalAfter(40, "SAVE10");
}
```
*Passes whatever total is returned.*

**The assertion is too loose.** It's true for the right answer and for many wrong ones:

```java
@Test
void discountLowersTheTotal() {
    assertTrue(discounts.totalAfter(40, "SAVE10") < 40);
}
```
*Passes for a total of $36, and also for $39 or $0. `assertEquals(36, ...)` passes only for the right one.*

**The assertion can be skipped.** Here it's inside a `catch` block, which is run only if the exception is thrown:

```java
@Test
void expiredCodeIsRefused() {
    try {
        discounts.totalAfter(40, "SPRING20");
    } catch (IllegalArgumentException e) {
        assertEquals("This code has expired.", e.getMessage());
    }
}
```
*Passes if the expired code is accepted, because the assertion is never reached. `assertThrows` fails in that case.*

**The test checks its own mock.** The mock returns what we told it to return, and none of our code is run:

```java
@Test
void returnsDiscountedTotal() {
    DiscountCalculator mock = mock(DiscountCalculator.class);
    when(mock.totalAfter(40, "SAVE10")).thenReturn(36);

    assertEquals(36, mock.totalAfter(40, "SAVE10"));
}
```
*Tests Mockito, not the discount. A mock should replace something the code under test depends on, never the code under test itself.*

Coverage doesn't reveal any of these. The first three tests run the discount code, so its lines count as covered.

## Making a Test Fail on Purpose

The surest way to find out whether a test can fail is to make it fail. We break the behavior it's meant to check, for example by changing the discount from 10% to 20%, run the test, and then undo the change.

- **If it fails**, it does check that behavior. The message also shows us whether someone else could understand the failure: "expected: <36> but was: <32>" is clear.
- **If it still passes**, it isn't checking what its name says. We improve the assertion or delete the test.

It matters how we break it. Changing the expected value in the test shows only that the assertion is reached. Changing the code shows that the test notices when the behavior is wrong, and that's what we need to know.

This tells us that a test is sensitive to a change. It doesn't tell us that the expected result was right in the first place.

## Requirement or Current Behavior?

When a model writes tests from the code alone, the code is its only source of expected results. The tests then describe what the code does now, defects included.

The requirement says that a shopper can order from 1 to 20 of an item. This is the code, and a test generated from it:

```java
public class QuantityRule {
    public boolean isAllowed(int quantity) {
        return quantity >= 1 && quantity < 20;
    }
}
```
*The code under test. It refuses 20, which the requirement allows.*

```java
@Test
void twentyIsNotAllowed() {
    assertFalse(rule.isAllowed(20));
}
```
*The generated test passes, and it would fail if someone fixed the defect.*

The test looks careful. It even checks a boundary value. We can't see the problem by reading the test, or by comparing it with the code, because those two agree. We have to compare it with something else:

1. Take the input from the test: a quantity of 20.
2. Work out the expected result from the requirement, without looking at the code: 20 is allowed.
3. Compare that with the assertion: it says 20 isn't allowed, so the test is wrong.

If we can't find a requirement that gives the expected result, the assertion probably came from the code. There are other signs too: a test name that describes how the code works, an odd value that nobody asked for, or an expected value worked out with the same formula as the code. When the requirement really doesn't say, we ask the product owner.

Once the test is corrected, it fails. That's the right outcome, because it reports a defect in the code.

### When One Model Writes Both

The same risk grows when one model writes the code and its tests. If it misunderstands the requirement, it's likely to make the same mistake in both places, and the two will agree. A passing run then shows only that the code matches the model's understanding, not that either matches the requirement.

Tests are useful because they're a second, separate look at what the code should do. We can keep that separation by:

- writing the expected results ourselves, or checking each one against the requirement
- asking for the tests from the requirement, in a new chat, without the code's logic
- having a person who knows the requirement review the tests

Using a different model for the tests may help, but if the requirement is unclear, both models can misread it in the same way.

## Reviewing Generated Test Data

Generated data often looks varied without covering much. For the quantity rule, a model might offer 5, 10 and 15. Those are three values from the same partition, so they're really one test.

We work out the partitions and boundary values from the requirement, and compare our list with the data. These are the gaps to look for:

- **Missing boundaries**: 0, 1, 20 and 21 for the quantity rule
- **Missing partitions**, especially invalid ones, such as a negative quantity
- **Empty and missing values**, such as an empty code or `null`
- **Awkward text**: spaces before or after a code, lower case, accented letters, very long input
- **Combinations**: an expired code on an empty cart, when each has been tested only by itself
- **Rules that aren't visible in the code.** If the code forgot a rule, data based on the code will miss it too.

We also look for data that's there but shouldn't be:

- **Repeats** that add running time and nothing else
- **Impossible values**, such as an order that was delivered before it was placed
- **Data that looks real.** A name with a real address or card number has no place in a test.

## Refactoring Automation Code with AI

**Refactoring** changes how code is organized without changing what it does. AI is useful for the repetitive parts, such as moving locators into page objects, removing repeated steps or giving things better names.

The risk is that a check gets weaker along the way, and the tests still pass. Here the page object is an improvement, but the assertion has changed too:

```java
// Before
driver.findElement(By.id("discount-code")).sendKeys("SAVE10");
driver.findElement(By.id("apply-discount")).click();
assertEquals("$36.00", driver.findElement(By.id("total")).getText());

// After
cartPage.applyDiscountCode("SAVE10");
assertTrue(cartPage.getTotal().contains("36"));
```
*A refactoring that weakened a check. The new assertion also passes for "$136.00" and "$40.36".*

Other changes to watch for are a removed assertion, a test that's now disabled, an exception that's caught and ignored, and several tests merged into one that checks less.

These steps keep the checks as strong as they were:

1. **Start with passing tests and a commit**, so that any difference comes from the refactoring.
2. **Set limits in the prompt**: "Move the locators into a page object. Don't change any assertion, expected value or test name."
3. **Make one kind of change at a time.** A small change can be read properly.
4. **Read the differences, assertions first.** Each check in the old version should be in the new one, just as strict.
5. **Run the tests, and compare the number run** with the number before. A missing test doesn't show up as a failure.
6. **Break the code on purpose again.** The tests that caught the change before should still catch it.

A passing run isn't enough here. For application code, the tests tell us whether a refactoring went wrong. When we refactor the tests themselves, nothing is testing them, so reading the changes and making the tests fail are what we have instead.
