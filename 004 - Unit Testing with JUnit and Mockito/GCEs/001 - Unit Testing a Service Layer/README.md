# Unit Testing a Service Layer

## Setup

| Software | Required Version |
|---|---|
| Java (JDK) | 21 or later |
| Maven | 3.9.0 or later |
| JUnit | 5.14.5 (downloaded by Maven) |
| Mockito | 5.25.0 (downloaded by Maven) |

We build the project and run its tests from the project folder:

```
mvn test
```

The first run downloads JUnit, Mockito and the Maven plugins, so it takes a little longer. The output should end with:

```
[INFO] Tests run: 23, Failures: 0, Errors: 0, Skipped: 1
[INFO] BUILD SUCCESS
```

The skipped test is there on purpose. We'll come to it in step 6.

## Introduction

This example tests the **service layer** of a library lending application. The service layer is the part that holds the business rules. It sits between the code that receives requests and the code that talks to the database. The rules here are small:

- A late book costs $1 for each day, up to $10. There are no late fees in December.
- A member can have up to 3 books at a time, and a book that's on loan can't be lent again.
- A loan is due after 14 days, and the member gets a confirmation.
- If the database can't be reached, the member is asked to try again.

A **unit test** checks one behavior of a small piece of code, usually by calling a single method. It runs without slow or outside dependencies, such as a database or a network. We'll do that in two parts:

- **Part 1** uses **JUnit**, the framework that finds and runs our tests, on `LateFeeService`. It has no dependencies, so we can concentrate on the tests.
- **Part 2** adds **Mockito**, a library that creates stand-ins for other objects. `LoanService` needs it, because it depends on a database and on something that sends messages.

We need to be comfortable reading Java, including records, interfaces and lambdas. No experience with JUnit or Mockito is needed.

```
src/main/java/com/example/library/
    LateFeeService.java                      tested in part 1
    LoanService.java                         tested in part 2
    Book, Loan, LateFee                      supporting code: records that hold data
    BookRepository, LoanRepository           supporting code: interfaces for the database
    Notifier                                 supporting code: interface for sending messages
    ...Exception                             supporting code: three exceptions
src/test/java/com/example/library/
    LateFeeServiceFirstTest.java             step 1
    LateFeeServiceTest.java                  steps 2 to 6
    LoanServiceHandwrittenStubTest.java      step 7
    LoanServiceMockTest.java                 steps 8 to 10
    LoanServiceAnnotationsTest.java          steps 11 and 12
    LoanServiceSpyTest.java                  step 13
```

The **supporting code** only gives the services something to work with, and isn't part of the walkthrough. The repositories and the notifier are interfaces with no real implementation, because the tests supply their own. That also means there's no application to start: we run this project through its tests.

`pom.xml` is the Maven build file. It lists JUnit and Mockito with the scope `test`, so they're available to the tests but aren't part of the application. It also loads Mockito as a Java agent when the tests are run, which current JDKs require.

## Walkthrough

### Part 1: JUnit

This is the method we'll test first, from `LateFeeService`:

```java
public LateFee feeFor(int daysLate) {
    if (daysLate < 0) {
        throw new IllegalArgumentException("Days late cannot be negative");
    }

    int amount = Math.min(daysLate * FEE_PER_DAY, MAXIMUM_FEE);
    return new LateFee(daysLate, amount, amount == MAXIMUM_FEE);
}
```

It returns a `LateFee` record, which holds the number of days, the amount in dollars, and whether the amount has reached the maximum.

#### Step 1: A First Test

```java
class LateFeeServiceFirstTest {

    @Test
    void threeDaysLateCostsThreeDollars() {
        LateFeeService service = new LateFeeService();

        LateFee fee = service.feeFor(3);

        assertEquals(3, fee.amount());
    }
}
```

`@Test` marks a method as a test. There's no `main` method. When we run `mvn test`, Maven looks for classes with names that follow a pattern, such as ending in `Test`, and JUnit runs every method in them that's marked as a test. This is called **test discovery**. If a class name doesn't fit the pattern, its tests aren't run and nothing warns us, so it's worth checking that the number of tests goes up when we add one.

