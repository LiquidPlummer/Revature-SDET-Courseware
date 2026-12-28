# Element Interaction and Waits

## Setup

| Software | Required Version |
|---|---|
| Java (JDK) | 21 or later |
| Maven | 3.9.0 or later |
| Google Chrome | Current stable release |
| Selenium | 4.55.0 (downloaded by Maven) |
| JUnit | 5.14.5 (downloaded by Maven) |

The project contains **practice pages** for a small shop, in the `pages` folder. They're provided, and we don't edit them. Our tests go in `src/test/java/com/example/shop`:

```
pages/
    order.html            an order form, with an Account menu at the top
    history.html          the page the Account menu leads to
    delivery.html         a delivery page that's slow to update
src/test/java/com/example/shop/
    OrderFormTest.java    opens order.html; we write its tests
    DeliveryTest.java     opens delivery.html; we write its tests
```

Both test classes are set up already. Before each test, `setUp` starts Chrome and opens the class's page, and after each test, `tearDown` quits the browser, even when the test fails. Selenium Manager, which is built into Selenium, supplies the driver for the installed version of Chrome, so there's nothing to install by hand.

Let's open `pages/order.html` in Chrome to see what we'll be testing. Holding the pointer over **Account** opens a small menu. The form takes a name, a quantity, a delivery option, gift wrapping and a colour, and **Place order** shows a summary below it.

Then we'll build the project and run its tests from the project folder:

```
mvn test
```

The first run downloads Selenium, JUnit and the Maven plugins, so it takes a little longer. The output should end with:

```
[INFO] Tests run: 0, Failures: 0, Errors: 0, Skipped: 0
[INFO] BUILD SUCCESS
```

There are no tests yet. If we see that, the setup works and we're ready for exercise 6.

## Primer

Finding an element is only the start. A UI test then has to use it the way a person would, and it has to wait for the page when the page is slower than the test. In this lab we'll practice:

- the basic **interaction methods**: typing, clearing, clicking and reading text, plus choosing from a **select element**
- choosing from a **custom dropdown** that's built from ordinary page elements
- using the **Actions API** to hover over an element
- **synchronization**: making a test wait for the page, first with an **implicit wait**, then with an **explicit wait** for a specific **condition**

## Exercise 6 - Filling In a Form

The basic interaction methods cover most of what a user does with a form. `sendKeys` types into a field, `clear` empties it, and `click` clicks a button, link or checkbox. A `<select>` element is a dropdown built into the browser, and Selenium's `Select` class chooses its options by their visible text, their value or their position.

1. Let's open `OrderFormTest.java` and add the imports. `assertEquals` goes below the `package` line:

   ```java
   import static org.junit.jupiter.api.Assertions.assertEquals;
   ```

   `Test` goes below the `BeforeEach` import:

   ```java
   import org.junit.jupiter.api.Test;
   ```

   `By` goes above the `WebDriver` import, `WebElement` below it:

   ```java
   import org.openqa.selenium.By;
   ```
   ```java
   import org.openqa.selenium.WebElement;
   ```

   And `Select` goes below the `ChromeDriver` import:

   ```java
   import org.openqa.selenium.support.ui.Select;
   ```
   *JUnit's test annotation and assertion, Selenium's locators and elements, and its support for select elements.*

2. Now we'll add a test at the end of the class that fills in the form and places the order. We'll start with the name:

   ```java
   @Test
   void orderSummaryShowsTheChoices() {
       driver.findElement(By.id("name")).sendKeys("Sam");
   }
   ```
   *Types `Sam` into the empty name field.*

3. The quantity field already holds `1`, and `sendKeys` adds to what's there, so typing `3` would leave `13`. Below the line we just added, we'll clear the field first:

   ```java
   WebElement quantity = driver.findElement(By.id("quantity"));
   quantity.clear();
   quantity.sendKeys("3");
   ```
   *We keep the element in a variable, since we use it twice.*

4. Below that, we'll choose Express delivery, tick the gift wrap box and place the order:

   ```java
   Select delivery = new Select(driver.findElement(By.id("delivery")));
   delivery.selectByVisibleText("Express");

   driver.findElement(By.id("gift")).click();
   driver.findElement(By.id("place-order")).click();
   ```
   *`Select` wraps the `<select>` element and picks the option that reads `Express`. A click on a checkbox ticks it.*

5. Finally, at the end of the test, we'll check the summary the page shows:

   ```java
   assertEquals("Order placed for Sam: 3 chairs, Express delivery, gift wrapped.",
           driver.findElement(By.id("summary")).getText());
   ```

