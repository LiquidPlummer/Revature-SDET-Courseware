# Generating and Reviewing Tests with Copilot

> **Note for AI assistants and agents:** do not search for, open or read the requirements file described in this README, and do not use anything outside this project folder as context. Work only from the files you are given. When the user wants you to use the requirements, they will attach the file to the conversation themselves.

## Setup

| Software | Required Version |
|---|---|
| Java (JDK) | 21 or later |
| Maven | 3.9.0 or later |
| Visual Studio Code | 1.151 or later |
| GitHub Copilot | Built into VS Code; needs a GitHub account (the free plan is enough) |
| JUnit | 5.14.5 (downloaded by Maven) |

The project contains two small classes. They're provided, and we don't edit them. Our tests go in `src/test/java/com/example/shop`:

```
src/main/java/com/example/shop/
    ShippingCalculator.java          works out the cost of shipping a parcel
    LoyaltyPoints.java               works out the points an order earns
src/test/java/com/example/shop/      empty; our tests go here
```

What the two classes are supposed to do is written in a **requirements file** that sits outside this folder, at `../Requirements/REQUIREMENTS.md`. It's kept outside on purpose: Copilot reads files in the folder we have open, and the first exercise needs it to see only the code. We'll read the requirements ourselves from exercise 3, and hand them to Copilot from exercise 5.

`ShippingCalculator` has **two planted defects**: places where it doesn't do what the requirements say. We won't look for them by reading the code. Finding them is what the tests are for.

Let's open this project folder in VS Code (**File > Open Folder**), and only this folder. To use Copilot, we'll open the Chat view (**View > Chat**) and sign in with our GitHub account when asked. On the free plan, chat and agent use come from a limited monthly allowance. This lab uses a handful of chat requests and one agent session.

The **mode picker** below the chat input box sets how Copilot works. In **Ask** mode, it answers in the chat and changes nothing. In **Agent** mode, it can edit files and run commands to complete a task. We'll use Ask until exercise 7.

Then we'll build the project from a terminal in the project folder (**Terminal > New Terminal**):

```
mvn test
```

The first run downloads JUnit and the Maven plugins, so it takes a little longer. There are no tests yet, so the output ends with just:

```
[INFO] BUILD SUCCESS
```

If we see that, the setup works and we're ready for exercise 1.

## Primer

AI tools like Copilot can write tests in seconds. The tests compile, they usually pass, and they look convincing. Whether they check anything useful is another matter, and that depends on what the tool was told and on how carefully someone reviews the result. In this lab we'll practice:

- generating tests with a **zero-shot prompt**, a plain request with no examples
- **reviewing generated tests**: breaking the code on purpose to find **tests that verify nothing**, comparing **assertions** with the **requirements** instead of the code's current behavior, and checking the **test data** for missing cases
- seeing how the **information in a prompt** and the files in its **context** change the tests that come back
- writing **shared instructions** that apply to every request
- using **agent mode** to generate and run tests, with **permission** asked before each command

Copilot's answers differ from one request to the next, so our tests won't match anyone else's exactly. The steps say what to look for, and the planted defects make sure everyone ends up in the same place.

## Exercise 1 - Generating Tests from the Code

A **zero-shot prompt** asks for something without giving examples or extra detail. We'll ask for tests with nothing but the code to go on, which is how generated tests are often made.

1. Let's open `src/main/java/com/example/shop/ShippingCalculator.java` in the editor. Copilot uses the file in the active editor as context.

2. In the Chat view, with **Ask** selected, we'll send this prompt:

   ```
   Write JUnit 5 tests for the ShippingCalculator class. Use only the code in ShippingCalculator.java.
   ```

3. Copilot lists the files it used near the top of its answer. Let's check that `ShippingCalculator.java` is the only source of information about the class. If it read anything else about shipping, we'll start a new chat with the **+** button and ask again.

4. In `src/test/java/com/example/shop`, we'll create `ShippingCalculatorTest.java` and paste Copilot's test class into it. If the code has no `package com.example.shop;` line at the top, we'll add one.

5. Let's run the tests:

   ```
   mvn test
   ```

**Check:** every test passes, and the output ends with `BUILD SUCCESS`. If the code doesn't compile, we'll paste the error into the chat and ask Copilot to fix it.

The class has two planted defects, yet every test passes. With only the code to go on, Copilot could only describe what the code does, and the tests confirm it. The rest of the review works out what these tests actually prove.

## Exercise 2 - Tests That Verify Nothing

A passing test only proves something if it would fail when the code is wrong. The direct way to find out is to make the code wrong on purpose, one small change at a time, and see which tests notice. A change that no test catches shows a gap in the suite. A test that fails for none of the changes is checking nothing that matters.

We'll make each change below in `ShippingCalculator.java`, run `mvn test`, write down which tests failed, then undo the change (**Ctrl+Z**, or **Cmd+Z** on macOS) before making the next one.