The body has three parts, a layout known as **arrange, act, assert**:

1. **Arrange:** create what the test needs.
2. **Act:** call the method we're testing.
3. **Assert:** check the result.

An **assertion** compares what we expect with what we got. If they differ, the test fails. `assertEquals` takes the expected value first. If we swap the two, the test still works, but a failure message has the values the wrong way around.

The method name says what should happen, not `testFeeFor`. If it fails six months from now, the name alone tells us which rule is broken.

#### Step 2: Setup

Every test needs a `LateFeeService`, so in `LateFeeServiceTest` we create it in one place:

```java
private LateFeeService service;

@BeforeEach
void setUp() {
    service = new LateFeeService();
}

@Test
void threeDaysLateCostsThreeDollars() {
    LateFee fee = service.feeFor(3);

    assertEquals(3, fee.amount());
}
```

This is the test from step 1, with its first line moved into **setup**. JUnit runs a method marked `@BeforeEach` again before every test, not once for the whole class.

JUnit also creates a new object of the test class for each test. For every test method, it creates a `LateFeeServiceTest`, runs `setUp`, and then runs that one test. Nothing stored in a field carries over to the next test, so the tests can't affect each other and can be run in any order.

`LateFeeService` doesn't store anything, so here the gain is only less repetition. The fresh start matters more in part 2, because mocks remember what happens to them.

#### Step 3: Exception Testing

Refusing bad input is part of the behavior, so we test it too:

```java
@Test
void negativeDaysAreRefused() {
    IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
            () -> service.feeFor(-1));

    assertEquals("Days late cannot be negative", e.getMessage());
}
```

`assertThrows` takes the type of exception we expect, and a lambda that holds the call. The lambda is needed because `assertThrows` has to make the call itself in order to catch the exception.

The test passes only if the exception is thrown. If someone removes the check from `feeFor`, the test fails with "Expected java.lang.IllegalArgumentException to be thrown, but nothing was thrown."

`assertThrows` also returns the exception, so we can check its message. That matters because `IllegalArgumentException` is a common type. The message shows that it was thrown for the reason we expected.

#### Step 4: Grouped Assertions

The result for 12 days late has three values, and all of them belong to one behavior: the fee stops at the maximum.

```java
@Test
void feeStopsAtTheMaximum() {
    LateFee fee = service.feeFor(12);

    assertAll(
            () -> assertEquals(12, fee.daysLate()),
            () -> assertEquals(10, fee.amount()),
            () -> assertTrue(fee.maximumReached()));
}
```

With ordinary assertions, the test stops at the first one that fails, and we don't find out about the others until we've fixed it. `assertAll` runs all of them and then reports every failure together. If the first two were wrong, we'd see both:

```
LateFeeServiceTest.feeStopsAtTheMaximum:64 Multiple Failures (2 failures)
	org.opentest4j.AssertionFailedError: expected: <13> but was: <12>
	org.opentest4j.AssertionFailedError: expected: <12> but was: <10>
```

`assertAll` is for several properties of **one** result. It isn't a reason to put unrelated checks in the same test. Each test should still cover one behavior, so that its name can say what went wrong.

#### Step 5: Parameterized Tests

Defects are often found at the edges of a rule, so we want to check the days on each side of the two limits. Those five tests would be the same except for the numbers. A **parameterized test** is written once and run for each row of data:

```java
@ParameterizedTest
@CsvSource({
        "0, 0",
        "1, 1",
        "9, 9",
        "10, 10",
        "11, 10"
})
@Tag("boundary")
void feeAtEachBoundary(int daysLate, int expectedAmount) {
    assertEquals(expectedAmount, service.feeFor(daysLate).amount());
}
```

`@ParameterizedTest` replaces `@Test`. Each string in `@CsvSource` is one row, and its values are passed to the method's parameters in order. JUnit converts the text to the type of each parameter.