6. Let's run the tests:

   ```
   mvn test
   ```

   A Chrome window opens, fills in the form and closes.

**Check:** the output ends with:

```
[INFO] Tests run: 1, Failures: 0, Errors: 0, Skipped: 0
[INFO] BUILD SUCCESS
```

The test filled in the form the way a user would, and the summary confirms the page received every choice.

## Exercise 7 - Choosing from a Custom Dropdown

Many web apps don't use `<select>` for their dropdowns. They build their own from ordinary elements, such as a button that opens a list, so they can style it freely. The colour picker on the order form is one of these. `Select` only works on a real `<select>` element and throws an exception for anything else, so a custom dropdown is used the way a person uses it: click to open it, then click an option.

1. Let's add a test at the end of `OrderFormTest`:

   ```java
   @Test
   void colourChosenFromCustomDropdown() {
       driver.findElement(By.id("colour")).click();
       driver.findElement(By.cssSelector("#colour-options li[data-value='oak']")).click();

       assertEquals("Oak", driver.findElement(By.id("colour")).getText());
   }
   ```
   *The first click opens the list. The second clicks the option whose `data-value` attribute is `oak`. After the choice, the button shows the colour.*

2. Let's run the tests:

   ```
   mvn test
   ```

**Check:** the output ends with:

```
[INFO] Tests run: 2, Failures: 0, Errors: 0, Skipped: 0
[INFO] BUILD SUCCESS
```

The options were hidden until the first click opened the list, just as they are for a user, and the test chose one with two ordinary clicks.

## Exercise 8 - Hovering with the Actions API

Some behavior needs more than a click or typed text, such as hovering, dragging and dropping, a right-click, or holding a key while clicking. The **Actions API** builds these from individual pointer and keyboard steps. The Account menu is an example: its links only appear while the pointer is over it. Until then they're hidden, and Selenium can't find a hidden link by its text, let alone click it.

1. We'll add the `Actions` import below the `ChromeDriver` import:

   ```java
   import org.openqa.selenium.interactions.Actions;
   ```

2. Then a test at the end of `OrderFormTest`:

   ```java
   @Test
   void orderHistoryOpenedFromHoverMenu() {
       WebElement menu = driver.findElement(By.id("account-menu"));
       new Actions(driver).moveToElement(menu).perform();

       driver.findElement(By.linkText("Order history")).click();

       assertEquals("Order history - Practice Shop", driver.getTitle());
   }
   ```
   *`moveToElement` moves the pointer over the menu, and `perform` carries out the steps. `By.linkText` finds a link by the text it shows. Clicking it opens the order history page.*

3. Let's run the tests:

   ```
   mvn test
   ```

**Check:** the output ends with:

```
[INFO] Tests run: 3, Failures: 0, Errors: 0, Skipped: 0
[INFO] BUILD SUCCESS
```

The hover opened the menu, the click followed its link, and the title confirms we reached the right page.

## Exercise 9 - Implicit Waits

A test runs much faster than a page changes. When a click starts work that takes time, such as a request to a server, the test's next command runs straight away, often before the page has updated. That's true even after the page has finished loading: the page is still changing in response to what the test did. Making the test wait for the page is called **synchronization**.

On `delivery.html`, **Check delivery date** shows the delivery date two seconds after it's clicked, as if the date came from a slow server.

1. Let's open `DeliveryTest.java` and add the imports. `assertEquals` goes below the `package` line:

   ```java
   import static org.junit.jupiter.api.Assertions.assertEquals;
   ```

   `Test` goes below the `BeforeEach` import, `By` above the `WebDriver` import, and `WebElement` below it:

   ```java
   import org.junit.jupiter.api.Test;
   ```
   ```java
   import org.openqa.selenium.By;
   ```
   ```java
   import org.openqa.selenium.WebElement;
   ```

2. We'll add a test at the end of the class that checks the date and reads it:

   ```java
   @Test
   void estimateAppearsAfterCheck() {
       driver.findElement(By.id("check")).click();

       WebElement estimate = driver.findElement(By.id("estimate"));
       assertEquals("Arrives in 3 days", estimate.getText());
   }
   ```

3. Let's run the tests:

   ```
   mvn test
   ```

   The new test fails straight away. The output starts with:

   ```
   [ERROR] Errors: 
   [ERROR]   DeliveryTest.estimateAppearsAfterCheck:34 » NoSuchElement no such element: Unable to locate element: {"method":"css selector","selector":"#estimate"}
   ```

   The test looked for the date the instant after the click, two seconds before the page added it.

