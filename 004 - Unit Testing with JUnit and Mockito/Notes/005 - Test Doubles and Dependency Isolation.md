# Test Doubles and Dependency Isolation

## Why We Replace Dependencies

Most classes depend on others. This one needs to know how many items are in stock, and it sends an email when an order is placed:

```java
class OrderService {

    private final StockRepository stock;
    private final EmailSender email;

    OrderService(StockRepository stock, EmailSender email) {
        this.stock = stock;
        this.email = email;
    }

    boolean placeOrder(String product, int quantity, String customerEmail) {
        if (stock.countAvailable(product) < quantity) {
            return false;
        }
        email.send(customerEmail, "Order confirmed");
        return true;
    }
}
```
*The class we'll test in these notes. It has one rule of its own and two dependencies.*

The logic that belongs to `OrderService` is small: refuse the order if there isn't enough stock, otherwise send a confirmation and accept it. With the real dependencies, testing that logic would need a database with the right stock levels and an email server.

In a unit test, we replace them, for four reasons:

- **Diagnosis:** If the test fails, the cause is in `OrderService`. With a real database involved, it could be anywhere.
- **Speed:** Nothing has to connect to a database or a network, so the test takes milliseconds.
- **Control:** We can create any situation, such as no stock or a database that's unavailable, without having to make it happen for real.
- **No side effects:** Nobody receives an email because we ran a test.

## Stubs and Mocks

A **test double** is any object that stands in for a real dependency in a test, the way a stunt double stands in for an actor. Two kinds matter most here.

A **stub** supplies answers. The code being tested asks it for something, and it returns whatever we prepared:

```java
class FixedStock implements StockRepository {
    public int countAvailable(String product) {
        return 5;
    }
}
```
*A handwritten stub. It always reports that 5 are available.*

With this in place, we can test that an order for 2 is accepted and an order for 6 isn't. The stub isn't what we're checking. It sets up the situation, and we check the result that comes back from `OrderService`.

A **mock** records how it was used. Sending an email doesn't return anything, so there's no result to check. Instead, we give `OrderService` a mock `EmailSender` and afterward ask it whether `send` was called with the right address.

| | Stub | Mock |
| :--- | :--- | :--- |
| **Purpose** | Provide input the code needs | Show what the code did to its dependency |
| **What the test checks** | The result or state afterward | The calls that were made |
| **In our example** | `StockRepository` | `EmailSender` |

The difference is in how we use the double, not in how it's built. Mockito, which we'll use in the next notes, creates objects it calls mocks, and they can do either job.

## Passing Dependencies In

We can only replace a dependency if the class lets us. This version doesn't:

```java
class OrderService {

    private final StockRepository stock = new SqlStockRepository();
    private final EmailSender email = new SmtpEmailSender();

    // ...
}
```
*A class that creates its own dependencies. A test has no simple way to replace them.*

Every test of this class would connect to the database and the email server. In the first version, the dependencies are passed in through the constructor. This is **constructor injection**, the same approach that Spring uses to supply beans. The application passes in the real objects, and a test passes in doubles:

```java
OrderService service = new OrderService(new FixedStock(), email);
```
*A test choosing which objects the service will use.*

It also makes the dependencies visible. Anyone reading the constructor can see what the class needs, and it can't be created without them. If the list grows long, that's a sign that the class is doing too much.

It helps that `StockRepository` is an interface, because a handwritten double can simply implement it. Mockito can create doubles for ordinary classes as well.

## Isolating Each Layer

In an application with controllers, services and repositories, each layer is unit tested by replacing the one directly below it:

| Layer being tested | What gets replaced | What the test checks |
| :--- | :--- | :--- |
| **Controller** | The service | Each outcome from the service leads to the right response |
| **Service** | The repositories, and other outside systems such as email | The business rules |
| **Repository** | Usually nothing | Its queries, using a real database |

The repository is the exception. Its job is to send the right SQL to a database. If we replace the database, there's very little left to test, so repositories are tested with integration tests.

We only replace the layer directly below. When testing the controller, we don't need to think about the repository at all, because the service that would have used it isn't there.

## When to Use the Real Object

Not every dependency needs a double. A real object is the better choice when it's fast, gives the same answer every time, has no outside effects and is easy to create. A `List`, an `Order` that only holds data, or a `ShippingCalculator` that does simple arithmetic all qualify.

Replacing those makes tests worse. There's more setup to read, and the test now depends on our description of how the object behaves instead of how it actually does. If the shipping rules change, a test that uses the real calculator notices, and one that uses a double carries on with the old answer.

A useful question is what the double would save us from. If the answer is a database, a network, the clock, or an action we don't want to happen, we replace it. If the answer is "nothing much," we use the real one.

## What Isolation Hides

A double does what we told it to do. If we're wrong about the real thing, the test is wrong in the same way, and it still passes. Defects that can go unnoticed include:

- **Wrong assumptions about a dependency.** Our stub returns 0 for a product that doesn't exist, but the real repository throws an exception.
- **Mistakes in the dependency itself**, such as a query with the wrong column name.
- **Mismatched formats**, such as one side sending a date with the month first and the other reading the day first.
- **Problems in how the pieces are connected**, such as a missing setting or the wrong object being supplied.

**Integration tests** catch these, because they use the real pieces together. Some only appear once the whole application is deployed, which is where system tests come in. That's why a suite made only of unit tests can pass completely while the application doesn't work.
