# JUnit Fundamentals

## Setup

| Software | Required Version |
|---|---|
| Java (JDK) | 21 or later |
| Maven | 3.9.0 or later |
| JUnit | 5.14.5 (downloaded by Maven) |

The project is a small shopping cart. The classes we test live in `src/main/java/com/example/shop`, and our tests go in `src/test/java/com/example/shop`:

```
src/main/java/com/example/shop/
    Cart.java            provided, not edited
    Receipt.java         provided, not edited
    Discount.java        provided, not edited
src/test/java/com/example/shop/
    CartTest.java        empty; we write its tests
    DiscountTest.java    four provided tests; we replace them in exercise 5
```

We build the project and run its tests from the project folder:

```
mvn test
```

The first run downloads JUnit and the Maven plugins, so it takes a little longer. The output should end with:

```
[INFO] Tests run: 4, Failures: 0, Errors: 0, Skipped: 0
[INFO] BUILD SUCCESS
```

Those are the four provided tests in `DiscountTest`. If we see that, the setup works and we're ready for exercise 1.

## Primer

A **unit test** checks one behavior of a small piece of code, usually by calling a single method. **JUnit** is the standard framework for writing unit tests in Java. In this lab we'll practice:

- writing test methods in **arrange, act, assert** form and running them through **test discovery**, with no `main` method
- checking results with **assertions**
- moving repeated arrangement into **setup** that runs before each test
- **exception testing**: checking that code refuses bad input in the right way
- **grouped assertions**, which report every failed check at once
- **parameterized tests**, which run one test method over a table of inputs

Here's what the provided classes do:

- `Cart` holds items. `add(price, quantity)` adds an item, and refuses a quantity below 1 with an `IllegalArgumentException` and the message "Quantity must be at least 1". `itemCount()` and `subtotal()` report the totals, and `checkout()` returns a `Receipt`.
- `Receipt` holds the item count, subtotal, discount and total of a checkout.
- `Discount.percentFor(subtotal)` gives the discount: 0% under $50, 10% from $50 up to $99, and 20% from $100 up.

## Exercise 1 - Writing and Running Tests

JUnit doesn't need a `main` method. Maven's test runner looks through `src/test/java` for test classes, and JUnit runs every method marked with `@Test` in them. This is called **test discovery**. Each test method checks one behavior, using **assertions**: method calls such as `assertEquals(expected, actual)`, which fail the test if the two values differ.

A test reads most clearly in three parts. **Arrange** sets up what the test needs, **act** performs the one action being tested, and **assert** checks the result. Keeping the parts separate makes it obvious what's being tested and what's just preparation.

1. Let's open `CartTest.java`. It's an empty class. We'll start with the imports, below the `package` line:

   ```java
   import static org.junit.jupiter.api.Assertions.assertEquals;

   import org.junit.jupiter.api.Test;
   ```
   *The `@Test` annotation and the `assertEquals` assertion.*

2. Now we'll add our first test inside the class. It starts with a backpack in the cart, adds three notebooks, and checks the item count:

   ```java
   @Test
   void addingItemsIncreasesTheCount() {
       // Arrange
       Cart cart = new Cart();
       cart.add(45, 1);  // one backpack at $45

       // Act
       cart.add(5, 3);   // three notebooks at $5

       // Assert
       assertEquals(4, cart.itemCount());
   }
   ```
   *A test in arrange, act, assert form. The expected value goes first in `assertEquals`.*

3. Let's add a second test below it, which performs the same action and checks the subtotal instead:

   ```java
   @Test
   void subtotalIncludesEveryItem() {
       // Arrange
       Cart cart = new Cart();
       cart.add(45, 1);

       // Act
       cart.add(5, 3);

       // Assert
       assertEquals(60, cart.subtotal());
   }
   ```
   *A second behavior gets its own test.*

4. We can run a single test class by naming it:

   ```
   mvn test -Dtest=CartTest
   ```

**Check:** the output ends with:

```
[INFO] Tests run: 2, Failures: 0, Errors: 0, Skipped: 0
[INFO] BUILD SUCCESS
```

