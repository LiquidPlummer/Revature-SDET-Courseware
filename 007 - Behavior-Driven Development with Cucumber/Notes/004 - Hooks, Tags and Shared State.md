# Hooks, Tags and Shared State

## Hooks

A **hook** is a method that's run at a set point, without being mentioned in the feature file. `@Before` is run before each scenario, and `@After` after each one:

```java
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
*Starts a browser for each scenario and quits it afterward. `Browser` is a small class of our own that holds the driver. We'll see how it gets here below.*

An `@After` hook is run whether the scenario passes or fails, so it does the same job as `@AfterEach` in JUnit. If the browser were closed in the last step instead, a failure would skip that step and leave the browser open.

The names are easy to confuse. These annotations come from `io.cucumber.java`. JUnit 4 has annotations with the same names, and if we import those by mistake, Cucumber never calls the methods.

An `@After` hook can also ask for the `Scenario`, to find out how it went:

```java
@After
public void saveScreenshot(Scenario scenario) {
    if (scenario.isFailed()) {
        byte[] image = ((TakesScreenshot) browser.driver()).getScreenshotAs(OutputType.BYTES);
        scenario.attach(image, "image/png", "Page at the time of the failure");
    }
}
```
*Adds a screenshot to the report when a scenario fails. It has to be part of the same method as quitting the browser, or be run before it.*

`@After` hooks are run in the reverse of their `order` value, highest first. If the screenshot and the quitting are in separate methods, `@After(order = 1)` for quitting and `@After(order = 2)` for the screenshot puts them in the right sequence.

### Hooks and Backgrounds

Both do something before each scenario, but they're for different readers:

| | Hook | Background |
| :--- | :--- | :--- |
| **Written in** | Java | Gherkin |
| **Seen by** | People who read the code | Everyone who reads the feature |
| **Used for** | Technical setup and cleanup | The situation the scenarios start from |
| **Applies to** | Every scenario in the suite, unless limited by a tag | One feature or rule |
| **After the scenario** | Yes, with `@After` | No |

Hooks are run before the background.

To decide where setup belongs, we ask whether the reader needs to know about it to understand the scenario:

- **Hook:** starting a browser, connecting to a database, clearing test data, taking a screenshot
- **Given step:** a cart worth $40, a code that has expired, being logged in as an administrator

Putting the second kind in a hook makes a scenario mysterious. The total comes to $36, and nothing in the file explains why.

## Tags

A **tag** is a label that starts with `@`, written above a scenario, a rule, an examples table or a feature:

```gherkin
@cart
Feature: Discount codes

  @smoke
  Scenario: Using a current code
    ...

  @slow
  Scenario: Using a code on an order of 500 items
    ...
```
*Tags on a feature and on two scenarios.*

Tags are inherited. Every scenario in this file has `@cart`, because the feature does.

### Choosing What to Run

When we start a run, a **tag expression** selects scenarios:

```
mvn test "-Dcucumber.filter.tags=@cart and not @slow"
```
*Runs the scenarios for the cart, except for the slow ones.*

Expressions use `and`, `or`, `not` and parentheses. A team might run `@smoke` after every change and everything else overnight.

### Limiting a Hook

A hook can have a tag expression too, and is then run only for scenarios that match:

```java
@Before("@admin")
public void createAdminAccount() {
    accounts.createAdmin();
}
```
*Run only before scenarios tagged `@admin`.*

This saves time when only a few scenarios need expensive setup. It needs some care, because a tag that changes what happens is easy to miss. Someone who copies a scenario without its tag gets a failure that's hard to explain.

## Sharing Data Between Steps

The steps of a scenario often need to share something. One step places an order, and a later one looks it up by its number.

If both are in the same class, an instance field is enough. Cucumber creates new instances of the step classes for each scenario, so the field starts empty every time.

As a suite grows, steps are split into several classes, and a field in one can't be seen from another. A `static` field would solve that, but it creates a worse problem. It isn't reset between scenarios, so a value from one is still there in the next. A scenario can then pass only because of what was run before it.

The better way is to put the shared data in a class of its own and pass it to the constructors:

```java
public class OrderContext {

    private String orderNumber;

    public String getOrderNumber() {
        return orderNumber;
    }

    public void setOrderNumber(String orderNumber) {
        this.orderNumber = orderNumber;
    }
}
```
*A plain class that holds what the steps share.*

```java
public class CheckoutSteps {

    private final OrderContext context;
    private final CheckoutPage checkoutPage;

    public CheckoutSteps(OrderContext context, Browser browser) {
        this.context = context;
        this.checkoutPage = new CheckoutPage(browser);
    }

    @When("I place the order")
    public void iPlaceTheOrder() {
        context.setOrderNumber(checkoutPage.placeOrder());
    }
}
```
*Saves the order number. Another step class with `OrderContext` in its constructor can read it.*

This is constructor injection, as we used for testing with Mockito. Here, a small library called **PicoContainer** supplies the objects. We add `cucumber-picocontainer` to the project, and there's nothing else to configure.

For each scenario, PicoContainer creates one `OrderContext` and passes that same object to every class that asks for it. When the scenario ends, the object is discarded. The steps share data within a scenario, and nothing reaches the next one.

This only protects objects in memory. Records in a database outlive the scenario, so each scenario still has to create its own data or start from a known state.