Each row counts as its own test, with its own setup and its own result. That's the advantage over a loop inside one test, which would stop at the first wrong value and leave the rest unchecked. If we changed the maximum to $11 by mistake, only the last row would fail.

#### Step 6: Tags and Disabled Tests

The `@Tag("boundary")` line in the last step puts that test in a group. We can run one group by itself:

```
mvn test -Dgroups=boundary
```

That runs only the five rows of `feeAtEachBoundary`. In a project this small, there's no need for it. **Tags** become useful when some tests are slow, and we want to run the quick ones often and the slow ones less often.

The last test in the class isn't run at all:

```java
@Test
@Disabled("Waiting for the library to decide whether the first day is free")
void firstDayIsFree() {
    assertEquals(0, service.feeFor(1).amount());
}
```

`@Disabled` tells JUnit to skip the test. It's the one counted under `Skipped` in the output. If we deleted the test or commented it out, nothing would remind us that it's missing. A **disabled test** stays visible in every run, still has to compile, and keeps its reason next to it.

The risk is that nobody comes back to it. A disabled test checks nothing, so we always give a reason, and we enable it or delete it once the question is settled.

### Part 2: Mockito

`LoanService` lends books. This is its main method:

```java
public Loan checkOut(int memberId, int bookId, LocalDate today) {
    try {
        if (loans.countByMember(memberId) >= MAXIMUM_LOANS) {
            throw new LoanRefusedException("Member already has 3 books");
        }

        if (loans.findByBook(bookId) != null) {
            throw new LoanRefusedException("Book is already on loan");
        }

        Book book = books.findById(bookId);
        Loan loan = new Loan(memberId, bookId, today.plusDays(LOAN_DAYS));
        loans.save(loan);

        notifier.send(memberId, "You've borrowed " + book.title()
                + ". It's due on " + loan.dueDate() + ".");
        return loan;
    } catch (RepositoryException e) {
        throw new LendingUnavailableException(
                "Lending is unavailable, please try again", e);
    }
}
```

The date is a parameter and isn't read from the clock, so a test can choose it and know the due date in advance.

The method uses `loans`, `books` and `notifier`. In the application, those reach a database and send messages. In a unit test, that would be slow, it would need the right data in place, and a failure could come from anywhere. So we replace them with **test doubles**, objects that stand in for the real ones during a test.

#### Step 7: Constructor Injection and a Handwritten Stub

We can only replace a dependency if the class lets us. `LoanService` does, because it receives its dependencies through its constructor:

```java
public LoanService(BookRepository books, LoanRepository loans,
                   Notifier notifier, LateFeeService lateFees) {
    this.books = books;
    this.loans = loans;
    this.notifier = notifier;
    this.lateFees = lateFees;
}
```

This is **constructor injection**, and it's how Spring supplies its services too. If `LoanService` created its own repository with `new`, every test would need the database.

Before using Mockito, let's look at a double written by hand, in `LoanServiceHandwrittenStubTest`:

```java
static class ThreeBooksOnLoan implements LoanRepository {

    @Override
    public int countByMember(int memberId) {
        return 3;
    }

    @Override
    public Loan findByBook(int bookId) {
        return null;
    }

    @Override
    public void save(Loan loan) {
    }
}
```

This is a **stub**, a double that gives prepared answers. It's an ordinary class that implements the same interface as the real repository, and it says that every member has 3 books. We pass it to the service:

```java
@Test
void fourthBookIsRefused() {
    BookRepository books = bookId -> new Book(bookId, "Dune");
    Notifier notifier = (memberId, message) -> { };
    LoanService service = new LoanService(
            books, new ThreeBooksOnLoan(), notifier, new LateFeeService());

    LoanRefusedException e = assertThrows(LoanRefusedException.class,
            () -> service.checkOut(7, 1, LocalDate.of(2027, 3, 1)));

    assertEquals("Member already has 3 books", e.getMessage());
}
```

`BookRepository` and `Notifier` have only one method each, so a lambda is enough for them. `LateFeeService` is the real one, because it's quick to create and does nothing outside the test.

