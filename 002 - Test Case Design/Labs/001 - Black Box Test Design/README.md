# Black Box Test Design

## Setup

| Software | Required Version |
|---|---|
| Java (JDK) | 21 or later |
| Maven | 3.9.0 or later |
| JUnit | 5.14.5 (downloaded by Maven) |

The project is a small part of a restaurant booking system. The rules it enforces live in `src/main/java/com/example/booking`, and the provided tests live in `src/test/java/com/example/booking`:

```
src/main/java/com/example/booking/
    PartySizeRule.java       provided, not edited
    NameRule.java            provided, not edited
    DepositRule.java         provided, not edited
    BookingStatus.java       provided, not edited
src/test/java/com/example/booking/
    PartySizeTest.java       exercises 1 and 2
    NameTest.java            exercise 3
    DepositTest.java         exercise 4
    BookingStatusTest.java   exercise 5
```

We build the project and run all of its tests from the project folder:

```
mvn test
```

The first run downloads JUnit and the Maven plugins, so it takes a little longer. The output should end with:

```
[INFO] Tests run: 34, Failures: 0, Errors: 0, Skipped: 34
[INFO] BUILD SUCCESS
```

Every test is skipped because we haven't entered any values yet. If we see that, the setup works and we're ready for exercise 1.

## Primer

**Black box testing** designs tests from a description of what the software should do, without looking at its code. Each exercise gives a requirement, and we choose our test values from the requirement alone. We don't open anything in `src/main`.

We'll practice:

- choosing one value from each **equivalence partition**, valid and invalid
- finding the **boundary values** at the edges of a valid range, for a number and for text
- completing a **decision table**, deciding the expected result for every combination of conditions
- completing a **state table**, including the **invalid transitions**

We don't write any test code. Each test file starts with a list of variables, all set to `null`, and that's where our work goes:

```java
// ---- Our values: replace each null with a whole number ----
static final Integer TOO_FEW_GUESTS = null;
...
// ---- Provided checks: nothing below this line needs to change ----
```
*The top of each test file. We edit above the line, never below it.*

Below the line, the provided checks run each of our values through the booking system. A value we haven't filled in yet is skipped. A wrong value fails, and the failure names the variable, so we always know which one to fix. The booking system's code is correct, so a failing test always means a value needs another look.

We can run one test file at a time by naming it:

```
mvn test -Dtest=PartySizeTest
```

## Exercise 1 - Equivalence Partitions

An **equivalence partition** is a group of inputs that the system should treat the same way. Partitions of input that should be accepted are valid partitions, and partitions that should be refused are **invalid partitions**. One value can stand for its whole partition, because every value in it goes through the same logic. A test with a value from a valid partition is a **positive test**, checking the happy path, and a test with a value from an invalid partition is a **negative test**, checking a sad path. A requirement usually needs both.

Here's the requirement for party size:

> A party size from 2 to 12 is `ACCEPTED`. A smaller size is `TOO_FEW`, and a larger size is `TOO_MANY`.

That gives three partitions: one valid and two invalid.

1. Let's open `PartySizeTest.java`. The first three variables are one for each partition:

   ```java
   static final Integer TOO_FEW_GUESTS = null;
   static final Integer VALID_SIZE = null;
   static final Integer TOO_MANY_GUESTS = null;
   ```
   *One variable for each partition of party size.*

2. We'll replace each `null` with a whole number from that partition. Any value inside the partition is a correct choice. For example, if we pick 7 for the valid partition, the line becomes:

   ```java
   static final Integer VALID_SIZE = 7;
   ```
   *A value from the valid partition.*

   We choose our own values for the other two partitions in the same way.

3. Let's run the file's tests:

   ```
   mvn test -Dtest=PartySizeTest
   ```

**Check:** the output ends with:

```
[INFO] Tests run: 7, Failures: 0, Errors: 0, Skipped: 4
[INFO] BUILD SUCCESS
```

The three partition tests pass. The four skipped tests belong to exercise 2.

We've covered every partition of the input with three values. Testing 6 or 8 as well would tell us almost nothing more than 7 does, because the system handles them the same way.

