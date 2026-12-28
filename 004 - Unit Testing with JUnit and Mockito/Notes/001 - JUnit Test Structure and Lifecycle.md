# JUnit Test Structure and Lifecycle

## How JUnit Finds Tests

**JUnit** is a Java library for writing and running automated tests. A test is a method marked with the `@Test` annotation:

```java
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;

class ShippingCalculatorTest {

    @Test
    void memberShipsFree() {
        ShippingCalculator calculator = new ShippingCalculator();

        double cost = calculator.shippingCost(20.00, true);

        assertEquals(0.00, cost);
    }
}
```
*A complete JUnit test class with one test.*

There's no `main` method because we don't start the program ourselves. An IDE or a build tool such as Maven starts JUnit, and JUnit examines the compiled test classes, looks for methods marked `@Test`, and calls each one. This is called **test discovery**. We only have to mark the methods, and a new test is picked up without being added to a list.

A test passes if its method finishes without throwing an exception. An assertion such as `assertEquals` throws one when its check fails, which is how a wrong result fails the test. It also means that a test with no assertions passes as long as nothing goes wrong, even if the result is incorrect.

Two conventions affect whether a test is found:

- Test classes go in `src/test/java`, and their names should end in `Test`. Maven looks for classes by name, so a test in a class called `ShippingChecks` would be skipped without any warning.
- Test classes and methods can't be `private`. They don't need to be `public` either.

## Arrange, Act, Assert

The test above has three parts, separated by blank lines:

1. **Arrange:** Prepare the objects and data.
2. **Act:** Call the method being tested.
3. **Assert:** Check the result.

A reader can see at a glance what the situation is, what was done, and what should have happened. When the test fails, they know where to look for each of those.

The structure also exposes problems in the test itself. If the arrange part is very long, the class may depend on too many things. If there are several act parts, the test is probably checking more than one behavior.

## A New Instance for Each Test

JUnit creates a new instance of the test class before each test method. In this class, each test gets its own `Cart`:

```java
class CartTest {

    private final Cart cart = new Cart();

    @Test
    void newCartIsEmpty() {
        assertEquals(0, cart.getItemCount());
    }

    @Test
    void addingAnItemIncreasesTheCount() {
        cart.add("notebook", 1);

        assertEquals(1, cart.getItemCount());
    }
}
```
*Two tests that use the same field without affecting each other.*

If both tests shared one instance, `newCartIsEmpty` would fail whenever it was run second. JUnit uses the same order on every run, but the order isn't the one the methods are written in, so we shouldn't rely on it. A new instance keeps the tests independent by default.

It only protects instance fields. Static fields, files and databases are outside the instance, so changes to them carry over from one test to the next.

## Setup

When several tests need the same preparation, we can move it into a method that JUnit calls for us.

| Annotation | When it's called | Good for | Risk |
| :--- | :--- | :--- | :--- |
| `@BeforeEach` | Before every test | Objects and data that tests change | Slow if the work is expensive, because it's repeated for each test |
| `@BeforeAll` | Once, before the first test in the class | Expensive things that tests only read, such as starting a server | Tests share the result, so a change made by one can affect another |

`@BeforeEach` is the better default, because every test starts from the same place. `@BeforeAll` trades some of that safety for speed. Its method is normally `static`, because it's called before any instance of the test class exists.

Both can make a test harder to read if they hide something important. If a test is about an order of exactly $50, that value belongs in the test and not in a setup method further up the file.

## Teardown

`@AfterEach` is called after every test, and `@AfterAll` is called once at the end. They release what the tests were using:

- closing database connections, files and browsers
- deleting temporary files
- stopping a server that was started for the tests
- undoing changes to anything shared, such as a system setting

```java
class ReceiptWriterTest {

    private Path file;

    @BeforeEach
    void createFile() throws IOException {
        file = Files.createTempFile("receipt", ".txt");
    }

    @Test
    void writesTheOrderTotal() throws IOException {
        ReceiptWriter writer = new ReceiptWriter(file);

        writer.write("Total: $36.00");

        assertEquals("Total: $36.00", Files.readString(file));
    }

    @AfterEach
    void deleteFile() throws IOException {
        Files.deleteIfExists(file);
    }
}
```
*A temporary file is created before each test and deleted after it.*

JUnit calls the `@AfterEach` method even when the test fails. That matters because a failed assertion throws an exception, so any line after it in the test method isn't executed. If the file were deleted on the last line of the test, every failure would leave a file behind. With connections or browsers, a few failures could use up what's available and cause later tests to fail for an unrelated reason.

Ordinary Java objects don't need teardown. Once the test is over, they're simply no longer used.

Putting it all together, the order for a class with two tests is: `@BeforeAll`, then `@BeforeEach`, first test, `@AfterEach`, then `@BeforeEach`, second test, `@AfterEach`, and finally `@AfterAll`.

## JUnit 4 in Existing Projects

Many existing projects still contain JUnit 4 tests. The ideas are the same, but the names are different:

| JUnit 4 | JUnit 5 |
| :--- | :--- |
| `import org.junit.Test` | `import org.junit.jupiter.api.Test` |
| `@Before`, `@After` | `@BeforeEach`, `@AfterEach` |
| `@BeforeClass`, `@AfterClass` | `@BeforeAll`, `@AfterAll` |
| `@Ignore` | `@Disabled` |
| `@RunWith` | `@ExtendWith` |
| `@Test(expected = ...)` | `assertThrows(...)` |
| `Assert.assertEquals(message, expected, actual)` | `Assertions.assertEquals(expected, actual, message)` |
| Test classes and methods must be `public` | `public` isn't needed |

The import is the quickest way to tell them apart, and it's also where mistakes happen. If a JUnit 5 test class imports the JUnit 4 `@Before` by accident, the code compiles, but JUnit 5 doesn't recognize the annotation and never calls the method. The usual symptom is a `NullPointerException` in every test.

A project can contain both kinds, because JUnit 5 has an optional component, the **Vintage engine**, that runs JUnit 4 tests. That lets a team convert old tests gradually.
