# Page Object Model

## The Problem

Here's a test that uses locators directly:

```java
@Test
void searchFindsMatchingProducts() {
    driver.findElement(By.id("search")).sendKeys("notebook");
    driver.findElement(By.id("search-button")).click();

    List<WebElement> names = driver.findElements(By.cssSelector(".results .name"));
    assertEquals(2, names.size());
}
```
*A search test that finds every element for itself.*

One test like this is fine. The trouble comes when thirty tests begin with a search. The same locators are repeated in all of them, so when the search button's id changes, all thirty fail and all thirty need the same edit. The tests are also hard to read, because what they check is buried among details of the HTML.

The **Page Object Model** solves this by putting everything about a page in one class, called a **page object**. Tests use the class and never touch the HTML themselves.

## A Page Object

```java
public class SearchPage {

    private final WebDriver driver;

    private final By searchBox = By.id("search");
    private final By searchButton = By.id("search-button");

    public SearchPage(WebDriver driver) {
        this.driver = driver;
    }

    public ResultsPage searchFor(String product) {
        driver.findElement(searchBox).sendKeys(product);
        driver.findElement(searchButton).click();
        return new ResultsPage(driver);
    }
}
```
*A page object for the search page. Its one public method is something a user would do.*

```java
public class ResultsPage {

    private final WebDriver driver;

    private final By names = By.cssSelector(".results .name");

    public ResultsPage(WebDriver driver) {
        this.driver = driver;
    }

    public List<String> productNames() {
        new WebDriverWait(driver, Duration.ofSeconds(5))
                .until(ExpectedConditions.visibilityOfElementLocated(names));
        return driver.findElements(names).stream()
                .map(WebElement::getText)
                .toList();
    }
}
```
*A page object for the results. It waits for the results and returns their names as plain text.*

```java
@Test
void searchFindsMatchingProducts() {
    ResultsPage results = new SearchPage(driver).searchFor("notebook");

    assertEquals(List.of("Lined notebook", "Plain notebook"), results.productNames());
}
```
*The same test, using the page objects.*

The test now says what the user does and what they should see.

## What Goes Where

| In the page object | In the test |
| :--- | :--- |
| Locators | The scenario: which steps, in what order |
| How to carry out an action, such as filling in a form | The test data |
| Waiting for the page to be ready | The expected results |
| Reading information from the page | The assertions |

Methods should be named for what a user wants to do, such as `searchFor`, not for how the page works, such as `clickSearchButton`. They should return plain values such as a `String` or a list, instead of `WebElement`s. If a test receives a `WebElement`, it depends on the HTML again.

### Why Assertions Stay in the Test

A page object says what's on the page. The test decides whether that's right.

Different tests expect different things from the same page. One search should find two products, and another should find none. If `searchFor` included a check that results appear, the test for a search with no results couldn't use it. We'd need a second version of the method, or a setting to turn the check off.

It also keeps tests easy to understand. When the assertions are in the test, a reader can see what it checks without opening other files.

One exception is common: a page object may confirm that the right page is open before doing anything. That protects the page object itself from being used in the wrong place, and it isn't what the test is checking.

## When the Page Changes

Suppose the search button is replaced by a search that starts when the user presses Enter. The locator and the steps both change:

```java
public ResultsPage searchFor(String product) {
    driver.findElement(searchBox).sendKeys(product, Keys.ENTER);
    return new ResultsPage(driver);
}
```
*The only method that has to change.*

None of the thirty tests is edited, because searching for a product still means the same thing to them.

This works for changes to how a page is built. If the behavior itself changes, such as a new step before the results, the tests may need to change too, and they should.

Parts that appear on many pages, such as a menu, can have a class of their own, so that they're described once as well.

## Methods That Return Page Objects

`searchFor` returns a `ResultsPage`. That says something about the application: after a search, the user is on the results page. The test receives the object it needs next, and the compiler only offers what can be done there.

```java
CartPage cart = new SearchPage(driver)
        .searchFor("notebook")
        .openProduct("Lined notebook")
        .addToCart();
```
*Each method returns the page the user reaches, so the test follows the same path.*

An action that stays on the same page can return `this`. If one action can lead to two places, we write two methods. A login might have `logInAs`, which returns the home page, and `logInExpectingError`, which returns the login page.

## Legacy: Page Factory

Older projects often declare elements with annotations, using a part of Selenium called **Page Factory**:

```java
public class SearchPage {

    @FindBy(id = "search")
    private WebElement searchBox;

    @FindBy(id = "search-button")
    private WebElement searchButton;

    public SearchPage(WebDriver driver) {
        PageFactory.initElements(driver, this);
    }

    public void searchFor(String product) {
        searchBox.sendKeys(product);
        searchButton.click();
    }
}
```
*A page object that uses Page Factory.*

`initElements` fills each `@FindBy` field with a stand-in for the element. Nothing is searched for at that point. Each time we use the field, the stand-in finds the element and passes the call to it.

| | Page Factory | Locators directly |
| :--- | :--- | :--- |
| **The field holds** | A stand-in that looks like an element | A `By`, which is only a description |
| **The search happens** | Out of sight, whenever the field is used | Where we call `findElement` |
| **Waiting for the element to appear** | Awkward, since most conditions that wait for a missing element take a `By` | Natural, because we have the `By` |
| **If we forget the setup** | The fields are `null` | There's no setup to forget |

Page Factory still works, and we don't have to rewrite the classes that use it. For new page objects, keeping `By` fields is simpler and works better with explicit waits.

Page Factory isn't the Page Object Model. It's one way to declare elements in a page object, and the model doesn't need it.
