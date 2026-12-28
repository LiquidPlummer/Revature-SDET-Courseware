# Alerts, Windows, Frames and Screenshots

## Setup

| Software | Required Version |
|---|---|
| Java (JDK) | 21 or later |
| Maven | 3.9.0 or later |
| Google Chrome | Current stable release |
| Selenium | 4.55.0 (downloaded by Maven) |
| JUnit | 5.14.5 (downloaded by Maven) |

The project contains **practice pages** for a small shop's account page, in the `pages` folder. They're provided, and we don't edit them. Our tests go in `src/test/java/com/example/shop`:

```
pages/
    account.html        the account page
    terms.html          opened in a new window from the account page
    support.html        a support chat, shown inside the account page
src/test/java/com/example/shop/
    AccountTest.java    opens account.html; we write its tests
```

`AccountTest` is set up already. Before each test, `setUp` starts Chrome and opens the account page, and after each test, `tearDown` quits the browser, even when the test fails. Selenium Manager, which is built into Selenium, supplies the driver for the installed version of Chrome, so there's nothing to install by hand.

Let's open `pages/account.html` in Chrome to see what we'll be testing. **Save changes** shows an alert, **Terms of service** opens in a new window, and the support chat at the bottom is a separate page shown inside a frame.

Then we'll build the project and run its tests from the project folder:

```
mvn test
```

The first run downloads Selenium, JUnit and the Maven plugins, so it takes a little longer. The output should end with:

```
[INFO] Tests run: 0, Failures: 0, Errors: 0, Skipped: 0
[INFO] BUILD SUCCESS
```

There are no tests yet. If we see that, the setup works and we're ready for exercise 11.

## Primer

The driver sends its commands to one place at a time: the page in the current window. A browser alert, a second window and a page inside a frame are each somewhere else, so a test has to **switch** the driver to them before it can work with them, and **switch back** afterward. In this lab we'll practice:

- reading and accepting a **browser alert**
- moving between **windows**, and returning to the original one
- working inside a **frame**
- saving a **screenshot** whenever a test fails

## Exercise 11 - Browser Alerts

A **browser alert** is a message box shown by the browser itself, not part of the page. While it's open, the page can't be used, and the test can't carry on until it handles the alert. The driver reaches it with `switchTo().alert()`.

1. Let's open `AccountTest.java` and add the imports. `assertEquals` goes below the `package` line:

   ```java
   import static org.junit.jupiter.api.Assertions.assertEquals;
   ```

   `Test` goes below the `BeforeEach` import:

   ```java
   import org.junit.jupiter.api.Test;
   ```

   And `Alert` and `By` go above the `WebDriver` import:

   ```java
   import org.openqa.selenium.Alert;
   import org.openqa.selenium.By;
   ```

2. Now a test at the end of the class:

   ```java
   @Test
   void saveShowsAnAlert() {
       driver.findElement(By.id("save")).click();

       Alert alert = driver.switchTo().alert();
       assertEquals("Your changes have been saved.", alert.getText());
       alert.accept();

       assertEquals("Saved", driver.findElement(By.id("status")).getText());
   }
   ```
   *`switchTo().alert()` returns the open alert. `getText` reads its message, and `accept` clicks its **OK** button. Once the alert is closed, the page shows its status message.*

   The page only shows **Saved** once the alert is closed, so the last check also confirms the alert was handled.

3. Let's run the tests:

   ```
   mvn test
   ```

**Check:** the output ends with:

```
[INFO] Tests run: 1, Failures: 0, Errors: 0, Skipped: 0
[INFO] BUILD SUCCESS
```

The test read the alert's message and closed it. Some pages show their own message boxes, built from ordinary page elements. Those are part of the page, so a test finds and clicks them like any other element.

## Exercise 12 - Windows

Every window or tab has a **window handle**, a unique id the driver uses to tell them apart. When a link opens a new window, the driver doesn't follow it: commands keep going to the original window until the test switches. So the test keeps the original's handle, switches to the new one, and switches back when it's done.

1. We'll add the imports. `Duration` goes below `java.nio.file.Path`:

   ```java
   import java.time.Duration;
   ```

   And `ExpectedConditions` and `WebDriverWait` go below the `ChromeDriver` import:

   ```java
   import org.openqa.selenium.support.ui.ExpectedConditions;
   import org.openqa.selenium.support.ui.WebDriverWait;
   ```
   *Used to wait for the new window to open.*

2. Let's add a test at the end of the class that opens the terms and checks the title:

   ```java
   @Test
   void termsOpenInANewWindow() {
       String original = driver.getWindowHandle();
       driver.findElement(By.linkText("Terms of service")).click();
       new WebDriverWait(driver, Duration.ofSeconds(5)).until(ExpectedConditions.numberOfWindowsToBe(2));

       assertEquals("Terms - Practice Shop", driver.getTitle());
   }
   ```
   *`getWindowHandle` returns the current window's handle, which we'll need to come back. `By.linkText` finds a link by the text it shows. The browser opens the new window in its own time, so the wait holds the test until there are two windows.*

3. Let's run the tests:

   ```
   mvn test
   ```

   The new test fails:

   ```
   [ERROR] Failures: 
   [ERROR]   AccountTest.termsOpenInANewWindow:50 expected: <Terms - Practice Shop> but was: <Account - Practice Shop>
   ```

   The terms page is open in the new window, but the driver is still working with the account page.

4. We'll switch to the new window. Between the wait and the `assertEquals` line, let's add:

   ```java
   for (String handle : driver.getWindowHandles()) {
       if (!handle.equals(original)) {
           driver.switchTo().window(handle);
       }
   }
   ```
   *`getWindowHandles` returns the handles of every open window. The one that isn't the original is the new window.*