## Exercise 2 - Boundary Values

Defects tend to sit at the edges of a range, because that's where a developer had to choose between `<` and `<=`. **Boundary value analysis** tests those edges. Using **two-value analysis**, at each edge we test the last value on one side and the first value on the other. **Three-value analysis** adds the value on the far side of each boundary as well. We'll use two-value analysis here.

The party size range has two edges, so there are four boundary values: the value just outside and just inside the lower edge, and the value just inside and just outside the upper edge. Each one has exactly one correct answer.

1. In `PartySizeTest.java`, we'll replace the `null` in each of the next four variables:

   ```java
   static final Integer LOWER_OUTSIDE = null;
   static final Integer LOWER_INSIDE = null;
   static final Integer UPPER_INSIDE = null;
   static final Integer UPPER_OUTSIDE = null;
   ```
   *The boundary values at both edges of the valid range.*

2. Let's run the tests again:

   ```
   mvn test -Dtest=PartySizeTest
   ```

   An off-by-one choice is the most common mistake here. For example, if we'd entered 3 for `LOWER_INSIDE`, the run would end with:

   ```
   [ERROR] Failures:
   [ERROR]   PartySizeTest.lowerInside:61 LOWER_INSIDE should be the smallest accepted size, so one less should be too few ==> expected: <TOO_FEW> but was: <ACCEPTED>
   [ERROR] Tests run: 7, Failures: 1, Errors: 0, Skipped: 0
   [INFO] BUILD FAILURE
   ```

   The value 3 is accepted, but so is the size one less than it, so 3 isn't on the edge. If we see a failure like this, we fix the value it names and run the tests again.

**Check:** the output ends with:

```
[INFO] Tests run: 7, Failures: 0, Errors: 0, Skipped: 0
[INFO] BUILD SUCCESS
```

Four values now test both edges of the range, which is where a mistake in the code is most likely.

## Exercise 3 - Partitions and Boundaries for Text

The same techniques work for inputs that aren't numbers. For text, the partitions are often about length, and the boundaries are the shortest and longest lengths allowed.

Here's the requirement for the name on a booking:

> A name from 2 to 20 characters long, counting spaces, is `ACCEPTED`. A shorter name is `TOO_SHORT`, and a longer name is `TOO_LONG`.

1. Let's open `NameTest.java`. It has the same seven variables as the party size test, but each one holds text:

   ```java
   static final String TOO_SHORT_NAME = null;
   static final String VALID_NAME = null;
   static final String TOO_LONG_NAME = null;

   static final String LOWER_OUTSIDE = null;
   static final String LOWER_INSIDE = null;
   static final String UPPER_INSIDE = null;
   static final String UPPER_OUTSIDE = null;
   ```
   *One name from each partition, then the four boundary values.*

2. We'll replace each `null` with a name in double quotes, such as `"Rivera"`. For a boundary value, only the length matters, so the characters can be anything. Counting out a long name is error-prone, and Java's `repeat` method can build a name of an exact length for us:

   ```java
   "x".repeat(5)
   ```
   *A name of exactly five characters: `"xxxxx"`.*

3. Let's run the file's tests:

   ```
   mvn test -Dtest=NameTest
   ```

**Check:** the output ends with:

```
[INFO] Tests run: 7, Failures: 0, Errors: 0, Skipped: 0
[INFO] BUILD SUCCESS
```

We've applied partitions and boundaries to text. For a number, the boundaries are values; for text, they're lengths.

## Exercise 4 - Decision Tables

A **decision table** suits a requirement where the result depends on several conditions together. It lists every combination of the conditions, so none gets overlooked. Each column is one combination, called a **rule**, and the bottom row is the result. Deciding that result from the requirement, before anything runs, gives each rule its **expected result**.

Here's the requirement for deposits:

> A booking needs a deposit when the party is large (more than 8 guests) or the booking is for a weekend evening. Members never pay a deposit.

There are three conditions, each either yes or no, so there are 2 × 2 × 2 = 8 rules:

