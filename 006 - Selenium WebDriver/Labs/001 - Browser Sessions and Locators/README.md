# Browser Sessions and Locators

## Setup

| Software | Required Version |
|---|---|
| Java (JDK) | 21 or later |
| Maven | 3.9.0 or later |
| Google Chrome | Current stable release |
| Selenium | 4.55.0 (downloaded by Maven) |
| JUnit | 5.14.5 (downloaded by Maven) |

The project contains a **practice page** for a small shop's catalog, in the `pages` folder. It's provided, and we don't edit it. Our tests go in `src/test/java/com/example/shop`:

```
pages/
    catalog.html        provided, not edited
src/test/java/com/example/shop/
    CatalogTest.java    empty; we write its tests
```

Let's open `pages/catalog.html` in Chrome to see what we'll be testing: a search box, a table of four products with an **Add to cart** button on each row, and a newsletter box at the bottom. The Desk Lamp is out of stock, so its button is disabled.

Then we'll build the project and run its tests from the project folder:

```
mvn test
```

The first run downloads Selenium, JUnit and the Maven plugins, so it takes a little longer. The output should end with:

```
[INFO] Tests run: 0, Failures: 0, Errors: 0, Skipped: 0
[INFO] BUILD SUCCESS
```

There are no tests yet. If we see that, the setup works and we're ready for exercise 1.

## Primer

**Selenium WebDriver** is a library for controlling a real browser from code. A test asks WebDriver to open a page, find elements and interact with them, and WebDriver passes each command to a **driver**: a small program, such as ChromeDriver, that controls one browser. Each browser version needs a matching driver. **Selenium Manager**, which is built into Selenium, finds or downloads the right one when a test starts the browser, so there's nothing to install by hand. In this lab we'll practice:

- starting a browser, **opening a page**, and **ending the session** when each test is done
- running tests **headless**, without a visible window, by setting a **browser option**
- **locating elements** by id, by name and with **CSS selectors**
- **finding one or many elements**, and checking that an element is absent
- locating elements with **XPath** by their text, by their relationship to another element, and by part of a value

## Exercise 1 - Starting and Ending a Browser Session

Every Selenium test follows the same lifecycle: start a browser, open a page, check something, and end the session. Ending the session with `quit()` closes the browser and stops its driver. If a test skipped it, every run would leave browsers and drivers running in the background. We'll put it in an `@AfterEach` method, which JUnit runs after every test, including tests that fail.

1. Let's open `CatalogTest.java` and add the imports below the `package` line:

   ```java
   import static org.junit.jupiter.api.Assertions.assertEquals;

   import java.nio.file.Path;

   import org.junit.jupiter.api.AfterEach;
   import org.junit.jupiter.api.BeforeEach;
   import org.junit.jupiter.api.Test;
   import org.openqa.selenium.WebDriver;
   import org.openqa.selenium.chrome.ChromeDriver;
   ```
   *JUnit's annotations and assertions, plus Selenium's `WebDriver` interface and its Chrome implementation.*

2. Inside the class, we'll add a field for the driver and a setup method that starts Chrome and opens the catalog:

   ```java
   private WebDriver driver;

   @BeforeEach
   void setUp() {
       driver = new ChromeDriver();
       driver.get(Path.of("pages/catalog.html").toUri().toString());
   }
   ```
   *`new ChromeDriver()` starts a browser session, with Selenium Manager supplying the driver. `get` opens a page by its address, here the `file:` address of the practice page.*

   We build the address from the file's path because the page is opened from disk rather than from a web server. The path is relative to the project folder, where we run Maven.

3. Below `setUp`, we'll add the teardown:

   ```java
   @AfterEach
   void tearDown() {
       driver.quit();
   }
   ```
   *Ends the session after every test, closing the browser.*

4. And our first test, at the end of the class:

   ```java
   @Test
   void catalogPageHasTheRightTitle() {
       assertEquals("Catalog - Practice Shop", driver.getTitle());
   }
   ```
   *The title is the text in the page's `<title>` element, shown on the browser tab.*

5. Let's run the tests:

   ```
   mvn test
   ```

   A Chrome window opens, shows the catalog for a moment, and closes. The first run takes a little longer while Selenium Manager downloads the driver.

6. To see the teardown at work when a test fails, we'll change the expected title to `"Catalog"` for a moment and run the tests again. The run ends with:

   ```
   [ERROR] Failures: 
   [ERROR]   CatalogTest.catalogPageHasTheRightTitle:30 expected: <Catalog> but was: <Catalog - Practice Shop>
   [INFO] 
   [ERROR] Tests run: 1, Failures: 1, Errors: 0, Skipped: 0
   ```

   The browser still closed. The assertion failed, but JUnit ran `tearDown` anyway.