This works, but it's a lot of code for one answer. Two of the stub's three methods are there only because the interface has them, and a test that needs a different count needs another class.

#### Step 8: Mocking

Mockito creates the doubles for us. This is the setup in `LoanServiceMockTest`:

```java
@BeforeEach
void setUp() {
    books = mock(BookRepository.class);
    loans = mock(LoanRepository.class);
    service = new LoanService(
            books, loans, mock(Notifier.class), new LateFeeService());
}
```

`mock` creates an object that has every method of the type we give it, with none of the real behavior. We call it a **mock**. The service itself is never mocked, because it's what we're testing.

So what does a mock do when it's called? By default, almost nothing:

```java
@Test
void unstubbedCallsReturnEmptyValues() {
    assertEquals(0, loans.countByMember(7));
    assertNull(books.findById(1));
}
```

A call that we haven't prepared returns an empty value: 0 for a number, `false` for a `boolean`, and `null` for most objects. There's no error.

This test is here only to show that. We wouldn't normally test a mock, since it tells us nothing about our own code. The behavior is worth knowing, though, because it can mislead us. A count of 0 looks like a real answer, and a `null` often causes a `NullPointerException` somewhere else, a few lines after the call that returned it.

#### Step 9: Stubbing

**Stubbing** a call means preparing its answer. The mock intercepts the call and returns what we chose, and the real method is never called:

```java
@Test
void loanIsDueInFourteenDays() {
    when(loans.countByMember(7)).thenReturn(2);
    when(books.findById(1)).thenReturn(new Book(1, "Dune"));

    Loan loan = service.checkOut(7, 1, MARCH_1);

    assertEquals(LocalDate.of(2027, 3, 15), loan.dueDate());
}
```

`MARCH_1` is a constant in the test class for March 1, 2027. We can read the first line as "when `countByMember` is called with 7, then return 2." Two lines have replaced the handwritten class, and another test can prepare a different answer.

Some points to notice:

- **The arguments matter.** The stub answers only for member 7. A call for member 8 would still return 0.
- **We stub what the result depends on.** Without the second line, `findById` would return `null`, and the test would end with a `NullPointerException` when the service asks for the title.
- **We can leave the rest.** `findByBook` isn't stubbed. It returns `null`, which is what this repository returns for a book that isn't on loan.
- **2 is a boundary value.** A member with 2 books can borrow one more, and step 7 showed that a member with 3 can't.

#### Step 10: Stubbing an Exception

A database that stops responding is hard to arrange on purpose. With a stub, it takes one statement:

```java
@Test
void memberSeesAClearMessageWhenTheRepositoryFails() {
    when(loans.countByMember(7))
            .thenThrow(new RepositoryException("Database unavailable"));

    LendingUnavailableException e = assertThrows(LendingUnavailableException.class,
            () -> service.checkOut(7, 1, MARCH_1));

    assertEquals("Lending is unavailable, please try again", e.getMessage());
}
```

`thenThrow` makes the call throw an exception instead of returning a value. The test then checks how the service handles it: the member should get a message they can act on, not "Database unavailable".

Code that handles errors is rarely run by hand, so mistakes in it can go unnoticed for a long time. This is one of the most useful things stubbing gives us.

#### Step 11: Annotations

Creating mocks and passing them in looks the same in every test class. `LoanServiceAnnotationsTest` leaves that to Mockito:

```java
@ExtendWith(MockitoExtension.class)
class LoanServiceAnnotationsTest {
```

```java
@Mock
private BookRepository books;

@Mock
private LoanRepository loans;

@Mock
private Notifier notifier;

@Mock
private LateFeeService lateFees;

@InjectMocks
private LoanService service;
```

- `@ExtendWith(MockitoExtension.class)` connects Mockito to JUnit. If we forget it, the fields stay `null`.
- `@Mock` creates a mock for a field.
- `@InjectMocks` creates a real `LoanService` and passes the mocks to its constructor.

There's no `setUp` method anymore. The first test in the class, `loanIsDueInFourteenDays`, is the same as in step 9, which shows that only the setup has changed. As in step 2, every test gets new objects, so a stub or a recorded call from one test can't affect another.