We've written two tests, and JUnit found and ran them without being told where they were.

## Exercise 2 - Setup Before Each Test

Both tests start the same way, with a new cart holding a backpack. As a class gains tests, that repeated arrangement adds up. A method marked `@BeforeEach` runs before every test, so shared arrangement can live there once. JUnit also creates a new instance of the test class for every test, so each test gets its own fresh cart. Setup that's expensive and safe to share can run once for the whole class instead, with `@BeforeAll`, at the risk of one test's changes leaking into the next.

1. We'll add the `BeforeEach` import next to the `Test` import:

   ```java
   import org.junit.jupiter.api.BeforeEach;
   ```
   *The annotation for setup that runs before each test.*

2. Inside the class, above the first test, we'll add a field for the cart and a setup method that fills it:

   ```java
   private Cart cart;

   @BeforeEach
   void setUp() {
       cart = new Cart();
       cart.add(45, 1);  // one backpack at $45
   }
   ```
   *The shared arrangement, run before every test.*

3. Now we'll delete the arrange part from both tests. Each one keeps only its act and assert parts, and uses the `cart` field:

   ```java
   @Test
   void addingItemsIncreasesTheCount() {
       // Act
       cart.add(5, 3);   // three notebooks at $5

       // Assert
       assertEquals(4, cart.itemCount());
   }
   ```
   *The first test after moving its arrangement into `setUp`. The second test changes the same way.*

4. Let's run the tests:

   ```
   mvn test -Dtest=CartTest
   ```

**Check:** the output ends with:

```
[INFO] Tests run: 2, Failures: 0, Errors: 0, Skipped: 0
[INFO] BUILD SUCCESS
```

Both tests add three notebooks, and the second still expects a subtotal of $60, not $75. That only works because each test gets a fresh cart from `setUp`, unaffected by the other test.

## Exercise 3 - Testing for an Exception

Refusing bad input is part of a class's behavior, so it needs tests too. `assertThrows` runs a piece of code and passes only if it throws the expected type of exception. It also returns the exception, so we can check its message. If the code throws nothing, `assertThrows` fails, and that matters: a test for an error that passes when no error happens checks nothing.

1. We'll add the `assertThrows` import below the `assertEquals` import:

   ```java
   import static org.junit.jupiter.api.Assertions.assertThrows;
   ```
   *The assertion for expected exceptions.*

2. Then we'll add a test at the end of the class:

   ```java
   @Test
   void zeroQuantityIsRejected() {
       IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class,
               () -> cart.add(5, 0));

       assertEquals("Quantity must be at least 1", thrown.getMessage());
   }
   ```
   *The code under test goes in a lambda, so `assertThrows` can run it and catch what it throws.*

3. Let's run the tests:

   ```
   mvn test -Dtest=CartTest
   ```

   All three pass. To see the test catch a missing exception, we'll change the quantity in the lambda from `0` to `1` for a moment and run the tests again. The run ends with:

   ```
   [ERROR] Failures:
   [ERROR]   CartTest.zeroQuantityIsRejected:39 Expected java.lang.IllegalArgumentException to be thrown, but nothing was thrown.
   [ERROR] Tests run: 3, Failures: 1, Errors: 0, Skipped: 0
   [INFO] BUILD FAILURE
   ```

4. We'll change the quantity back to `0` and run the tests once more.

**Check:** the output ends with:

```
[INFO] Tests run: 3, Failures: 0, Errors: 0, Skipped: 0
[INFO] BUILD SUCCESS
```

We've tested the cart's error path, and seen that the test fails when the exception doesn't happen.

## Exercise 4 - Grouped Assertions

A receipt has four values worth checking. With four separate `assertEquals` calls, the test stops at the first one that fails, and we don't learn about the others until we fix it and run again. `assertAll` runs every check it's given and reports all the failures together.

1. We'll add the `assertAll` import above the `assertEquals` import:

   ```java
   import static org.junit.jupiter.api.Assertions.assertAll;
   ```
   *The assertion that groups other assertions.*