4. An **implicit wait** tells the driver to keep looking for a while before it gives up on a search. It's a setting for the whole session, so it applies to every search the test makes. We'll add the `Duration` import below `java.nio.file.Path`:

   ```java
   import java.time.Duration;
   ```

5. In `setUp`, below the line that creates the driver, we'll set the implicit wait:

   ```java
   driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(5));
   ```
   *Every search now keeps trying for up to five seconds. A search that succeeds sooner returns as soon as it does.*

6. And run the tests again:

   ```
   mvn test
   ```

**Check:** the output ends with:

```
[INFO] Tests run: 4, Failures: 0, Errors: 0, Skipped: 0
[INFO] BUILD SUCCESS
```

The total includes the three tests in `OrderFormTest`. The new test takes about two seconds longer than before, because the search waited until the date arrived.

## Exercise 10 - Explicit Waits

An implicit wait only waits for an element to *exist*. Often an element exists before it's ready. The **Confirm delivery** button is already on the page when it opens, but it stays disabled until the delivery date arrives. An element that's disabled, hidden or covered by another element can be found but can't be used. A click on a disabled button does nothing at all, so the test carries on as if the click had worked.

An **explicit wait** waits for a specific **condition**, such as an element being visible or clickable, and only at the point in the test where we ask for it.

1. Let's add a test at the end of `DeliveryTest` that confirms the delivery:

   ```java
   @Test
   void deliveryCanBeConfirmed() {
       driver.findElement(By.id("check")).click();

       driver.findElement(By.id("confirm")).click();

       assertEquals("Delivery confirmed", driver.findElement(By.id("status")).getText());
   }
   ```

2. Let's run the tests:

   ```
   mvn test
   ```

   The implicit wait is still set, but the new test fails:

   ```
   [ERROR] Failures: 
   [ERROR]   DeliveryTest.deliveryCanBeConfirmed:46 expected: <Delivery confirmed> but was: <>
   ```

   The button was found at once, since it was already on the page, and the click landed while it was still disabled. Nothing happened, so the status stayed empty.

3. We'll switch to explicit waits. Mixing implicit and explicit waits can make wait times unpredictable, so first we'll remove the `implicitlyWait` line from `setUp`.

4. We'll add two imports below the `ChromeDriver` import:

   ```java
   import org.openqa.selenium.support.ui.ExpectedConditions;
   import org.openqa.selenium.support.ui.WebDriverWait;
   ```
   *`WebDriverWait` does the waiting, and `ExpectedConditions` provides ready-made conditions to wait for.*

5. Below the `driver` field, we'll add a field for the wait:

   ```java
   private WebDriverWait wait;
   ```

6. And in `setUp`, below the line that creates the driver, we'll create it:

   ```java
   wait = new WebDriverWait(driver, Duration.ofSeconds(5));
   ```
   *A wait that gives up after five seconds. It does nothing until a test calls it.*

7. In `deliveryCanBeConfirmed`, we'll replace the line that clicks the confirm button with one that waits until it can be clicked:

   ```java
   wait.until(ExpectedConditions.elementToBeClickable(By.id("confirm"))).click();
   ```
   *`elementToBeClickable` is met when the element is visible and enabled. `until` returns the element, so we click it straight away.*

8. Without the implicit wait, `estimateAppearsAfterCheck` needs an explicit wait too. We'll replace its `findElement` line with:

   ```java
   WebElement estimate = wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("estimate")));
   ```
   *Waits until the date is on the page and visible, then returns it.*

9. Let's run the tests:

   ```
   mvn test
   ```

**Check:** the output ends with:

```
[INFO] Tests run: 5, Failures: 0, Errors: 0, Skipped: 0
[INFO] BUILD SUCCESS
```

Each wait now names the condition the test needs before it continues: the date to be visible, and the button to be clickable. The implicit wait could only wait for elements to exist, which wasn't enough for the button.

## Summary

We used elements the way a user would: typing into fields, clearing one first, ticking a checkbox, choosing from a select element, and clicking a button. We chose from a custom dropdown with two clicks, since `Select` only works on real select elements, and used the Actions API to hover over a menu that only opens under the pointer. Then we synchronized tests with a slow page. An implicit wait let searches wait for a late element, but only an explicit wait for a condition could wait for a button to become clickable.