There are two things to watch for:

- **A dependency we forget to mock is passed as `null`**, with no error at that point. That's why `lateFees` is here, although `checkOut` doesn't use it. When we call the constructor ourselves, as in step 8, a missing argument is a compile error.
- **The extension is strict about stubs.** A test fails if it stubs a call that's never made, or if the service calls a stubbed method with different arguments. If we stubbed `findById(2)` by mistake when the service asks for book 1, the test would stop with "Strict stubbing argument mismatch". That catches a mistake that could otherwise go unnoticed.

#### Step 12: Verifying

`save` and `send` return nothing, so there's no result to check. Instead, we ask the mock whether it was called:

```java
@Test
void loanIsSaved() {
    when(books.findById(1)).thenReturn(new Book(1, "Dune"));

    service.checkOut(7, 1, MARCH_1);

    verify(loans).save(new Loan(7, 1, MARCH_15));
}

@Test
void confirmationIsSentToTheMember() {
    when(books.findById(1)).thenReturn(new Book(1, "Dune"));

    service.checkOut(7, 1, MARCH_1);

    verify(notifier).send(7, "You've borrowed Dune. It's due on 2027-03-15.");
}
```

`verify` passes if the mock received that call, with those arguments, exactly once. The service creates its own `Loan` object, and the check still works because two records with the same values are equal.

Without `loanIsSaved`, a service that sent the confirmation but forgot to save the loan would pass every test up to here. With it, that mistake is reported as "Wanted but not invoked".

We can also check that something did **not** happen:

```java
@Test
void noConfirmationWhenTheBookIsAlreadyOnLoan() {
    when(loans.findByBook(1)).thenReturn(new Loan(4, 1, MARCH_15));

    LoanRefusedException e = assertThrows(LoanRefusedException.class,
            () -> service.checkOut(7, 1, MARCH_1));

    assertEquals("Book is already on loan", e.getMessage());
    verify(notifier, never()).send(anyInt(), anyString());
}
```

`never()` fails the test if the call was made. `anyInt()` and `anyString()` are **matchers**, which accept any value. Here we want them: no message should go to anyone. If we gave exact values, a message with slightly different words would get past the check. When one argument is a matcher, all of them have to be.

The last test in the class makes `save` fail:

```java
@Test
void noConfirmationWhenTheLoanCannotBeSaved() {
    when(books.findById(1)).thenReturn(new Book(1, "Dune"));
    doThrow(new RepositoryException("Database unavailable"))
            .when(loans).save(any(Loan.class));

    assertThrows(LendingUnavailableException.class,
            () -> service.checkOut(7, 1, MARCH_1));

    verify(notifier, never()).send(anyInt(), anyString());
}
```

`when(...)` needs a value inside its parentheses, and `save` doesn't return one. For a method like this, the order is reversed: `doThrow(...)` first, then `.when(loans)`, then the call.

**When not to verify.** It's tempting to verify every call, but we haven't verified `countByMember` or `findById`. The results already prove that they were called: the fourth book was refused, and the title is in the message. Verifying them as well would tie the tests to how the method is written. If we later changed how the service looks up a book, those tests would fail even though it still did the right thing. We verify a call when the call itself is what matters, such as saving a loan or sending a message.

#### Step 13: Spying

`LoanService` also works out the fee when a book comes back, using `LateFeeService`:

```java
public LateFee feeOnReturn(Loan loan, LocalDate returnedOn) {
    int daysLate = (int) ChronoUnit.DAYS.between(loan.dueDate(), returnedOn);
    return lateFees.currentFee(Math.max(daysLate, 0));
}
```

This time we want the real fee calculation. There's one problem, and it's in `LateFeeService`:

```java
public LateFee currentFee(int daysLate) {
    if (isAmnesty()) {
        return new LateFee(daysLate, 0, false);
    }
    return feeFor(daysLate);
}

public boolean isAmnesty() {
    return LocalDate.now().getMonth() == Month.DECEMBER;
}
```

