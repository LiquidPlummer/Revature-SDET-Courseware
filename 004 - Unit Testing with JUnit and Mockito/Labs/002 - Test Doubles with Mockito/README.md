# Test Doubles with Mockito

## Setup

| Software | Required Version |
|---|---|
| Java (JDK) | 21 or later |
| Maven | 3.9.0 or later |
| JUnit | 5.14.5 (downloaded by Maven) |
| Mockito | 5.25.0 (downloaded by Maven) |

The project is a small part of an online store's order handling. The classes live in `src/main/java/com/example/orders`, and our tests go in `src/test/java/com/example/orders`:

```
src/main/java/com/example/orders/
    OrderService.java               the class we test; we change it in exercise 6
    StockRepository.java            provided, not edited
    Notifier.java                   provided, not edited
    StockUnavailableException.java  provided, not edited
    DatabaseStockRepository.java    provided, not edited
    EmailNotifier.java              provided, not edited
src/test/java/com/example/orders/
    OrderServiceTest.java           empty; we write its tests
```

We build the project and run its tests from the project folder:

```
mvn test
```

The first run downloads JUnit, Mockito and the Maven plugins, so it takes a little longer. The output should end with:

```
[INFO] Tests run: 0, Failures: 0, Errors: 0, Skipped: 0
[INFO] BUILD SUCCESS
```

There are no tests yet. If we see that, the setup works and we're ready for exercise 6.

The `pom.xml` loads Mockito as a Java agent when the tests run, which current JDKs require. We don't need to change that part.

## Primer

A unit test checks one behavior of a small piece of code, usually by calling a single method, without slow or outside dependencies. Most classes depend on others, though, and some of those dependencies can't run in a test: a database that isn't there, or an email service that would send real emails. A **test double** stands in for a real dependency during a test. In this lab we'll practice:

- **constructor injection**: passing a class its dependencies, so a test can pass doubles instead
- writing a **stub** by hand: a double that returns fixed answers
- **creating mocks** with Mockito and **stubbing** their methods, and seeing what an **unstubbed call** returns
- **stubbing exceptions**, to test how a class handles a failing dependency
- using **mocks** to **verify calls**, when a method's only effect is a call to another object
- Mockito's **annotations**, which shorten the setup

Here's what the classes do:

- `OrderService` is the class we test. `canFulfil(productId, quantity)` says whether there's enough stock for an order. If the stock can't be checked, it returns `false`. `checkStockLevel(productId)` sends a low-stock alert when fewer than 5 units are left.
- `StockRepository` is an interface for looking up stock. Its real implementation, `DatabaseStockRepository`, needs a database that this project doesn't have, so it throws an exception. When a real database is down, a repository throws `StockUnavailableException`.
- `Notifier` is an interface for sending alerts. Its real implementation, `EmailNotifier`, stands in for sending an email.

## Exercise 6 - Constructor Injection and a Hand-Written Stub

Let's open `OrderService.java`. It creates its own dependencies:

```java
private final StockRepository stock = new DatabaseStockRepository();
private final Notifier notifier = new EmailNotifier();
```
*The service builds its real dependencies itself.*

1. Let's see what that means for a test. In `OrderServiceTest.java`, we'll add the imports below the `package` line:

   ```java
   import static org.junit.jupiter.api.Assertions.assertTrue;

   import org.junit.jupiter.api.Test;
   ```
   *The `@Test` annotation and the `assertTrue` assertion.*

2. Then we'll add a test inside the class:

   ```java
   @Test
   void canFulfilWhenEnoughStock() {
       // Arrange
       OrderService service = new OrderService();

       // Act
       boolean result = service.canFulfil("lamp", 3);

       // Assert
       assertTrue(result);
   }
   ```
   *A test of the service as it stands.*

3. Let's run it:

   ```
   mvn test
   ```

   The run ends with:

   ```
   [ERROR] Errors:
   [ERROR]   OrderServiceTest.canFulfilWhenEnoughStock:15 » IllegalState No stock database is available here
   [ERROR] Tests run: 1, Failures: 0, Errors: 1, Skipped: 0
   [INFO] BUILD FAILURE
   ```

   The service called the real repository, which has no database to reach. The test has no way to give the service anything else, so it can't test `canFulfil` at all.

4. **Constructor injection** fixes this: the service receives its dependencies instead of creating them. In `OrderService.java`, we'll replace the two field lines with fields that have no value, and a constructor that sets them:

   ```java
   private final StockRepository stock;
   private final Notifier notifier;

   public OrderService(StockRepository stock, Notifier notifier) {
       this.stock = stock;
       this.notifier = notifier;
   }
   ```
   *The service now uses whatever dependencies it's given.*

   In the application, the code that creates the service passes in the real repository and notifier. In a test, we can pass anything that implements the interfaces.