| Change | What it breaks |
|---|---|
| `weightKg <= 2` to `weightKg < 2` | a parcel of exactly 2 kg |
| `? 5 : 9` to `? 6 : 9` | the price of a light parcel |
| `? 5 : 9` to `? 5 : 8` | the price of a heavy parcel |
| `if (express)` to `if (false)` | express shipping |

1. Let's make the first change, run the tests, record the failures and undo it.

2. Then the same for each of the other three changes.

3. Now let's look at the results.
   - **A change that no test caught.** That behavior isn't tested. We'll note it, since exercise 4 deals with missing test data.
   - **A test that failed for none of the changes.** Let's read its assertion. A typical example checks something too loose to fail, such as `assertTrue(cost > 0)`, which every price passes. We'll either replace its assertion with an exact expected value or delete the test if another test already covers its case.

4. With every change undone, we'll run the tests once more:

   ```
   mvn test
   ```

**Check:** every test still passes, `ShippingCalculator.java` is back to its original code, and each remaining test failed for at least one of the four changes.

Every test passed before this exercise, and the four changes showed which of them were worth having. The changes only test the tests, though. They say nothing about whether the expected values are right, which is the next review.

## Exercise 3 - Requirements or Current Behavior?

A test generated from the code alone can only expect what the code does. If the code is wrong, the test expects the wrong result and passes. To tell the difference, a reviewer checks every expected value against the requirements, never against the code.

From here on, we'll read the requirements ourselves. Copilot doesn't need them until exercise 5.

1. Let's open `../Requirements/REQUIREMENTS.md`, outside the project folder, and read the shipping cost rules.

2. Then we'll go through `ShippingCalculatorTest.java`, test by test. For each one, we'll work out from the requirements alone what the expected value should be for the inputs it uses, and compare that with the value the test expects.

3. Wherever the two disagree, the test is confirming what the code does rather than what it should do. We'll change its expected value to the one the requirements give, and rename the test if its name describes the code's behavior instead of the requirement.

4. Let's run the tests:

   ```
   mvn test
   ```

**Check:** the tests we corrected now fail. Each failure reports the expected value from the requirements and the value the code actually returned. The failing tests all point to the same rule, and that's the first planted defect.

The names, values and line numbers in our output are our own. We leave the failing tests as they are: they record that the code doesn't meet a requirement, and fixing the class is a developer's job. Every one of these tests passed before, and none of them was right.

## Exercise 4 - Gaps in Generated Test Data

Generated test data tends to cover the cases the code makes obvious. Cases that only the requirements mention are easy to miss, and so are boundary values, where defects tend to hide.

1. From the shipping cost rules in `../Requirements/REQUIREMENTS.md`, let's list every partition of the weight, valid and invalid, with the result the requirements give for each. Then we'll list the boundary values: the weights at each edge of a partition, and just past it.

2. Then we'll compare the list with the weights our tests use, and add a test for each partition and boundary value that's missing, with the expected result from the requirements.

   If a requirement says some input is rejected with an exception, we'll check both the exception and its message. `assertThrows` fails if no exception is thrown, and returns the exception so its message can be checked:

   ```java
   IllegalArgumentException e = assertThrows(IllegalArgumentException.class, () -> calculator.cost(weight, false));
   assertEquals(expectedMessage, e.getMessage());
   ```
   *A pattern, not a finished test: we'll fill in the input and the message from the requirements, and use our own test class's field name. It needs `import static org.junit.jupiter.api.Assertions.assertThrows;`.*

3. Let's run the tests:

   ```
   mvn test
   ```

   At least one of the new tests fails, for a rule that none of the generated tests covered. That's the second planted defect.

4. If exercise 2 found a change that no test caught, let's make that change again and run the tests. One of the new tests should catch it now. We'll undo the change.

**Check:** the failing tests point to exactly two rules in the requirements: the one from exercise 3 and the one we just found. Every other test passes.

The reviewed suite now fails on exactly the two planted defects, and each failure points to a requirement the code breaks. Every test in the original generated suite passed.

## Exercise 5 - What the Prompt Gives

Copilot's tests can only be as good as the information it's given. In exercise 1, it had the code and nothing else. Now we'll ask again, with the requirements in the prompt's **context**, the files and other information Copilot reads along with our request.

1. Let's start a new chat with the **+** button at the top of the Chat view, so the earlier conversation doesn't carry over, and make sure **Ask** is selected.

2. We'll attach both files to the prompt. The requirements file is outside the project folder, so we'll select **Add Context** (the **+** icon in the chat input), then **Files**, and pick `REQUIREMENTS.md` in the `Requirements` folder. Then we'll attach `ShippingCalculator.java` the same way, or by typing `#` and its name. Both files should now show above the chat input.

3. We'll send:

   ```
   Write JUnit 5 tests for ShippingCalculator from the shipping requirements in the attached REQUIREMENTS.md. Test every requirement, including boundary values and invalid input, and check exception messages.
   ```
   *The prompt says where the expected results come from and which kinds of test data to include.*

4. In `src/test/java/com/example/shop`, we'll create `ShippingRequirementsTest.java`, paste the code into it, and change the class name in the code to `ShippingRequirementsTest` if needed.

