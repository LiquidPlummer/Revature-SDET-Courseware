# Features and Step Definitions

## Setup

| Software | Required Version |
|---|---|
| Java (JDK) | 21 or later |
| Maven | 3.9.0 or later |
| Google Chrome | Current stable release |
| Cucumber | 7.34.9 (downloaded by Maven) |
| Selenium | 4.55.0 (downloaded by Maven) |
| JUnit | 5.14.5 (downloaded by Maven) |

The project contains **practice pages** for a small shop's sign-in, in the `pages` folder, and the Java code that tests will use, in `src/test/java/com/example/shop`. These are provided, and we don't edit them, except for `SignInSteps.java`:

```
pages/
    login.html               the sign-in page
    account.html             the page a successful sign-in leads to
src/test/java/com/example/shop/
    LoginPage.java           page object for the sign-in page
    AccountPage.java         page object for the account page
    RunCucumberTest.java     tells JUnit to run our feature files with Cucumber
    SignInSteps.java         starts and quits the browser; we add the step definitions
```

The page objects hold each page's locators and offer methods for what a user does there: `LoginPage` has `open()`, `signIn(username, password)` and `errorMessage()`, and `AccountPage` has `heading()`. `SignInSteps` has two **hooks**, methods that Cucumber runs before and after every scenario: one starts Chrome, and the other quits it, even when the scenario fails. Selenium Manager, which is built into Selenium, supplies the driver for the installed version of Chrome.

Let's open `pages/login.html` in Chrome to see what we'll be testing. The username `tester` with the password `secret123` opens the account page. Any other username or password shows an error, and so does leaving either one empty.

Then we'll build the project and run its tests from the project folder:

```
mvn test
```

The first run downloads Cucumber, Selenium, JUnit and the Maven plugins, so it takes a little longer. The output should end with:

```
[INFO] Tests run: 0, Failures: 0, Errors: 0, Skipped: 0
[INFO] BUILD SUCCESS
```

There are no feature files yet. If we see that, the setup works and we're ready for exercise 1.

## Primer

**Behavior-driven development** (BDD) starts from examples of how a system should behave, written in language the whole team can read: business people, developers and testers alike. A **user story** says who wants something and why, and its **acceptance criteria** say what must be true for the story to be done. In BDD, each criterion becomes one or more concrete examples.

**Gherkin** is the language those examples are written in, and **Cucumber** is the tool that runs them. A **feature file** describes one feature in **scenarios**, and each scenario is a list of steps. Cucumber matches each step to a **step definition**, a Java method that carries it out. In this lab we'll practice:

- writing a **feature** and a **scenario** from acceptance criteria, using **Given, When, Then**
- writing **step definitions** that call **page objects**
- using **step parameters**, so one step definition serves many scenarios
- replacing similar scenarios with a **scenario outline** and an **examples table**
- moving shared starting steps into a **background**

Here's the user story we'll work from, with its acceptance criteria:

> **As a** registered shopper, **I want** to sign in, **so that** I can see my account.
>
> 1. A shopper who signs in with the correct username and password sees their account page.
> 2. A shopper who signs in with a wrong password or an unknown username sees the error "Wrong username or password."
> 3. A shopper who leaves the username or the password empty sees the error "Enter a username and password."

## Exercise 1 - Writing a Scenario

A scenario is a concrete example of one acceptance criterion, in three parts:

- **Given** puts the system in a known starting state.
- **When** is the action the scenario is about.
- **Then** checks the outcome.

The steps describe what the shopper does and sees, not which fields and buttons the test uses. That keeps the scenario readable for the whole team, and it stays true even if the page's layout changes.

1. We'll create the folder `src/test/resources/features`, and in it a file named `sign_in.feature`, starting with the feature's name and its story:

   ```gherkin
   Feature: Sign in
     As a registered shopper
     I want to sign in
     So that I can see my account
   ```
   *Every feature file starts with `Feature:` and a name. The lines below it are a free-text description, and Cucumber doesn't run them.*

2. Below the description, after a blank line, we'll add a scenario for the first acceptance criterion:

   ```gherkin
     Scenario: Signing in with the correct password
       Given I am on the sign-in page
       When I sign in with the correct password
       Then I see my account page
   ```
   *Indented two spaces under the feature, with its steps indented two more. Gherkin doesn't require the indentation, but it makes the structure easy to see.*

