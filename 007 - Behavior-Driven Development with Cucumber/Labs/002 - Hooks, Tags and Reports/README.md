# Hooks, Tags and Reports

## Setup

| Software | Required Version |
|---|---|
| Java (JDK) | 21 or later |
| Maven | 3.9.0 or later |
| Google Chrome | Current stable release |
| Cucumber | 7.34.9 (downloaded by Maven) |
| Selenium | 4.55.0 (downloaded by Maven) |
| JUnit | 5.14.5 (downloaded by Maven) |

The project is a small working Cucumber suite for a shop's sign-in. The **practice pages** in the `pages` folder and the page objects are provided, and we don't edit them. We'll restructure the step definitions, and later add tags to the feature files and options to the runner:

```
pages/
    login.html                 the sign-in page
    account.html               the page a successful sign-in leads to
src/test/java/com/example/shop/
    LoginPage.java             page object for the sign-in page
    AccountPage.java           page object for the account page
    RunCucumberTest.java       tells JUnit to run the feature files with Cucumber
    ShopSteps.java             every step definition, in one class
src/test/resources/features/
    sign_in.feature            signing in, with right and wrong details
    account.feature            signing out
```

Selenium Manager, which is built into Selenium, supplies the driver for the installed version of Chrome, so there's nothing to install by hand.

Let's look at the two feature files, then at `ShopSteps.java`. Each scenario's first step starts Chrome, and its last step quits it.

Then we'll build the project and run its tests from the project folder:

```
mvn test
```

The first run downloads Cucumber, Selenium, JUnit and the Maven plugins, so it takes a little longer. A Chrome window opens and closes for each of the six scenarios: two from the feature files' scenarios and four from the rows of the outline. The output should end with:

```
[INFO] Tests run: 6, Failures: 0, Errors: 0, Skipped: 0
[INFO] BUILD SUCCESS
```

If we see that, the setup works and we're ready for exercise 6.

## Primer

The suite works, but it has the kind of problems that grow with a suite. In this lab we'll practice:

- moving setup and cleanup into **hooks**, so every scenario starts fresh and cleans up after itself
- **sharing data between steps** in different classes, with each scenario **isolated** from the next
- marking scenarios with **tags**, and choosing which to run with an **execution option**
- configuring the **runner class** to write **HTML and XML reports**, and reading **step results** in them

When Maven runs the tests, it hands them to JUnit, and the runner class tells JUnit to pass the feature files to Cucumber. Cucumber then reports each scenario back to JUnit as a test, which is why Maven counts scenarios as tests.

## Exercise 6 - Hooks

A **hook** is a method that Cucumber runs at a set point around each scenario, without a step in the feature file. An `@Before` hook runs before every scenario, and an `@After` hook runs after every scenario, whether it passed or failed. Steps describe the behavior being tested. Hooks take care of technical setup and cleanup, such as starting a browser, which nobody reading the feature file needs to see.

Right now, the browser is quit by each scenario's last step. If an earlier step fails, the last step never runs.

1. To see the problem, we'll make one scenario fail. In `sign_in.feature`, we'll change the error in the first row of the examples table to `Wrong password.`:

   ```gherkin
         | tester   | wrong     | Wrong password.                |
   ```

2. Let's run the tests:

   ```
   mvn test
   ```

   That row fails:

   ```
   [ERROR] Failures: 
   [ERROR]   RunCucumberTest.Example #1.1 expected: <Wrong password.> but was: <Wrong username or password.>
   [ERROR] Tests run: 6, Failures: 1, Errors: 0, Skipped: 0
   ```

   One Chrome window is still open after the run, because the step that would have quit it failed first. We'll close it ourselves.

3. Now the hooks. In `ShopSteps.java`, we'll add two imports above the `Given` import:

   ```java
   import io.cucumber.java.After;
   import io.cucumber.java.Before;
   ```

4. Below the `driver` field, we'll add the hooks:

   ```java
   @Before
   public void startBrowser() {
       driver = new ChromeDriver();
   }

   @After
   public void quitBrowser() {
       driver.quit();
   }
   ```
   *Every scenario now starts with a new browser and ends by quitting it, whatever happens in its steps.*

5. Then we'll remove the browser handling from the steps: the `driver = new ChromeDriver();` line from both `Given` steps, and the `driver.quit();` line from all three `Then` steps.

6. Let's run the tests again:

   ```
   mvn test
   ```

   The same row fails, but no Chrome window is left open this time.

7. We'll change the error back to `Wrong username or password.`, and run the tests once more:

   ```
   mvn test
   ```

**Check:** the output ends with:

```
[INFO] Tests run: 6, Failures: 0, Errors: 0, Skipped: 0
[INFO] BUILD SUCCESS
```

The browser's lifecycle now lives in one place, and the steps only describe behavior. Each scenario gets its own new browser, so it doesn't depend on what an earlier scenario left behind, and it can run on its own or in any order.