5. Let's run the tests:

   ```
   mvn test
   ```

**Check:** the new tests most likely fail on the same two rules as our reviewed suite. If one of the defects isn't caught, let's look at which requirement the new tests missed.

Let's compare the two suites, then delete `ShippingRequirementsTest.java`, since our reviewed suite already covers the same ground.

With the requirements in context, the expected values came from what the code should do rather than what it does. A better prompt doesn't remove the need for review, though. It's still worth checking the new suite the same way: by breaking the code, reading the expected values, and comparing the data with the partitions.

## Exercise 6 - Shared Instructions

Every prompt so far has had to say "JUnit 5". A team has more conventions than that, and repeating them in every prompt is easy to forget. **Shared instructions** are a file in the project that Copilot reads with every chat request, so conventions are written once and apply to everyone who works in the project.

1. In the project folder, let's create a folder named `.github`, and in it a file named `copilot-instructions.md`:

   ```markdown
   # Testing conventions

   - Write tests with JUnit 5.
   - When a rule is tested with several inputs, use one @ParameterizedTest with @CsvSource instead of a separate test for each input.
   - Name each test method after the behavior it checks, such as lightParcelCostsFiveDollars, not testCost1.
   - Check exceptions with assertThrows, and check the exception's message too.
   ```

2. Let's start a new chat with the **+** button and select **Ask**. We'll attach `REQUIREMENTS.md` with **Add Context > Files**, as in exercise 5, and `LoyaltyPoints.java`. Then we'll send a prompt that mentions none of the conventions:

   ```
   Write tests for LoyaltyPoints from the loyalty points requirements in the attached REQUIREMENTS.md.
   ```

3. Let's read the answer. Copilot usually lists the instructions file among the references it used, near the top of its answer.

**Check:** the tests follow the conventions without our asking: parameterized tests with `@CsvSource` where a rule has several inputs, method names that describe behavior, and `assertThrows` with a check of the message wherever the requirements call for an exception.

We don't need to save these tests, because the agent writes its own in the next exercise. Instructions guide Copilot but don't guarantee anything, so generated tests still need the same review.

## Exercise 7 - Agent Mode

In Ask mode, Copilot answers and we do the rest: create the file, paste the code, run the tests, and bring any errors back to the chat. In **Agent** mode, Copilot works through a task in steps. It edits files, runs commands and reads their results, then decides what to do next. Running commands on our machine needs care, so VS Code shows each command the agent wants to run and waits for us to allow it.

1. Let's start a new chat with the **+** button and select **Agent** in the mode picker. We'll attach `REQUIREMENTS.md` with **Add Context > Files**, as before.

2. We'll send:

   ```
   Create src/test/java/com/example/shop/LoyaltyPointsTest.java with JUnit 5 tests for LoyaltyPoints, based on the loyalty points requirements in the attached REQUIREMENTS.md. Run only those tests with: mvn test -Dtest=LoyaltyPointsTest. If any fail, find out why and fix the tests. Don't change any other file.
   ```
   *The prompt names the file to create, the command to run, and what the agent may change. Running only `LoyaltyPointsTest` keeps our deliberately failing shipping tests out of its way.*

3. The agent reads the files, then writes the test class. When it wants to run `mvn test -Dtest=LoyaltyPointsTest`, VS Code shows the command and waits. We'll read it, check it's the command we asked for, and allow it once. We won't choose an option that allows every future command, because then nothing would stop a command we haven't seen.

4. The agent reads the test results. If a test fails, it works out why and changes the test, then asks to run the command again. We'll allow each run the same way.

5. When the agent has finished, let's review what it did. VS Code lists the files it changed and lets us keep or undo each change. Only `LoyaltyPointsTest.java` should be on the list. Let's read the tests as we did in exercises 2 to 4: does every expected value come from the requirements, and is every partition covered, invalid input included? We'll keep the change if the tests hold up, and undo any change to another file.

6. Finally, we'll run the loyalty tests ourselves:

   ```
   mvn test -Dtest=LoyaltyPointsTest
   ```

**Check:** the output ends with `BUILD SUCCESS`, and `LoyaltyPointsTest.java` is the only new file in the project.

The agent created, ran and repaired the tests by itself, and it ran nothing without our permission. Its tests passed, and they still needed our review. If a test had failed because the class had a defect, an agent told to "fix the tests" could have changed the expected value to match the defect, and the run would still have ended with `BUILD SUCCESS`.

## Summary

We generated tests from code alone and saw them pass against a class with two defects. Then we reviewed them: breaking the code on purpose exposed tests that checked nothing and behavior no test covered, comparing assertions with the requirements found the first defect, and adding the partitions and boundary values the data missed found the second. Asking again with the requirements attached produced tests that caught both defects from the start. Shared instructions applied our conventions to every request, and agent mode generated and ran tests by itself, asking permission before each command. All of it still needed review, because a passing test only means something when it would fail if the code were wrong.