3. Let's run the tests:

   ```
   mvn test
   ```

   Cucumber found the scenario, but no step definitions exist yet, so all three steps are **undefined**. The run fails, and it suggests code for each step:

   ```
   [ERROR] Errors: 
   [ERROR]   RunCucumberTest.Signing in with the correct password » UndefinedStep The step 'I am on the sign-in page' and 2 other step(s) are undefined.
   You can implement these steps using the snippet(s) below:

   @Given("I am on the sign-in page")
   public void iAmOnTheSignInPage() {
       // Write code here that turns the phrase above into concrete actions
       throw new io.cucumber.java.PendingException();
   }
   @When("I sign in with the correct password")
   public void iSignInWithTheCorrectPassword() {
       // Write code here that turns the phrase above into concrete actions
       throw new io.cucumber.java.PendingException();
   }
   @Then("I see my account page")
   public void iSeeMyAccountPage() {
       // Write code here that turns the phrase above into concrete actions
       throw new io.cucumber.java.PendingException();
   }
   ```

**Check:** the output reports the scenario with all three steps undefined, ending with:

```
[ERROR] Tests run: 1, Failures: 0, Errors: 1, Skipped: 0
```

We wrote an acceptance criterion as an example the whole team can read, and Cucumber read it before any code existed. The error isn't a defect in the shop: it's Cucumber telling us which steps still need code.

## Exercise 2 - Step Definitions

A step definition is a Java method with an annotation, such as `@Given("I am on the sign-in page")`, whose text matches a step. When Cucumber runs a step, it finds the matching method and calls it. The step definitions do the work through the page objects, so they read almost as plainly as the steps: open the sign-in page, sign in, read the heading.

1. Let's open `SignInSteps.java` and add the imports. `assertEquals` goes below the `package` line:

   ```java
   import static org.junit.jupiter.api.Assertions.assertEquals;
   ```

   And the step annotations go below the `Before` import:

   ```java
   import io.cucumber.java.en.Given;
   import io.cucumber.java.en.Then;
   import io.cucumber.java.en.When;
   ```

2. We'll copy the three snippets from the output into the class, below `quitBrowser`, and replace each method's body, comment and `throw` line included. The `Given` step opens the sign-in page:

   ```java
   @Given("I am on the sign-in page")
   public void iAmOnTheSignInPage() {
       new LoginPage(driver).open();
   }
   ```
   *Each step creates the page object it needs, using the browser that the `@Before` hook started.*

3. The `When` step signs in:

   ```java
   @When("I sign in with the correct password")
   public void iSignInWithTheCorrectPassword() {
       new LoginPage(driver).signIn("tester", "secret123");
   }
   ```

4. And the `Then` step checks that we reached the account page:

   ```java
   @Then("I see my account page")
   public void iSeeMyAccountPage() {
       assertEquals("My account", new AccountPage(driver).heading());
   }
   ```
   *The check uses an ordinary JUnit assertion. If it fails, the step fails, and so does the scenario.*

5. Let's run the tests:

   ```
   mvn test
   ```

   A Chrome window opens, signs in and closes. The output lists the scenario's steps, each with the method that ran it.

**Check:** the output ends with:

```
[INFO] Tests run: 1, Failures: 0, Errors: 0, Skipped: 0
[INFO] BUILD SUCCESS
```

The scenario is now a running test. The feature file says what the shopper does and sees, the step definitions connect each step to code, and the page objects deal with the page itself.

## Exercise 3 - Step Parameters

The second acceptance criterion covers a wrong password and an unknown username. Writing a new step definition for every username and password would be endless. Instead, a step can contain **parameters**: values in the step's text that Cucumber passes to the step definition as arguments. A value in double quotes matches `{string}` in the step definition's text.

1. Let's add two scenarios to the end of `sign_in.feature`, one for each half of the criterion:

   ```gherkin

     Scenario: Signing in with a wrong password
       Given I am on the sign-in page
       When I sign in as "tester" with password "wrong"
       Then I see the error "Wrong username or password."

     Scenario: Signing in with an unknown username
       Given I am on the sign-in page
       When I sign in as "someone" with password "secret123"
       Then I see the error "Wrong username or password."
   ```
   *The values the scenarios use are in double quotes.*

2. Let's run the tests:

   ```
   mvn test
   ```

   The new steps are undefined. Both scenarios get the same suggestions, because Cucumber recognized the quoted values as parameters:

   ```
   @When("I sign in as {string} with password {string}")
   public void iSignInAsWithPassword(String string, String string2) {
       // Write code here that turns the phrase above into concrete actions
       throw new io.cucumber.java.PendingException();
   }
   @Then("I see the error {string}")
   public void iSeeTheError(String string) {
       // Write code here that turns the phrase above into concrete actions
       throw new io.cucumber.java.PendingException();
   }
   ```