7. We'll change the expected title back to `"Catalog - Practice Shop"`.

**Check:** `mvn test` ends with:

```
[INFO] Tests run: 1, Failures: 0, Errors: 0, Skipped: 0
[INFO] BUILD SUCCESS
```

Every test in this class now gets a fresh browser with the catalog open, and every browser is closed when its test ends, whether the test passes or fails.

## Exercise 2 - Running Headless

A **headless** browser runs without a visible window. It's still a full browser that loads pages, runs scripts and lays out the page, but it can run on a machine with no screen, such as a build server. We switch it on with a **browser option**: `ChromeOptions` holds settings that Chrome reads when the session starts.

1. We'll add the `ChromeOptions` import below the `ChromeDriver` import:

   ```java
   import org.openqa.selenium.chrome.ChromeOptions;
   ```

2. In `setUp`, we'll replace the line that creates the driver with these three:

   ```java
   ChromeOptions options = new ChromeOptions();
   options.addArguments("--headless=new");
   driver = new ChromeDriver(options);
   ```
   *Passes Chrome the argument that starts it without a window.*

3. Let's run the tests:

   ```
   mvn test
   ```

**Check:** no Chrome window appears, and the output ends with:

```
[INFO] Tests run: 1, Failures: 0, Errors: 0, Skipped: 0
[INFO] BUILD SUCCESS
```

The test is unchanged, and it passes without a window. We'll keep the browser headless for the rest of the lab.

## Exercise 3 - Locating Elements by ID, Name and CSS Selector

Before a test can check or use an element, it has to find it with a **locator**. `By.id` and `By.name` match an element's `id` or `name` attribute. An id is meant to be unique on the page and rarely changes for cosmetic reasons, so it's usually the first choice. Not every element has one, though, and a **CSS selector** can describe an element by any of its attributes or by its position in the page.

1. We'll add two more imports: `By` above the `WebDriver` import, and `WebElement` below it:

   ```java
   import org.openqa.selenium.By;
   ```
   ```java
   import org.openqa.selenium.WebElement;
   ```
   *`By` builds locators. `WebElement` is an element found on the page.*

2. The search box has an id, so we'll find it with `By.id`. Let's add this test at the end of the class:

   ```java
   @Test
   void searchBoxFoundById() {
       WebElement search = driver.findElement(By.id("search"));
       assertEquals("Search products", search.getDomAttribute("placeholder"));
   }
   ```
   *`findElement` returns the matching element. `getDomAttribute` reads one of its attributes, here the hint text shown in the empty box.*

3. The newsletter box has no id, but it has a `name`:

   ```java
   @Test
   void newsletterBoxFoundByName() {
       WebElement email = driver.findElement(By.name("email"));
       assertEquals("Email for our newsletter", email.getDomAttribute("placeholder"));
   }
   ```

4. The Search button has neither, so we'll use a CSS selector. `button[type='submit']` matches a `button` element whose `type` attribute is `submit`:

   ```java
   @Test
   void searchButtonFoundByAttribute() {
       WebElement button = driver.findElement(By.cssSelector("button[type='submit']"));
       assertEquals("Search", button.getText());
   }
   ```
   *`getText` returns the text the element shows on the page.*

5. CSS selectors can also describe position. `#products tbody tr:first-child td` reads from left to right: inside the element with id `products`, inside its `tbody`, the `tr` that's the first child of its parent, then a `td` inside it. When several elements match, `findElement` returns the first:

   ```java
   @Test
   void firstProductFoundByPosition() {
       WebElement firstName = driver.findElement(By.cssSelector("#products tbody tr:first-child td"));
       assertEquals("Desk", firstName.getText());
   }
   ```
   *The first cell of the first product row.*

6. Let's run the tests:

   ```
   mvn test
   ```

**Check:** the output ends with:

```
[INFO] Tests run: 5, Failures: 0, Errors: 0, Skipped: 0
[INFO] BUILD SUCCESS
```

We found elements four ways. An id or a name is the simplest locator when the element has one, and a CSS selector reaches the rest. A selector based on position breaks if the layout changes, though, so a meaningful attribute is the safer choice when there is one.

## Exercise 4 - Finding One or Many Elements

`findElement` returns one element and throws an exception when nothing matches. `findElements` returns a list of every match, and the list is simply empty when nothing matches. That makes it the right tool both for counting elements and for checking that something isn't on the page.