5. At the end of the test, after the `assertEquals` line, we'll close the new window and switch back:

   ```java
   driver.close();
   driver.switchTo().window(original);
   assertEquals("Account - Practice Shop", driver.getTitle());
   ```
   *`close` closes only the current window, unlike `quit`, which ends the whole session. The driver doesn't move to another window by itself, so without the switch, the next command would fail with a `NoSuchWindowException`.*

6. Let's run the tests again:

   ```
   mvn test
   ```

**Check:** the output ends with:

```
[INFO] Tests run: 2, Failures: 0, Errors: 0, Skipped: 0
[INFO] BUILD SUCCESS
```

The test checked the new window and returned to where it started. Keeping the original handle is what makes the way back possible.

## Exercise 13 - Frames

A **frame** (an `<iframe>` element) shows one page inside another. The support chat is a separate page, `support.html`, shown in a frame on the account page. The elements inside a frame belong to that inner page, so the driver can't find them until it switches into the frame.

1. Let's add a test at the end of the class:

   ```java
   @Test
   void questionSentFromSupportFrame() {
       driver.switchTo().frame("support");
       driver.findElement(By.id("question")).sendKeys("Where is my order?");
       driver.findElement(By.id("send")).click();
       assertEquals("We received your question: Where is my order?",
               driver.findElement(By.id("reply")).getText());
   }
   ```
   *`switchTo().frame` takes the frame's `id` or `name`. From then on, every search looks inside the support page.*

2. After its work in the frame, the test switches back to the main page. At the end of the test, we'll add:

   ```java
   driver.switchTo().defaultContent();
   assertEquals("Account", driver.findElement(By.tagName("h1")).getText());
   ```
   *`defaultContent` returns the driver to the main page. `By.tagName` finds an element by its tag.*

   The support page has its own `<h1>`, reading **Support chat**. Without the switch back, this search would find that one instead.

3. Let's run the tests:

   ```
   mvn test
   ```

**Check:** the output ends with:

```
[INFO] Tests run: 3, Failures: 0, Errors: 0, Skipped: 0
[INFO] BUILD SUCCESS
```

The test worked inside the frame and returned to the main page. Switching into and out of a frame works like switching windows: the driver stays where it was sent until it's sent somewhere else.

## Exercise 14 - Screenshots on Failure

When a UI test fails, the error message says what didn't match, but not what the page looked like at the time. A **screenshot** taken at the moment of failure shows that. It can't show what happened before the failure, though, or anything that isn't visible on the screen.

We'll have every test in the class take a screenshot when it fails. JUnit **extensions** are code that JUnit calls at set points in each test's life. An `AfterTestExecutionCallback` is called right after a test runs and before the `@AfterEach` methods, so the browser is still open, and it can tell whether the test failed.

1. We'll add the imports. `Files` goes above `java.nio.file.Path`:

   ```java
   import java.nio.file.Files;
   ```

   `AfterTestExecutionCallback` and `RegisterExtension` go below the `Test` import:

   ```java
   import org.junit.jupiter.api.extension.AfterTestExecutionCallback;
   import org.junit.jupiter.api.extension.RegisterExtension;
   ```

   And `OutputType` and `TakesScreenshot` go below the `By` import:

   ```java
   import org.openqa.selenium.OutputType;
   import org.openqa.selenium.TakesScreenshot;
   ```

2. Below the `driver` field, we'll add the extension:

   ```java
   @RegisterExtension
   AfterTestExecutionCallback screenshotOnFailure = context -> {
       if (context.getExecutionException().isPresent()) {
           Path file = Path.of("target", "screenshots", context.getRequiredTestMethod().getName() + ".png");
           Files.createDirectories(file.getParent());
           Files.write(file, ((TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES));
       }
   };
   ```
   *`@RegisterExtension` tells JUnit to call this after every test in the class. `getExecutionException` holds the reason a test failed, and is empty when it passed. `getScreenshotAs` captures the browser window, and we save it under the test's name.*

   JUnit requires a field marked `@RegisterExtension` not to be `private`.

3. To see it work, we'll make a test fail. In `questionSentFromSupportFrame`, we'll change the expected reply to end with `parcel?` instead of `order?`:

   ```java
   assertEquals("We received your question: Where is my parcel?",
   ```

4. Let's run the tests:

   ```
   mvn test
   ```

   The test fails:

   ```
   [ERROR] Failures: 
   [ERROR]   AccountTest.questionSentFromSupportFrame:81 expected: <We received your question: Where is my parcel?> but was: <We received your question: Where is my order?>
   ```

5. Let's open `target/screenshots/questionSentFromSupportFrame.png`. It shows the account page at the moment of the failure, with **Where is my order?** in the chat box and the reply below it.

6. We'll change the expected reply back to `order?`, and run the tests once more:

   ```
   mvn test
   ```

**Check:** the output ends with:

```
[INFO] Tests run: 3, Failures: 0, Errors: 0, Skipped: 0
[INFO] BUILD SUCCESS
```

Every test in the class now leaves a screenshot when it fails, and passing tests leave none. A screenshot from an earlier failure stays in the folder until it's replaced or `mvn clean` removes the `target` folder.

## Summary

We switched the driver to wherever the work was: to a browser alert to read and accept it, to a new window and back again, and into a frame and back to the main page. Each switch lasts until the test switches somewhere else, which is why a test has to switch back when it's done. We also added a JUnit extension that saves a screenshot whenever a test fails, showing the page as it was at the failure.
