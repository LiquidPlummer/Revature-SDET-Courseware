# Page Object Model

## Setup

| Software | Required Version |
|---|---|
| Java (JDK) | 21 or later |
| Maven | 3.9.0 or later |
| Google Chrome | Current stable release |
| Selenium | 4.55.0 (downloaded by Maven) |
| JUnit | 5.14.5 (downloaded by Maven) |

The project contains **practice pages** for a small shop's sign-in, in the `pages` folder. They're provided, and we don't edit them. The tests in `src/test/java/com/example/shop` are provided too, and we'll restructure them:

```
pages/
    login.html          the sign-in page
    account.html        the page a successful sign-in leads to
src/test/java/com/example/shop/
    LoginTest.java      three working tests that use locators directly
```

Before each test, `setUp` starts Chrome and opens the sign-in page, and after each test, `tearDown` quits the browser, even when the test fails. Selenium Manager, which is built into Selenium, supplies the driver for the installed version of Chrome, so there's nothing to install by hand.

Let's open `pages/login.html` in Chrome to see what we'll be testing. The username `tester` with the password `secret123` signs in and opens the account page, which has a **Sign out** link. Any other username or password shows an error.

Then we'll build the project and run its tests from the project folder:

```
mvn test
```

The first run downloads Selenium, JUnit and the Maven plugins, so it takes a little longer. The output should end with:

```
[INFO] Tests run: 3, Failures: 0, Errors: 0, Skipped: 0
[INFO] BUILD SUCCESS
```

If we see that, the setup works and we're ready for exercise 15.

## Primer

Let's look at `LoginTest.java`. Each of its three tests finds the username field, the password field and the **Sign in** button for itself, so the same three locators appear three times each. If the sign-in page changed, for example if the button's id were renamed, every one of those tests would break, and each would need the same fix. In a real suite, with dozens of tests passing through the same page, that's dozens of fixes.

The **Page Object Model** solves this. A **page object** is a class that represents one page. It holds the page's locators and offers methods for what a user can do there, such as `logInAs`. Tests call those methods instead of finding elements themselves. In this lab we'll practice:

- moving a page's **locators and actions** into a page object
- keeping the **assertions** in the tests, so page objects describe the page and tests decide what's correct
- writing **methods that return page objects**, so an action that leads to another page hands back that page's object

## Exercise 15 - Page Objects

We'll create a page object for each of the two pages, moving the tests over to them one at a time. The tests keep passing at every step.

A page object only reports what's on the page. It doesn't decide whether that's right. An `errorMessage()` method returns the error's text, and the test checks it. Keeping assertions out of page objects lets every test reuse the same methods, whatever it expects to see.

1. In `src/test/java/com/example/shop`, let's create `LoginPage.java`:

   ```java
   package com.example.shop;

   import org.openqa.selenium.By;
   import org.openqa.selenium.WebDriver;

   public class LoginPage {

       private final WebDriver driver;

       private final By username = By.id("username");
       private final By password = By.id("password");
       private final By signIn = By.id("sign-in");
       private final By error = By.id("error");

       public LoginPage(WebDriver driver) {
           this.driver = driver;
       }
   }
   ```
   *The page object uses the test's driver, and keeps each locator in one place.*

2. Inside the class, below the constructor, we'll add the action of signing in, plus a method that reads the error message:

   ```java
   public LoginPage logInExpectingError(String user, String pass) {
       submit(user, pass);
       return this;
   }

   public String errorMessage() {
       return driver.findElement(error).getText();
   }

   private void submit(String user, String pass) {
       driver.findElement(username).sendKeys(user);
       driver.findElement(password).sendKeys(pass);
       driver.findElement(signIn).click();
   }
   ```
   *A failed sign-in leaves us on the same page, so `logInExpectingError` returns this page object. The steps of filling in the form are private: tests ask to sign in, without knowing how it's done.*

3. In `LoginTest.java`, we'll replace the body of `wrongPasswordShowsAnError` with:

   ```java
   LoginPage login = new LoginPage(driver).logInExpectingError("tester", "wrong");

   assertEquals("Wrong username or password.", login.errorMessage());
   ```
   *The test now says what it does and what it expects, with no locators in sight.*

4. Let's run the tests:

   ```
   mvn test
   ```

   All three still pass. Next comes the account page.

5. We'll create `AccountPage.java` in the same folder:

   ```java
   package com.example.shop;

   import org.openqa.selenium.By;
   import org.openqa.selenium.WebDriver;

   public class AccountPage {

       private final WebDriver driver;

       private final By heading = By.tagName("h1");

       public AccountPage(WebDriver driver) {
           this.driver = driver;
       }

       public String heading() {
           return driver.findElement(heading).getText();
       }
   }
   ```

6. A successful sign-in leads to the account page, so its method returns an `AccountPage`. In `LoginPage`, we'll add this method above `logInExpectingError`:

   ```java
   public AccountPage logInAs(String user, String pass) {
       submit(user, pass);
       return new AccountPage(driver);
   }
   ```
   *The return type shows where the action leads. Both sign-in methods share the private `submit` steps, so the form is still handled in one place.*

7. In `LoginTest.java`, we'll replace the body of `validLoginOpensTheAccountPage` with:

   ```java
   AccountPage account = new LoginPage(driver).logInAs("tester", "secret123");

   assertEquals("My account", account.heading());
   ```

8. Let's run the tests again:

   ```
   mvn test
   ```

   All three still pass. The last test signs out, which leads back to the sign-in page.

9. In `AccountPage`, we'll add a locator for the link below the `heading` locator:

   ```java
   private final By signOut = By.linkText("Sign out");
   ```

   And a method below `heading()`:

   ```java
   public LoginPage signOut() {
       driver.findElement(signOut).click();
       return new LoginPage(driver);
   }
   ```
   *Signing out leads to the sign-in page, so the method returns a `LoginPage`.*

10. The test checks the sign-in page's title, so `LoginPage` needs a method that reads it. We'll add it below `errorMessage()`:

    ```java
    public String title() {
        return driver.getTitle();
    }
    ```

11. In `LoginTest.java`, we'll replace the body of `signOutReturnsToTheLoginPage` with:

    ```java
    LoginPage login = new LoginPage(driver).logInAs("tester", "secret123").signOut();

    assertEquals("Sign in - Practice Shop", login.title());
    ```
    *Each method returns the page we're on next, so the steps chain together like the path a user takes.*

12. `LoginTest` no longer uses locators, so we'll remove its `import org.openqa.selenium.By;` line, and run the tests:

    ```
    mvn test
    ```

**Check:** the output ends with:

```
[INFO] Tests run: 3, Failures: 0, Errors: 0, Skipped: 0
[INFO] BUILD SUCCESS
```

The tests check the same things as before, but they no longer know how the pages are built. Each locator now appears exactly once, in its page object, so if the Sign in button's id changed, the fix would be one line in `LoginPage`, where before it was three tests. The tests read as what a user does and what they should see, and the return types show how the pages connect.

## Summary

We restructured working tests around the Page Object Model. Each page object holds its page's locators and offers methods for what a user does there, and the tests call those methods and keep the assertions. Methods that lead to another page return that page's object, which lets a test follow a user's path from page to page. A change to a page now means a change to one class, however many tests pass through it.