5. A **stub** is a test double that returns a fixed answer. Both interfaces have a single method, so a lambda can implement each one. Back in the test, we'll replace the arrange part:

   ```java
   // Arrange
   StockRepository stock = productId -> 10;  // a stub: always reports 10 in stock
   Notifier notifier = productId -> { };     // a stub that does nothing
   OrderService service = new OrderService(stock, notifier);
   ```
   *Two hand-written stubs, passed in through the constructor.*

6. Let's run the test again:

   ```
   mvn test
   ```

**Check:** the output ends with:

```
[INFO] Tests run: 1, Failures: 0, Errors: 0, Skipped: 0
[INFO] BUILD SUCCESS
```

The test controls exactly what the service sees: 10 units in stock. A test double isn't anything special. It's just another implementation of the interface, and constructor injection is what lets us pass it in.

## Exercise 7 - Mocks and Stubbing with Mockito

Writing stubs by hand gets tedious as interfaces grow and tests need different answers. **Mockito** creates doubles for us. `mock(StockRepository.class)` returns a **mock**, an object that implements the interface, and we tell it how to answer.

1. We'll add two imports: Mockito's `mock` method below the `assertTrue` import, and `BeforeEach` above the `Test` import:

   ```java
   import static org.mockito.Mockito.mock;
   ```
   ```java
   import org.junit.jupiter.api.BeforeEach;
   ```
   *Mockito's method for creating a mock, and the annotation for setup that runs before each test.*

2. Each test in this class will need the same doubles and service, so we'll create them in a method marked `@BeforeEach`, which runs before every test. We'll add fields and the setup method at the top of the class:

   ```java
   private StockRepository stock;
   private Notifier notifier;
   private OrderService service;

   @BeforeEach
   void setUp() {
       stock = mock(StockRepository.class);
       notifier = mock(Notifier.class);
       service = new OrderService(stock, notifier);
   }
   ```
   *Fresh mocks and a fresh service for every test.*

3. Now we'll delete the arrange part of `canFulfilWhenEnoughStock`, leaving the act and assert parts, and run the test:

   ```
   mvn test
   ```

   The run ends with:

   ```
   [ERROR] Failures:
   [ERROR]   OrderServiceTest.canFulfilWhenEnoughStock:28 expected: <true> but was: <false>
   [ERROR] Tests run: 1, Failures: 1, Errors: 0, Skipped: 0
   [INFO] BUILD FAILURE
   ```

   We haven't told the mock how to answer yet. An **unstubbed call** doesn't fail. It quietly returns a default: 0 for numbers, `false` for booleans, `null` for objects, and an empty collection for collections. The repository reported 0 units, so the service said no. Here the default made a test fail, which is easy to spot. A test that expects "not enough stock" would have passed for the wrong reason.

4. **Stubbing** a method tells the mock what to return. We'll add the `when` import below the `mock` import:

   ```java
   import static org.mockito.Mockito.when;
   ```
   *Mockito's method for stubbing.*

5. Then we'll give the test an arrange part again, this time stubbing the mock:

   ```java
   // Arrange
   when(stock.unitsInStock("lamp")).thenReturn(10);
   ```
   *When the service asks for the lamp's stock, the mock answers 10.*

6. Let's run the test again:

   ```
   mvn test
   ```

**Check:** the output ends with:

```
[INFO] Tests run: 1, Failures: 0, Errors: 0, Skipped: 0
[INFO] BUILD SUCCESS
```

Mockito replaced our hand-written stub. Each test now states its stubbing in its arrange part, and we've seen why every answer a test relies on needs to be stubbed.

## Exercise 8 - Stubbing an Exception

`canFulfil` has a second path: if the stock can't be checked, it returns `false`. With a real database, we'd have to take the database down to test that. With a mock, we stub the method to throw.

1. We'll add the `assertFalse` import above the `assertTrue` import:

   ```java
   import static org.junit.jupiter.api.Assertions.assertFalse;
   ```
   *The assertion for an expected `false`.*

2. Then we'll add a test at the end of the class:

   ```java
   @Test
   void cannotFulfilWhenStockIsUnavailable() {
       // Arrange
       when(stock.unitsInStock("lamp")).thenThrow(new StockUnavailableException("Stock database is down"));

       // Act
       boolean result = service.canFulfil("lamp", 3);

       // Assert
       assertFalse(result);
   }
   ```
   *The mock throws when asked for stock, as a repository does when its database is down.*

3. Let's run the tests:

   ```
   mvn test
   ```

**Check:** the output ends with:

```
[INFO] Tests run: 2, Failures: 0, Errors: 0, Skipped: 0
[INFO] BUILD SUCCESS
```