| | 1 | 2 | 3 | 4 | 5 | 6 | 7 | 8 |
| :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| **Large party** | Yes | Yes | Yes | Yes | No | No | No | No |
| **Weekend evening** | Yes | Yes | No | No | Yes | Yes | No | No |
| **Member** | Yes | No | Yes | No | Yes | No | Yes | No |
| **Deposit required** | ? | ? | ? | ? | ? | ? | ? | ? |

1. Let's open `DepositTest.java`. There's one variable for each rule in the table:

   ```java
   static final Boolean RULE_1 = null;
   ...
   static final Boolean RULE_8 = null;
   ```
   *One expected result for each column of the table.*

2. For each rule, we'll read its column, decide from the requirement whether a deposit is required, and replace `null` with `true` or `false`. The rules where the conditions pull in different directions, such as a large party for a member, are the ones a reader of the requirement is most likely to skip, so each one gets a deliberate answer.

3. Let's run the file's tests:

   ```
   mvn test -Dtest=DepositTest
   ```

   A failure names the rule, such as `RULE_3`. "Expected" is the value we entered, and "was" is what the booking system did.

**Check:** the output ends with:

```
[INFO] Tests run: 8, Failures: 0, Errors: 0, Skipped: 0
[INFO] BUILD SUCCESS
```

Every combination of conditions now has an expected result, and each column is ready to become a test case.

## Exercise 5 - State Transitions

Some systems respond differently to the same event depending on what has already happened. A **state** is a condition something stays in until something happens, an **event** is what happens, and a **transition** is the move from one state to another that an event causes. A **state transition diagram** shows the allowed transitions:

```mermaid
stateDiagram-v2
    direction LR
    [*] --> BOOKED
    BOOKED --> SEATED: SEAT
    SEATED --> FINISHED: FINISH
    BOOKED --> CANCELLED: CANCEL
```
*The states of a booking. The dot marks the starting point.*

The diagram shows only what's allowed. A **state table** has a cell for every pairing of state and event, so it also shows the transitions that shouldn't be possible. Those **invalid transitions** are easy to forget, and the booking system must refuse them. The starting state is each test's **precondition**: it has to be true before the event is sent.

| State | SEAT | FINISH | CANCEL |
| :--- | :--- | :--- | :--- |
| **BOOKED** | ? | ? | ? |
| **SEATED** | ? | ? | ? |
| **FINISHED** | ? | ? | ? |
| **CANCELLED** | ? | ? | ? |

1. Let's open `BookingStatusTest.java`. There's one variable for each cell of the table, named with the starting state and then the event:

   ```java
   static final Cell BOOKED_SEAT = null;
   static final Cell BOOKED_FINISH = null;
   static final Cell BOOKED_CANCEL = null;
   ...
   ```
   *One expected result for each cell of the state table.*

2. For each cell, we'll decide from the diagram where the booking goes, and replace `null` with that state, written as `Cell.SEATED`, `Cell.FINISHED` and so on. Where the diagram has no arrow for that event, we write `Cell.INVALID`:

   ```java
   static final Cell BOOKED_SEAT = Cell.SEATED;
   ```
   *The cell for a booked table being seated: the arrow from BOOKED leads to SEATED.*

3. Let's run the file's tests:

   ```
   mvn test -Dtest=BookingStatusTest
   ```

**Check:** the output ends with:

```
[INFO] Tests run: 12, Failures: 0, Errors: 0, Skipped: 0
[INFO] BUILD SUCCESS
```

The diagram has three arrows, but the table has twelve cells. The other nine are invalid transitions, each one a negative test that the diagram alone wouldn't suggest.

## Summary

Running every test file now gives:

```
mvn test
```

```
[INFO] Tests run: 34, Failures: 0, Errors: 0, Skipped: 0
[INFO] BUILD SUCCESS
```

We designed tests from requirements alone, without reading the code. We chose one value per equivalence partition, found the exact boundary values for a number range and for a text length, decided the expected result for every rule in a decision table, and completed a state table, including the invalid transitions a diagram leaves out. Each technique turned a requirement into a small set of values that test it thoroughly.