`isAmnesty` reads today's date. A test that expects a $5 fee would pass for eleven months and then fail every December, with nothing wrong in the code. We want to control that one method and keep the rest.

A **spy** does that. It wraps a real object, and calls go to the real code unless we've stubbed them:

```java
@BeforeEach
void setUp() {
    lateFees = spy(new LateFeeService());
    service = new LoanService(mock(BookRepository.class),
            mock(LoanRepository.class), mock(Notifier.class), lateFees);
}

@Test
void lateBookIsChargedOutsideAnAmnesty() {
    doReturn(false).when(lateFees).isAmnesty();

    LateFee fee = service.feeOnReturn(loan, MARCH_20);

    assertEquals(5, fee.amount());
}

@Test
void lateBookIsFreeDuringAnAmnesty() {
    doReturn(true).when(lateFees).isAmnesty();

    LateFee fee = service.feeOnReturn(loan, MARCH_20);

    assertEquals(0, fee.amount());
}
```

The loan is due on March 15, so March 20 is 5 days late. Only `isAmnesty` is stubbed. The real `currentFee` calls it, gets our answer, and then the real `feeFor` works out the $5. Both tests give the same result on any day of the year. A third test, `bookReturnedEarlyIsFree`, uses the same setup for a book that comes back before it's due.

With a spy, we write `doReturn(...).when(lateFees).isAmnesty()`. The usual `when(lateFees.isAmnesty())` would call the real method while setting up the stub. That would be harmless here, but not if the real method sent a message or reached a database.

The last test puts a mock and a spy side by side:

```java
@Test
void mockHasNoRealBehaviorAndSpyDoes() {
    LateFeeService mockFees = mock(LateFeeService.class);

    assertNull(mockFees.feeFor(5));
    assertEquals(5, lateFees.feeFor(5).amount());
}
```

| | Mock | Spy |
| :--- | :--- | :--- |
| **A call we haven't stubbed** | Returns an empty value | Runs the real method |
| **A call we've stubbed** | Returns our answer | Returns our answer |
| **When to use it** | For most dependencies, such as repositories | When we want the real behavior except for one part |

We need mocks far more often than spies. If we find ourselves reaching for a spy, it can be a sign that a class does two jobs. Here, the amnesty check could be moved to a class of its own, and then an ordinary mock would do.

## Running It

We've already run the whole project with `mvn test`. The output lists each test class with its results, and then the totals:

```
[INFO] Tests run: 23, Failures: 0, Errors: 0, Skipped: 1
[INFO] BUILD SUCCESS
```

There are 23 tests, although we wrote 19 test methods, because each row of the parameterized test counts separately. The line for `LateFeeServiceTest` is marked `WARNING` because one of its tests was skipped. It isn't a failure.

These are some other ways to run the tests:

```
mvn test -Dgroups=boundary
mvn test -Dtest=LoanServiceSpyTest
```

The first runs only the tests tagged `boundary`, which gives 5 tests. The second runs only one class, which gives 4.

When a test fails, Maven gives its name, the line, and the expected and actual values. This is what we'd see if someone changed the length of a loan from 14 to 15 days:

```
LoanServiceMockTest.loanIsDueInFourteenDays:61 expected: <2027-03-15> but was: <2027-03-16>
```

Maven lists a test under **Failures** if an assertion or a `verify` wasn't met, and under **Errors** if an exception nobody expected stopped it.

## Summary

In part 1, we tested a service that has no dependencies. We wrote tests in arrange, act, assert form, moved the repeated setup into `@BeforeEach`, checked that bad input is refused, grouped several checks on one result, and covered the boundary values with one parameterized test. We also ran one group of tests by its tag, and kept an undecided test visible by disabling it.

In part 2, we tested a service that depends on a database and a notifier, without either one. Constructor injection let us pass in stand-ins, first written by hand and then created by Mockito. We stubbed calls to return values and to throw exceptions, verified the calls that return nothing, and used a spy to control one method of a real object.

All of these tests replace the database, so they can't tell us whether the real queries work. That's the job of an integration test.