1. We'll add two imports: `assertTrue` below the `assertEquals` import, and `List` below `java.nio.file.Path`:

   ```java
   import static org.junit.jupiter.api.Assertions.assertTrue;
   ```
   ```java
   import java.util.List;
   ```

2. Let's add a test at the end of the class that counts the product rows:

   ```java
   @Test
   void catalogListsFourProducts() {
       List<WebElement> rows = driver.findElements(By.cssSelector("#products tbody tr"));
       assertEquals(4, rows.size());
   }
   ```
   *Every `tr` in the table body, one for each product.*

3. The catalog shows a message with the class `no-results` when a search finds nothing. With products listed, it shouldn't be there. We'll first try checking that with `findElement`:

   ```java
   @Test
   void noResultsMessageIsAbsent() {
       driver.findElement(By.className("no-results"));
   }
   ```

4. Let's run the tests:

   ```
   mvn test
   ```

   The new test errors as soon as the element can't be found. The output starts with:

   ```
   [ERROR] Errors: 
   [ERROR]   CatalogTest.noResultsMessageIsAbsent:72 » NoSuchElement no such element: Unable to locate element: {"method":"css selector","selector":".no\-results"}
   ```

   A missing element is exactly what we want here, but `findElement` treats it as an error.

5. We'll replace the body of `noResultsMessageIsAbsent` with a search for many:

   ```java
   List<WebElement> messages = driver.findElements(By.className("no-results"));
   assertTrue(messages.isEmpty());
   ```
   *An empty list means the message isn't on the page.*

6. And run the tests again:

   ```
   mvn test
   ```

**Check:** the output ends with:

```
[INFO] Tests run: 7, Failures: 0, Errors: 0, Skipped: 0
[INFO] BUILD SUCCESS
```

`findElement` is for an element the test expects to be there, and `findElements` is for counting matches or checking that there are none.

## Exercise 5 - Locating Elements with XPath

**XPath** is another way to describe elements, and it can do two things CSS selectors can't: match an element by its text, and move from one element to a related one, such as the next cell in the same row. A **relative** XPath starts with `//`, which means "anywhere in the page", so it doesn't depend on the full path down from the top of the document.

1. Each product's price sits in the cell after its name, and the cells have no attributes to tell them apart. We'll find the Chair's price by starting from its name. Let's add this test at the end of the class:

   ```java
   @Test
   void chairPriceFoundFromItsName() {
       WebElement price = driver.findElement(By.xpath("//td[text()='Chair']/following-sibling::td"));
       assertEquals("45", price.getText());
   }
   ```
   *`//td[text()='Chair']` is the cell whose text is exactly `Chair`. `/following-sibling::td` moves to the cells after it in the same row, and `findElement` returns the first, the price.*

2. The `contains` function matches part of a value. That helps when only part of it is stable, but it can match more than we intend. Let's add a test that shows both:

   ```java
   @Test
   void lampFoundByPartOfItsName() {
       WebElement lamp = driver.findElement(By.xpath("//td[contains(text(), 'Lamp')]"));
       assertEquals("Desk Lamp", lamp.getText());

       List<WebElement> desks = driver.findElements(By.xpath("//td[contains(text(), 'Desk')]"));
       assertEquals(2, desks.size());
   }
   ```
   *`Lamp` matches one cell, but `Desk` matches both the Desk and the Desk Lamp.*

3. Conditions can be combined with `and` and `or`, and reversed with `not`. Every row has an **Add to cart** button, but the out-of-stock lamp's is disabled. We'll count the buttons that can be used:

   ```java
   @Test
   void threeProductsCanBeAddedToTheCart() {
       List<WebElement> buttons = driver.findElements(
               By.xpath("//button[text()='Add to cart' and not(@disabled)]"));
       assertEquals(3, buttons.size());
   }
   ```
   *A button with the text `Add to cart` that doesn't have a `disabled` attribute. `@` refers to an attribute.*

4. Let's run the tests:

   ```
   mvn test
   ```

**Check:** the output ends with:

```
[INFO] Tests run: 10, Failures: 0, Errors: 0, Skipped: 0
[INFO] BUILD SUCCESS
```

XPath reached elements by their text, by their position next to another element, and by combining conditions. That's how a test finds, for example, the price in the row for a particular product.

## Summary

We wrote Selenium tests that start a browser before each test, open a page, and quit the browser afterward, even when the test fails, and we ran them headless with a browser option. We located elements by id, by name, and with CSS selectors based on attributes and position. We counted elements with `findElements` and used it to check that an element is absent, where `findElement` would throw. And we used XPath to find elements by their text, by their relationship to another element, and by part of a value.
