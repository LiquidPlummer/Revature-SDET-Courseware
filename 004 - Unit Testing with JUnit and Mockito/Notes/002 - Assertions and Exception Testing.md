# Assertions and Exception Testing

## Common Assertions

An **assertion** compares what happened with what should have happened, and fails the test if they don't match. JUnit's assertions are static methods in the `Assertions` class:

| Assertion | Checks that |
| :--- | :--- |
| `assertEquals(expected, actual)` | Two values are equal |
| `assertTrue(condition)`, `assertFalse(condition)` | A condition is true or false |
| `assertNull(value)`, `assertNotNull(value)` | A value is or isn't null |
| `assertThrows(type, code)` | The code throws an exception of that type |
| `assertAll(checks)` | Every check in a group passes |

In `assertEquals`, the expected value comes first. If we swap them, the test still passes and fails at the right times, but the message is backward and sends the reader in the wrong direction.

For calculated `double` values, we add a tolerance as a third argument, as in `assertEquals(0.3, total, 0.001)`, because decimal arithmetic isn't always exact.

## Failures and Unexpected Exceptions

A test can go wrong in two ways, and most tools report them separately:

- A **failure** means that an assertion didn't hold. The code was executed to the end and gave an answer, but the answer wasn't the one we expected. "Expected 0.0 but was 8.0" points to the logic or to the expected value.
- An **error** means that an unexpected exception stopped the test before it could check anything. A `NullPointerException` says nothing about whether the shipping cost is right. We follow the stack trace to see where it came from.

An error may come from the code being tested, but it may also come from the test, such as a missing file or an object that was never created. That makes the first question different. For a failure, we ask, "Which is wrong, the result or the expectation?" For an error, we ask, "Where did this come from, the code or the setup?"

## Testing for an Exception

Sometimes throwing an exception is the correct behavior. A cart that accepts 1 to 20 of an item should refuse a quantity of 0:

```java
@Test
void quantityOfZeroIsRejected() {
    Cart cart = new Cart();

    IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> cart.add("notebook", 0));

    assertEquals("Quantity must be from 1 to 20", exception.getMessage());
}
```
*A test that passes only if adding a quantity of 0 throws the expected exception.*

`assertThrows` runs the code in the lambda. If it throws the expected type, or a subclass of it, the exception is returned so that we can check its details. If it throws nothing or something else, the test fails.

Failing when nothing is thrown is the whole point. The requirement is that the quantity is refused. If the method quietly accepts it, the rule is missing, and that's exactly the defect we're looking for. Older tests often get this wrong:

```java
@Test
void quantityOfZeroIsRejected() {
    try {
        cart.add("notebook", 0);
    } catch (IllegalArgumentException e) {
        assertEquals("Quantity must be from 1 to 20", e.getMessage());
    }
}
```
*A test with a mistake: if no exception is thrown, the catch block is skipped and the test passes.*

The lambda should hold only the call that's expected to throw. If the setup is inside it too, an exception from the setup could satisfy the test by accident.

## Checking Several Things Together

Normally, the first assertion that fails ends the test, and the ones after it are never checked. `assertAll` runs every check in the group and reports all of the failures together:

```java
@Test
void confirmationShowsTheOrderDetails() {
    Confirmation confirmation = service.confirm(order);

    assertAll(
            () -> assertEquals("Sam", confirmation.getCustomerName()),
            () -> assertEquals(2, confirmation.getItemCount()),
            () -> assertEquals(36.00, confirmation.getTotal()));
}
```
*Three checks on one result. If two of them are wrong, the report shows both.*

This is useful when the checks are separate facts about one result. Seeing that the name and the total are both wrong, while the count is right, says more about the cause than the first failure would. It also saves fixing one problem only to discover the next.

It doesn't help when the checks depend on each other. If `confirmation` is null, all three will fail with the same exception. In that case, a plain `assertNotNull` first gives a clearer message.

## One Behavior per Test

A test should check one behavior, which isn't the same as having one assertion. The three checks above describe a single behavior: the confirmation shows the order's details. They belong together, because they all examine the result of one action.

Signs that a test should be split:

- **It acts more than once.** It adds an item and checks the count, then removes the item and checks again, then applies a discount and checks the total.
- **Its name needs "and."** A test called `addsItemAndAppliesDiscount` is two tests.
- **Its assertions would fail for unrelated reasons.** If one is about shipping and another is about the confirmation email, a failure doesn't tell us which behavior is broken until we read further.

Splitting them means that each test's name says what's broken, and that a failure in the first behavior doesn't prevent the second from being checked.
