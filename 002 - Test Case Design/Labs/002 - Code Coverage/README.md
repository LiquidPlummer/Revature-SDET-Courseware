# Code Coverage

## Setup

| Software | Required Version |
|---|---|
| Java (JDK) | 21 or later |
| Maven | 3.9.0 or later |
| JUnit | 5.14.5 (downloaded by Maven) |
| JaCoCo | 0.8.16 (downloaded by Maven) |

The project is a small part of a food delivery service. The code we're measuring lives in `src/main/java/com/example/delivery`, and the provided tests live in `src/test/java/com/example/delivery`:

```
src/main/java/com/example/delivery/
    DeliveryFee.java         provided, not edited
    FreeDelivery.java        provided, not edited
src/test/java/com/example/delivery/
    DeliveryFeeTest.java     exercises 6 and 7
    FreeDeliveryTest.java    exercise 8
```

We build the project and run its tests from the project folder:

```
mvn test
```

The first run downloads JUnit, JaCoCo and the Maven plugins, so it takes a little longer. The output should end with:

```
[INFO] Tests run: 5, Failures: 0, Errors: 0, Skipped: 5
[INFO] BUILD SUCCESS
```

Every test is skipped because we haven't entered any values yet. **JaCoCo** watches which code runs during the tests and writes a coverage report. Let's open `target/site/jacoco/index.html` in a browser. If we see a table listing the package `com.example.delivery`, the setup works and we're ready for exercise 6.

## Primer

**White box testing** chooses tests by reading the code, so that the tests reach parts of it that a requirement alone might not point to. **Code coverage** measures how much of the code the tests ran. We'll practice three kinds:

- **statement coverage**: the share of statements that ran
- **branch coverage**: the share of decision outcomes that were taken, such as an `if` being true and being false
- **condition testing**: checking that each condition in a compound decision, such as `a && b`, was both true and false

As in a black box lab, we don't write any test code. Each test file starts with variables set to `null`. Each test case has its inputs and an **expected result**, which we work out from the requirement before running anything. The provided checks below the line run each case and compare the result with our expected value:

```java
// ---- Our values: replace each null ----
static final Integer CASE_1_DISTANCE = null;
...
// ---- Provided checks: nothing below this line needs to change ----
```
*The top of each test file. We edit above the line, never below it.*

A case we haven't filled in yet is skipped. If a case fails, our expected result doesn't match the requirement, and the failure names the variable to fix.

**Reading the report.** After each run, we refresh `target/site/jacoco/index.html`, then select `com.example.delivery` and a class name. The table shows missed lines and missed branches for each method. Selecting a method opens its source code, colored line by line:

- **green**: the line ran, and every branch on it was taken
- **yellow**: the line ran, but some of its branches weren't taken
- **red**: the line never ran

A diamond in the margin marks a line with a decision. Hovering over it shows how many of its branches were missed. JaCoCo counts lines rather than statements, but each line in this lab's code holds one statement, so line coverage here is statement coverage.

The report is only written when every test passes. If a test fails, the build stops first, and the report in the browser is still the one from the previous run. We fix the failing value before reading the report.

## Exercise 6 - Statement Coverage

Statement coverage asks whether every statement ran at least once. A statement that never runs is code we know nothing about. Here's the provided method in `DeliveryFee.java`, which we'll read but not change:

```java
public int calculate(int distanceKm, boolean express) {
    int fee = 5;
    if (distanceKm > 10) {
        fee = fee + 3;
    }
    if (express) {
        fee = fee * 2;
    }
    return fee;
}
```
*The provided method. Each `if` adds to the fee only when its condition is true.*

And here's its requirement, which gives us the expected results:

> Delivery costs $5. Deliveries of more than 10 km cost $3 more. Express delivery doubles the fee, including any distance charge.

Our goal is to reach every statement with as few test cases as possible.

1. Let's open `DeliveryFeeTest.java`. Case 1 has a distance, an express choice and an expected fee:

   ```java
   static final Integer CASE_1_DISTANCE = null;
   static final Boolean CASE_1_EXPRESS = null;
   static final Integer CASE_1_EXPECTED_FEE = null;
   ```
   *The inputs and expected result for case 1.*

2. Reading the method, we'll choose a distance and an express value that make every statement run, including both statements inside the `if` blocks. One case is enough. We replace the first two `null`s with those inputs.

3. We'll work out the fee for our inputs from the requirement, and replace the third `null` with it.

4. Let's run the file's tests:

   ```
   mvn test -Dtest=DeliveryFeeTest
   ```

**Check:** the output ends with:

```
[INFO] Tests run: 2, Failures: 0, Errors: 0, Skipped: 1
[INFO] BUILD SUCCESS
```

In the report, `DeliveryFee` shows 0 missed lines, and no line of `calculate` is red. One test case ran every statement, which is 100% statement coverage.

## Exercise 7 - Branch Coverage

Let's look at the report again. The two `if` lines are yellow, and hovering over each diamond shows "1 of 2 branches missed." The `DeliveryFee` row shows 50% branch coverage.

Every statement ran, but case 1 made both conditions true, so we've never seen what happens when either one is false. An `if` without an `else` has no statement of its own for the false outcome, so statement coverage can't notice it's missing. Branch coverage does: every decision has to go both ways. That's why full branch coverage includes full statement coverage, but not the reverse.

1. In `DeliveryFeeTest.java`, we'll fill in case 2, choosing inputs that take the two branches case 1 missed:

   ```java
   static final Integer CASE_2_DISTANCE = null;
   static final Boolean CASE_2_EXPRESS = null;
   static final Integer CASE_2_EXPECTED_FEE = null;
   ```
   *The inputs and expected result for case 2.*

2. As before, the expected fee comes from the requirement.

3. Let's run the file's tests:

   ```
   mvn test -Dtest=DeliveryFeeTest
   ```

**Check:** the output ends with:

```
[INFO] Tests run: 2, Failures: 0, Errors: 0, Skipped: 0
[INFO] BUILD SUCCESS
```

In the report, the `if` lines are green, their diamonds show "All 2 branches covered.", and `DeliveryFee` shows 100% branch coverage. One more case took us from 100% statement coverage to 100% branch coverage.

## Exercise 8 - Condition Testing

A **compound decision** is built from more than one condition. Here's the provided method in `FreeDelivery.java`:

```java
public boolean qualifies(int orderTotal, int distanceKm) {
    if (orderTotal >= 40 && distanceKm <= 5) {
        return true;
    }
    return false;
}
```
*A decision with two conditions joined by `&&`.*

And its requirement:

> An order gets free delivery when its total is $40 or more and the delivery is 5 km or less.

**Condition testing** checks that each condition has been both true and false. There's a catch: Java stops evaluating `&&` as soon as the left side is false, because the result can't be true anymore. A condition that's never evaluated hasn't been tested, whatever value we chose for it. JaCoCo counts each condition's outcomes as separate branches, so this decision has four branches, and the report shows which ones never happened.

1. Let's open `FreeDeliveryTest.java`. Each case has an order total, a distance and an expected result, `true` or `false`:

   ```java
   static final Integer CASE_1_TOTAL = null;
   static final Integer CASE_1_DISTANCE = null;
   static final Boolean CASE_1_EXPECTED = null;
   ```
   *The inputs and expected result for case 1. Cases 2 and 3 follow the same pattern.*

2. A natural first attempt is to give each condition a turn at being false. We'll fill in two cases:
   - **Case 1:** a total of $40 or more, and a distance over 5 km
   - **Case 2:** a total under $40, and a distance of 5 km or less

   Between them, the total is true once and false once, and so is the distance. Or so it seems. We'll fill in the expected results from the requirement, and leave case 3 as `null`.

3. Let's run the file's tests:

   ```
   mvn test -Dtest=FreeDeliveryTest
   ```

   The tests pass, with one skipped. In the report, the `if` line in `qualifies` is yellow, and its diamond shows "1 of 4 branches missed." In case 2, the total was under $40, so Java never evaluated the distance. The distance condition has been false (case 1) but never true. Since the decision is only true when both conditions are true, `return true;` is red as well.

4. We'll fill in case 3 with inputs that make the distance condition true while it's actually evaluated: a total of $40 or more and a distance of 5 km or less. Then we run the tests again:

   ```
   mvn test -Dtest=FreeDeliveryTest
   ```

**Check:** the output ends with:

```
[INFO] Tests run: 3, Failures: 0, Errors: 0, Skipped: 0
[INFO] BUILD SUCCESS
```

In the report, the diamond shows "All 4 branches covered.", and every line of `qualifies` is green. Each condition has now been evaluated as both true and false, which took three cases rather than the two that seemed enough.

## Summary

Running every test file now gives:

```
mvn test
```

```
[INFO] Tests run: 5, Failures: 0, Errors: 0, Skipped: 0
[INFO] BUILD SUCCESS
```

We chose test inputs by reading the code, and used a coverage report to see what they reached. One case gave 100% statement coverage, but the report showed that two branches were never taken, and a second case covered them. For a compound decision, short-circuit evaluation meant that a condition we thought we'd tested never ran, and a third case was needed to evaluate it both ways.