## Exercise 7 - Sharing a Browser Between Step Classes

As a suite grows, its step definitions are usually split into classes, often one per page. The steps of one scenario can come from several classes, and they all need the same browser. A `static` field would share it, but it would also carry over from one scenario to the next.

Cucumber creates new instances of the step classes for every scenario. With **PicoContainer**, which this project's `pom.xml` already includes, a step class can also ask for shared objects in its constructor. For each scenario, PicoContainer creates one instance of each object that's asked for, and passes that same instance to every class that asks. When the scenario ends, the objects are thrown away, so nothing carries over.

1. In `src/test/java/com/example/shop`, let's create `Browser.java`, the object the classes will share:

   ```java
   package com.example.shop;

   import org.openqa.selenium.WebDriver;
   import org.openqa.selenium.chrome.ChromeDriver;

   public class Browser {

       private WebDriver driver;

       public void start() {
           driver = new ChromeDriver();
       }

       public WebDriver driver() {
           return driver;
       }

       public void quit() {
           driver.quit();
       }
   }
   ```
   *Holds the scenario's driver.*

2. The hooks get a class of their own, `Hooks.java`:

   ```java
   package com.example.shop;

   import io.cucumber.java.After;
   import io.cucumber.java.Before;

   public class Hooks {

       private final Browser browser;

       public Hooks(Browser browser) {
           this.browser = browser;
       }

       @Before
       public void startBrowser() {
           browser.start();
       }

       @After
       public void quitBrowser() {
           browser.quit();
       }
   }
   ```
   *The constructor asks for a `Browser`, and PicoContainer supplies the scenario's one.*

3. The steps for the account page go in `AccountSteps.java`:

   ```java
   package com.example.shop;

   import static org.junit.jupiter.api.Assertions.assertEquals;

   import io.cucumber.java.en.Then;
   import io.cucumber.java.en.When;

   public class AccountSteps {

       private final Browser browser;

       public AccountSteps(Browser browser) {
           this.browser = browser;
       }

       @When("I sign out")
       public void iSignOut() {
           new AccountPage(browser.driver()).signOut();
       }

       @Then("I see my account page")
       public void iSeeMyAccountPage() {
           assertEquals("My account", new AccountPage(browser.driver()).heading());
       }
   }
   ```

4. And the steps for the sign-in page go in `SignInSteps.java`:

   ```java
   package com.example.shop;

   import static org.junit.jupiter.api.Assertions.assertEquals;

   import io.cucumber.java.en.Given;
   import io.cucumber.java.en.Then;
   import io.cucumber.java.en.When;

   public class SignInSteps {

       private final Browser browser;

       public SignInSteps(Browser browser) {
           this.browser = browser;
       }

       @Given("I am on the sign-in page")
       public void iAmOnTheSignInPage() {
           new LoginPage(browser.driver()).open();
       }

       @Given("I have signed in as {string} with password {string}")
       public void iHaveSignedInAsWithPassword(String username, String password) {
           LoginPage login = new LoginPage(browser.driver());
           login.open();
           login.signIn(username, password);
           assertEquals("My account", new AccountPage(browser.driver()).heading());
       }

       @When("I sign in as {string} with password {string}")
       public void iSignInAsWithPassword(String username, String password) {
           new LoginPage(browser.driver()).signIn(username, password);
       }

       @Then("I see the error {string}")
       public void iSeeTheError(String message) {
           assertEquals(message, new LoginPage(browser.driver()).errorMessage());
       }

       @Then("I am back on the sign-in page")
       public void iAmBackOnTheSignInPage() {
           assertEquals("Sign in - Practice Shop", new LoginPage(browser.driver()).title());
       }
   }
   ```
   *The same step definitions as before, now reaching the driver through the shared `Browser`.*

   The `Given I have signed in` step checks that the sign-in worked. A scenario that starts from a signed-in shopper means nothing if the sign-in failed, so the step makes sure its starting state is real.

5. Every step definition now has a new home, so we'll delete `ShopSteps.java`. If we didn't, Cucumber would find two definitions for each step and stop with a `DuplicateStepDefinitionException`.

6. Let's run the tests. Deleting a source file doesn't delete its compiled class from the `target` folder, and Cucumber would still find the old one, so this time we'll start with `clean`:

   ```
   mvn clean test
   ```

**Check:** the output ends with:

```
[INFO] Tests run: 6, Failures: 0, Errors: 0, Skipped: 0
[INFO] BUILD SUCCESS
```

The signing-out scenario now uses steps from both classes, and they work in the same browser because they share the same `Browser`. Each scenario gets a new one, so no scenario can see another's state.

## Exercise 8 - Tags

A **tag** is a label starting with `@`, written on the line above a scenario, an outline or a whole feature. Tags don't change what a scenario does. They let us choose which scenarios to run, with a **tag expression** such as `@smoke`, `not @smoke` or `@smoke and @account`. Tags can also limit a hook to the scenarios that carry a given tag.

