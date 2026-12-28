# Mocking, Stubbing and Verifying with Mockito

**Mockito** is a Java library that creates test doubles, so that we don't have to write classes for them by hand. We'll use it to test the `OrderService` from the previous notes, which checks a `StockRepository` and then sends a confirmation through an `EmailSender`.

## Creating and Stubbing a Mock

```java
@Test
void orderIsAcceptedWhenStockIsAvailable() {
    StockRepository stock = mock(StockRepository.class);
    EmailSender email = mock(EmailSender.class);
    when(stock.countAvailable("notebook")).thenReturn(5);
    OrderService service = new OrderService(stock, email);

    boolean accepted = service.placeOrder("notebook", 2, "sam@example.com");

    assertTrue(accepted);
}
```
*A test that uses two mocks. Only the stock repository needs a prepared answer.*

`mock` creates an object that looks like a `StockRepository` but has none of its real behavior. `when(...).thenReturn(...)` is **stubbing**: it sets the answer for a particular call.

A stub applies only to the arguments it was given. Here, asking for `"notebook"` returns 5, and asking for anything else doesn't. When the exact value doesn't matter, we can use a matcher, as in `when(stock.countAvailable(anyString()))`. If one argument in a call is a matcher, all of them have to be, so a fixed value is written as `eq("notebook")`.

## Calls That Haven't Been Stubbed

A mock doesn't complain about a call that nobody prepared. It returns an empty value for the type: `0` for numbers, `false` for a `boolean`, an empty collection for a `List`, and `null` for most other objects.

That's convenient, because we only have to stub what the test needs. It can also make a test pass for the wrong reason:

```java
@Test
void orderIsRejectedWhenStockIsTooLow() {
    when(stock.countAvailable("notebok")).thenReturn(1);

    assertFalse(service.placeOrder("notebook", 2, "sam@example.com"));
}
```
*A test with a mistake: the product name is misspelled in the stub.*

The stub is never used. The real call is for `"notebook"`, which hasn't been stubbed, so it returns 0. The order is rejected and the test passes, but it never tested a stock level of 1.

Unstubbed calls that return `null` tend to cause the opposite problem, a `NullPointerException` some distance from the real cause. Either way, it's worth stubbing any value that the test's result depends on, even when the empty value would happen to work. Mockito can also catch this mistake for us, as we'll see next.

## Using Annotations

Creating the mocks and the service in every test is repetitive. Annotations do it for us:

```java
@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    @Mock
    private StockRepository stock;

    @Mock
    private EmailSender email;

    @InjectMocks
    private OrderService service;

    @Test
    void orderIsAcceptedWhenStockIsAvailable() {
        when(stock.countAvailable("notebook")).thenReturn(5);

        assertTrue(service.placeOrder("notebook", 2, "sam@example.com"));
    }
}
```
*The same test with annotations. The mocks and the service are created again for each test.*

- `@ExtendWith(MockitoExtension.class)` connects Mockito to JUnit. Without it, the fields stay `null`.
- `@Mock` creates a mock for the field.
- `@InjectMocks` creates the real object we're testing and passes the mocks to it.

The extension also makes Mockito stricter. A test fails if it contains a stub that was never used, or if a stubbed method is called with different arguments. The misspelled `"notebok"` would be reported instead of passing quietly.

`@InjectMocks` depends on the design of the class. It works best when the dependencies are constructor parameters. If they aren't, Mockito tries setters and then fields. If the class creates its own dependencies with `new` inside a method, no annotation can replace them. And if a constructor needs something we haven't mocked, Mockito passes `null` without reporting a problem, and the test fails later with a `NullPointerException`. Calling the constructor ourselves avoids that, because a missing dependency is then a compile error.

On Java 21, Mockito prints a warning about loading a Java agent when the tests start. The tests still work, and a build setting described in Mockito's documentation removes the warning.

## Stubbing an Exception

Some situations are hard to produce on purpose, such as a database that stops responding. With a stub, we only have to say so:

```java
@Test
void noEmailIsSentWhenStockCannotBeChecked() {
    when(stock.countAvailable("notebook"))
            .thenThrow(new IllegalStateException("Database unavailable"));

    assertThrows(IllegalStateException.class,
            () -> service.placeOrder("notebook", 2, "sam@example.com"));

    verify(email, never()).send(anyString(), anyString());
}
```
*A test of what happens when a dependency fails.*

This lets us test how our code handles trouble: whether it passes the problem on, tries again, shows a helpful message or leaves something half finished. Error handling is easy to get wrong and rarely exercised by hand, so it's worth testing.

For a method that returns nothing, the order is reversed: `doThrow(new IllegalStateException()).when(email).send(anyString(), anyString())`.

## Verifying Calls

`verify` checks that a call was made:

```java
@Test
void confirmationIsSentToTheCustomer() {
    when(stock.countAvailable("notebook")).thenReturn(5);

    service.placeOrder("notebook", 2, "sam@example.com");

    verify(email).send("sam@example.com", "Order confirmed");
}
```
*A test that the email was sent once, with the right address and message.*

By default, the call must have been made exactly once. `verify(email, times(2))` expects two calls, and `verify(email, never())` expects none.

Verifying adds something when the call itself is the behavior we care about:

- **There's no result to check.** `send` returns nothing, and the order would be accepted whether or not the email was sent.
- **Something must not happen**, such as a confirmation for an order that was refused, or a card being charged twice.

It adds nothing when the result already proves the point. If an order is accepted because the stock is 5, the repository must have been asked. Writing `verify(stock).countAvailable("notebook")` as well only records how the method does its job.

That has a cost. Tests that verify every call are tied to the details of the code. If we later change `OrderService` to look up stock for several products at once, its behavior stays the same, but those tests all fail. People then learn to edit the tests whenever they edit the code, and the tests stop protecting anything.

## Spies

A mock is a complete fake. A **spy** is a real object with some of its methods overridden. Calls go to the real code unless we've stubbed them:

```java
ShippingCalculator calculator = spy(new ShippingCalculator());
doReturn(true).when(calculator).isHoliday();
```
*A real calculator, except that it always reports a holiday.*

We write `doReturn` first because `when(calculator.isHoliday())` would call the real method while setting up the stub.

A mock makes sense for nearly every dependency. A spy is for the rarer case where we want the real behavior except for one part, often in older code that's hard to take apart. If we need a spy on the class we're testing, it's usually a sign that the class does two jobs and should be split.