3. In `SignInSteps`, we'll replace the `iSignInWithTheCorrectPassword` method with the new `When` step, giving its parameters meaningful names:

   ```java
   @When("I sign in as {string} with password {string}")
   public void iSignInAsWithPassword(String username, String password) {
       new LoginPage(driver).signIn(username, password);
   }
   ```
   *Cucumber passes the first quoted value as `username` and the second as `password`.*

4. At the end of the class, we'll add the new `Then` step:

   ```java
   @Then("I see the error {string}")
   public void iSeeTheError(String message) {
       assertEquals(message, new LoginPage(driver).errorMessage());
   }
   ```

5. The first scenario's `When` step no longer has a step definition. In `sign_in.feature`, we'll rewrite it to use the new one:

   ```gherkin
       When I sign in as "tester" with password "secret123"
   ```

6. Let's run the tests:

   ```
   mvn test
   ```

**Check:** the output ends with:

```
[INFO] Tests run: 3, Failures: 0, Errors: 0, Skipped: 0
[INFO] BUILD SUCCESS
```

One step definition now signs in for all three scenarios, with whatever username and password each one gives it. A new scenario that signs in needs no new code.

## Exercise 4 - Scenario Outlines

The two wrong-details scenarios are identical except for their values, and the third acceptance criterion would add two more just like them. A **scenario outline** writes the steps once, with placeholders in angle brackets, and an **examples table** supplies the values. Cucumber runs the outline once for each row, with the row's values in place of the placeholders.

1. In `sign_in.feature`, we'll replace the two wrong-details scenarios with an outline:

   ```gherkin
     Scenario Outline: Signing in with missing or wrong details
       Given I am on the sign-in page
       When I sign in as "<username>" with password "<password>"
       Then I see the error "<error>"
   ```
   *`<username>`, `<password>` and `<error>` are placeholders, named after the table's columns.*

2. Below the outline's steps, after a blank line, we'll add the examples table. Its first row names the columns, and each row after it is one example:

   ```gherkin
       Examples:
         | username | password  | error                          |
         | tester   | wrong     | Wrong username or password.    |
         | someone  | secret123 | Wrong username or password.    |
         |          | secret123 | Enter a username and password. |
         | tester   |           | Enter a username and password. |
   ```
   *The first two rows are the scenarios we replaced. The last two cover the third acceptance criterion, each with an empty value. Lining up the columns is optional, but it makes the table easier to read.*

3. Let's run the tests:

   ```
   mvn test
   ```

   The output lists the outline four times, once for each row, with the row's line number in the feature file.

**Check:** the output ends with:

```
[INFO] Tests run: 5, Failures: 0, Errors: 0, Skipped: 0
[INFO] BUILD SUCCESS
```

Two acceptance criteria are now covered by one outline, and the existing step definitions ran every row without changes. Each new case is one more row, and the table shows all the cases side by side.

## Exercise 5 - Backgrounds

Every scenario in the feature starts with the same step, `Given I am on the sign-in page`. A **background** holds steps that run before every scenario in the feature, so the shared starting point is written once.

1. In `sign_in.feature`, below the feature's description, we'll add a background:

   ```gherkin
     Background:
       Given I am on the sign-in page
   ```
   *Indented like a scenario. It runs before each scenario, and before each row of an outline.*

2. Then we'll remove the `Given I am on the sign-in page` line from the scenario and from the outline. The feature now reads:

   ```gherkin
   Feature: Sign in
     As a registered shopper
     I want to sign in
     So that I can see my account

     Background:
       Given I am on the sign-in page

     Scenario: Signing in with the correct password
       When I sign in as "tester" with password "secret123"
       Then I see my account page

     Scenario Outline: Signing in with missing or wrong details
       When I sign in as "<username>" with password "<password>"
       Then I see the error "<error>"

       Examples:
         | username | password  | error                          |
         | tester   | wrong     | Wrong username or password.    |
         | someone  | secret123 | Wrong username or password.    |
         |          | secret123 | Enter a username and password. |
         | tester   |           | Enter a username and password. |
   ```

3. Let's run the tests:

   ```
   mvn test
   ```

**Check:** the output ends with:

```
[INFO] Tests run: 5, Failures: 0, Errors: 0, Skipped: 0
[INFO] BUILD SUCCESS
```

The tests are unchanged, and each scenario now shows only what makes it different. A background suits steps that are short and that every scenario genuinely shares. A long one hides the starting point from the reader of each scenario.

## Summary

We turned a user story's acceptance criteria into a feature file. We wrote a scenario in Given, When, Then form, saw Cucumber report its steps as undefined and suggest code, and wrote step definitions that call page objects. Step parameters let one step definition serve every scenario that differs only in its values, a scenario outline and its examples table replaced near-identical scenarios, and a background holds the step every scenario starts with.