We'll mark the two scenarios that cover the most important paths as quick **smoke** checks, worth running first after every change.

1. In `sign_in.feature`, we'll add a tag on the line above `Scenario: Signing in with the correct password`:

   ```gherkin
     @smoke
     Scenario: Signing in with the correct password
   ```

2. And in `account.feature`, above `Scenario: Signing out`:

   ```gherkin
     @smoke
     Scenario: Signing out
   ```

3. The `cucumber.filter.tags` option takes a tag expression. We'll pass it on the command line, so nothing in the project changes. The quotes go around the whole option, which works in every shell, PowerShell included:

   ```
   mvn test "-Dcucumber.filter.tags=@smoke"
   ```

   The output lists only the two smoke scenarios. Maven still counts all six, because Cucumber reports the scenarios the filter left out as skipped.

**Check:** the output ends with:

```
[INFO] Tests run: 6, Failures: 0, Errors: 0, Skipped: 4
[INFO] BUILD SUCCESS
```

Two scenarios ran, and the other four were skipped by the filter. A plain `mvn test` still runs all six. Tags let us run a quick subset, or leave out slow scenarios, without editing any feature file.

## Exercise 9 - Reports

The console output is for whoever runs the tests. Other people need the results too, in a form they can open later. Cucumber writes reports through **plugins**, which we list in the runner class. The **HTML report** is a page anyone can read: a feature, its scenarios, and the result of every step. The **XML report** uses the JUnit XML format, which build servers read to show test results and track failures over time. Producing both from one run serves both audiences.

1. Let's open `RunCucumberTest.java`. Its annotations are the run's settings: `@SelectPackages("features")` chooses the feature files, the `GLUE_PROPERTY_NAME` parameter tells Cucumber which package holds the step definitions, and `PLUGIN_PROPERTY_NAME` lists the plugins. So far, that's only `pretty`, which prints the scenarios to the console. We'll replace the plugin line with:

   ```java
   @ConfigurationParameter(key = PLUGIN_PROPERTY_NAME,
           value = "pretty, html:target/cucumber-report.html, junit:target/cucumber-report.xml")
   ```
   *Each plugin is a name, then a colon and the file it writes to.*

2. To see what a report shows for a failure, we'll make a scenario fail early. In `account.feature`, we'll change the password in the `Given` step to `wrong`:

   ```gherkin
       Given I have signed in as "tester" with password "wrong"
   ```

3. Let's run the tests:

   ```
   mvn test
   ```

   The run ends with:

   ```
   [ERROR] Failures: 
   [ERROR]   RunCucumberTest.Signing out expected: <My account> but was: <Sign in>
   [ERROR] Tests run: 6, Failures: 1, Errors: 0, Skipped: 0
   ```

4. Let's open `target/cucumber-report.html` in Chrome. The top shows that 5 of 6 scenarios passed, with filters for passed and failed scenarios. The failing feature is expanded. Under **Scenario: Signing out**, its `Given` step is marked as failed, with the error below it, and its `When` and `Then` steps are marked as skipped.

   Each step result tells us something different. A **failed** step is where something went wrong. A **skipped** step didn't run, because an earlier step failed, so it tells us nothing about that behavior either way. An **undefined** step has no step definition yet. Here, the failure is in getting to the starting point, not in signing out, and the report makes that clear without reading any code.

5. Let's open `target/cucumber-report.xml` as well. It holds the same results in a form for tools. The failing scenario's entry starts with:

   ```xml
   <testcase classname="Account" name="Signing out" time="1.471">
   <failure type="org.opentest4j.AssertionFailedError" message="expected: &lt;My account&gt; but was: &lt;Sign in&gt;">
   ```

   And further down, it lists each step's result:

   ```
   Given I have signed in as "tester" with password "wrong"....................failed
   When I sign out.............................................................skipped
   Then I am back on the sign-in page..........................................skipped
   ```

   The time on our run will differ.

6. We'll change the password back to `secret123`, and run the tests once more:

   ```
   mvn test
   ```

**Check:** the output ends with:

```
[INFO] Tests run: 6, Failures: 0, Errors: 0, Skipped: 0
[INFO] BUILD SUCCESS
```

Every run now leaves an HTML report for people and an XML report for tools, both written in the feature files' own language: features, scenarios and steps.

## Summary

We moved the browser's lifecycle into hooks, so every scenario starts with a new browser and quits it even when a step fails. We split the step definitions into a class per page, sharing the browser through an object that PicoContainer creates for each scenario, so the steps share state within a scenario and nothing leaks into the next. We tagged smoke scenarios and ran just those with a tag expression. And we configured the runner class to write HTML and XML reports, and read a failing scenario's step results: a failed step where the problem was, and skipped steps after it.
