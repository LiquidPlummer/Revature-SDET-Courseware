# Parameterized Tests and Test Organization

## Parameterized Tests

A **parameterized test** is one test method that JUnit runs several times with different data. It's how we do data-driven testing in JUnit.

```java
@ParameterizedTest
@CsvSource({
        "0, false",
        "1, true",
        "20, true",
        "21, false"
})
void quantityMustBeFrom1To20(int quantity, boolean expected) {
    assertEquals(expected, QuantityRule.isValid(quantity));
}
```
*One test method, run four times. Each row supplies the method's parameters in order.*

`@ParameterizedTest` replaces `@Test`, and a second annotation supplies the data:

| Source | Use it when |
| :--- | :--- |
| `@ValueSource(ints = {1, 7, 20})` | There's one parameter, and every value should give the same result |
| `@CsvSource` | Each case has several values, such as an input and an expected result |
| `@CsvFileSource(resources = "/quantities.csv", numLinesToSkip = 1)` | There are many rows, or people who don't work in the code maintain them. The setting skips the header row. |
| `@MethodSource("orders")` | The data is made of objects that can't be written as text. The named method returns them. |

### Compared with a Loop

We could get the same coverage with a loop inside an ordinary test, but a loop has drawbacks:

- **It stops at the first failure.** If the quantity of 0 fails, 1, 20 and 21 are never tried. In a parameterized test, every row is run.
- **It's reported as one test.** A failure says that the test failed, and we have to work out which value was responsible. In a parameterized test, each row is a separate result, labeled with its values.
- **Its passes share one setup.** With a parameterized test, `@BeforeEach` and `@AfterEach` are called for every row, so one row can't affect the next.

### Partitions and Boundaries

The four rows above are the two-value boundary analysis for a range of 1 to 20. Once we've chosen values with a design technique, each one becomes a row, and the table in our test design and the table in the code look almost the same. Adding a partition we missed means adding a line.

`@ValueSource` suits a group of values that should all be treated alike, such as several invalid quantities that must all be rejected.

The rows still need to be chosen. Twenty values from one partition make a longer report, not a better test.

## Running Part of a Suite

Running every test isn't always practical. We might want a quick check after a small change, and the slow tests only at night. JUnit has two ways to select tests.

A **tag** is a label on a test or a test class:

```java
@Test
@Tag("smoke")
void customerCanPlaceAnOrder() {
    // ...
}
```
*A test labeled as part of the smoke tests.*

We then choose by label when we start the run. With Maven, `mvn test -Dgroups=smoke` runs only the tests with that tag, and `-DexcludedGroups=slow` leaves out the ones tagged `slow`. A test can have several tags.

A **suite** is a class that names a fixed set of tests to run together:

```java
@Suite
@SelectClasses({
        CartTest.class,
        ShippingCalculatorTest.class
})
class CheckoutSuite {
}
```
*A suite that runs two test classes. The class itself has no code.*

Suites need an extra dependency, `junit-platform-suite`. They can also select whole packages, and combine that with tags.

The difference is where the choice is recorded. With tags, each test says what kind of test it is, and new tests join the group as soon as they're labeled. With a suite, the list is in one place, so it's easy to see exactly what's included, but someone has to keep it up to date.

One thing to watch for is that classes in a suite are still ordinary test classes. If a run includes both the suite and the classes it names, those tests are run twice.

## Disabling a Test

`@Disabled` tells JUnit to skip a test:

```java
@Disabled("Waiting for the fix to defect D-17")
@Test
void orderOfExactlyFiftyDollarsShipsFree() {
    // ...
}
```
*A disabled test with the reason it was disabled.*

Compared with deleting the test, or turning it into a comment, this keeps three things:

- **The knowledge in it.** The behavior still matters, and someone has already worked out how to check it.
- **A reminder.** Reports count it as skipped, so the gap is visible.
- **Code that still compiles.** If a method it uses is renamed, the test has to be updated too, so it's more likely to work when it's enabled again.

The risk is that "skipped for now" becomes permanent. The behavior is unprotected, yet the run still shows no failures, and people stop noticing the skipped count. Each disabled test should have a reason, ideally with a defect number, and the list should be reviewed regularly. If the behavior no longer exists, deleting the test is the right choice.