We've tested the service's error handling without breaking anything real. The stubbing matters here too: without it, the mock would return 0, and this test would pass without the exception path ever running.

## Exercise 9 - Verifying Calls

`checkStockLevel` returns nothing. Its only effect is a call to the notifier, so there's no result to assert on. A mock records every call made to it, and `verify` checks that a particular call happened. `verify(notifier, never())` checks that it didn't.

1. We'll add three imports with the other Mockito imports: `anyString` above `mock`, and `never` and `verify` below it:

   ```java
   import static org.mockito.ArgumentMatchers.anyString;
   ```
   ```java
   import static org.mockito.Mockito.never;
   import static org.mockito.Mockito.verify;
   ```
   *`anyString` matches any argument, `never` means zero calls, and `verify` checks a call.*

2. Then we'll add two tests at the end of the class, one for low stock and one for healthy stock:

   ```java
   @Test
   void lowStockSendsAnAlert() {
       // Arrange
       when(stock.unitsInStock("lamp")).thenReturn(2);

       // Act
       service.checkStockLevel("lamp");

       // Assert
       verify(notifier).sendLowStockAlert("lamp");
   }

   @Test
   void healthyStockSendsNoAlert() {
       // Arrange
       when(stock.unitsInStock("lamp")).thenReturn(20);

       // Act
       service.checkStockLevel("lamp");

       // Assert
       verify(notifier, never()).sendLowStockAlert(anyString());
   }
   ```
   *The first checks that the alert was sent for the lamp; the second checks that no alert was sent at all.*

3. Let's run the tests:

   ```
   mvn test
   ```

   All four pass. To see `verify` catch a missing call, we'll change the stubbed stock in `lowStockSendsAnAlert` from `2` to `8` for a moment and run the tests again. The run ends with:

   ```
   [ERROR] Failures:
   [ERROR]   OrderServiceTest.lowStockSendsAnAlert:60
   Wanted but not invoked:
   notifier.sendLowStockAlert("lamp");
   -> at com.example.orders.OrderServiceTest.lowStockSendsAnAlert(OrderServiceTest.java:60)
   Actually, there were zero interactions with this mock.

   [ERROR] Tests run: 4, Failures: 1, Errors: 0, Skipped: 0
   [INFO] BUILD FAILURE
   ```

4. We'll change the stock back to `2` and run the tests once more.

**Check:** the output ends with:

```
[INFO] Tests run: 4, Failures: 0, Errors: 0, Skipped: 0
[INFO] BUILD SUCCESS
```

We've checked a behavior that has no return value by verifying the call it makes. We verify only the calls that are the point of the behavior. Verifying every call a method happens to make ties the test to how the code works, not to what it does.

## Exercise 10 - Mockito's Annotations

Our setup method creates two mocks and a service by hand. Mockito's annotations do the same thing with less code: `@Mock` marks a field to be filled with a mock, and `@InjectMocks` marks a field to be filled with a real object built from those mocks. `@ExtendWith(MockitoExtension.class)` tells JUnit to let Mockito process the annotations before each test.

1. We'll replace the `mock` and `BeforeEach` imports with the imports the annotations need:

   ```java
   import org.junit.jupiter.api.extension.ExtendWith;
   import org.mockito.InjectMocks;
   import org.mockito.Mock;
   import org.mockito.junit.jupiter.MockitoExtension;
   ```
   *The extension and the two annotations. These go with the other non-static imports, below `org.junit.jupiter.api.Test`.*

2. We'll add the extension annotation above the class declaration:

   ```java
   @ExtendWith(MockitoExtension.class)
   class OrderServiceTest {
   ```
   *Mockito now sets up the annotated fields before each test.*

3. Then we'll replace the three fields and the whole `setUp` method with annotated fields:

   ```java
   @Mock
   private StockRepository stock;

   @Mock
   private Notifier notifier;

   @InjectMocks
   private OrderService service;
   ```
   *Two mocks, and a service built with them.*

   `@InjectMocks` finds `OrderService`'s constructor and passes the mocks to it. That only works because the service takes its dependencies through its constructor, the change we made in exercise 6.

4. Let's run the tests:

   ```
   mvn test
   ```

**Check:** the output ends with:

```
[INFO] Tests run: 4, Failures: 0, Errors: 0, Skipped: 0
[INFO] BUILD SUCCESS
```

The setup is now three annotated fields, and every test still gets fresh mocks. The tests themselves didn't change at all.

## Summary

We made a class testable by passing in its dependencies through its constructor, then replaced those dependencies with test doubles: first a hand-written stub, then Mockito mocks. We saw that an unstubbed call returns a default that can mislead a test, stubbed a dependency to throw so we could test error handling, verified the calls a method with no return value makes, and shortened the setup with Mockito's annotations.