2. Then we'll add a test at the end of the class. Checkout is the action here, so adding the notebooks is part of the arrangement:

   ```java
   @Test
   void checkoutProducesAReceipt() {
       // Arrange
       cart.add(5, 3);

       // Act
       Receipt receipt = cart.checkout();

       // Assert
       assertAll(
               () -> assertEquals(4, receipt.itemCount()),
               () -> assertEquals(60, receipt.subtotal()),
               () -> assertEquals(6, receipt.discount()),
               () -> assertEquals(54, receipt.total()));
   }
   ```
   *Four checks on one receipt. A $60 subtotal earns 10%, so the discount is $6 and the total is $54.*

3. Let's run the tests:

   ```
   mvn test -Dtest=CartTest
   ```

   All four pass. To see what grouping gives us, we'll break two of the expected values for a moment: the discount to `7` and the total to `53`. Running again ends with:

   ```
   [ERROR] Failures:
   [ERROR]   CartTest.checkoutProducesAReceipt:55 Multiple Failures (2 failures)
   	org.opentest4j.AssertionFailedError: expected: <7> but was: <6>
   	org.opentest4j.AssertionFailedError: expected: <53> but was: <54>
   [ERROR] Tests run: 4, Failures: 1, Errors: 0, Skipped: 0
   [INFO] BUILD FAILURE
   ```

   Both wrong values are reported in a single run.

4. We'll put the discount back to `6` and the total back to `54`, and run the tests again.

**Check:** the output ends with:

```
[INFO] Tests run: 4, Failures: 0, Errors: 0, Skipped: 0
[INFO] BUILD SUCCESS
```

The four checks still describe one behavior, the receipt from a checkout, and a failure now shows everything that's wrong with it at once.

## Exercise 5 - Parameterized Tests

Let's open `DiscountTest.java`. Its four tests are identical except for the subtotal and the expected percentage. Those values are the boundary values of the discount tiers: each side of $50 and each side of $100. A **parameterized test** replaces near-identical tests like these with one test method and a table of values. JUnit runs the method once per row and reports each row as its own test, so one failing row doesn't hide the others.

1. We'll replace the whole contents of `DiscountTest.java` with a parameterized version:

   ```java
   package com.example.shop;

   import static org.junit.jupiter.api.Assertions.assertEquals;

   import org.junit.jupiter.params.ParameterizedTest;
   import org.junit.jupiter.params.provider.CsvSource;

   class DiscountTest {

       @ParameterizedTest
       @CsvSource({
               "49, 0",
               "50, 10",
               "99, 10",
               "100, 20"
       })
       void discountDependsOnTheSubtotal(int subtotal, int expectedPercent) {
           assertEquals(expectedPercent, Discount.percentFor(subtotal));
       }
   }
   ```
   *One test method and four rows. Each row's values are passed to the method's parameters in order.*

2. Let's run the tests:

   ```
   mvn test -Dtest=DiscountTest
   ```

   The output ends with `Tests run: 4`, the same four checks as before, now from one method.

3. Adding a case is now one line. We'll add two more rows, one from the middle of the lowest tier and one well into the highest, after the `"100, 20"` row:

   ```java
           "100, 20",
           "0, 0",
           "500, 20"
   ```
   *A comma goes after `"100, 20"`, now that it isn't the last row.*

4. Let's run the tests again:

   ```
   mvn test -Dtest=DiscountTest
   ```

**Check:** the output ends with:

```
[INFO] Tests run: 6, Failures: 0, Errors: 0, Skipped: 0
[INFO] BUILD SUCCESS
```

Each row counts as its own test. If one row fails, the output names it by its position in the list, and the other rows still run.

## Summary

Running every test now gives:

```
mvn test
```

```
[INFO] Tests run: 10, Failures: 0, Errors: 0, Skipped: 0
[INFO] BUILD SUCCESS
```

We wrote tests in arrange, act, assert form and ran them through test discovery. We moved shared arrangement into setup that runs before each test, tested an expected exception and its message, grouped related assertions so every failure is reported, and turned four near-identical tests into one parameterized test that's easy to extend.
