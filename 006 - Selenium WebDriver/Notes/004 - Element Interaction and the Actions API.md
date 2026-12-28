# Element Interaction and the Actions API

## Basic Interaction

| Method | What it does |
| :--- | :--- |
| `click()` | Clicks the middle of the element |
| `sendKeys("text")` | Types into the element, after any text that's already there |
| `clear()` | Empties a text field |
| `getText()` | Returns the text the element shows |
| `getDomProperty("value")` | Returns what a text field currently holds |
| `isDisplayed()`, `isEnabled()`, `isSelected()` | Report the element's state |

```java
WebElement quantity = driver.findElement(By.id("quantity"));
quantity.clear();
quantity.sendKeys("3");
driver.findElement(By.id("update-cart")).click();
```
*Replaces the quantity and updates the cart. Without `clear`, a field holding 1 would end up with 13.*

What a user types into a field isn't part of its text, so `getText()` on a text field returns an empty string. We read the `value` property instead.

## When an Element Can't Be Used

Finding an element only means that it's in the page's HTML. That doesn't mean a user could use it at that moment:

| Situation | What happens |
| :--- | :--- |
| **Hidden**, such as an item in a closed menu | `ElementNotInteractableException` |
| **Covered** by something else, such as a cookie banner or a loading screen | `ElementClickInterceptedException`, naming the element that would have been clicked |
| **Disabled button** | No exception. The click does nothing, and the test carries on. |
| **Disabled text field** | `ElementNotInteractableException` when we type |
| **Read-only text field** | No exception. The text isn't entered. |

The ones without an exception are the hardest to diagnose. The test fails several lines later, when the result it expects isn't there.

The cause is usually one of three things: the page isn't ready yet and we need to wait, the user would have to do something first, such as closing the banner, or our locator matched the wrong element.

## JavaScript Clicks

When a click is refused, a common piece of advice is to click with JavaScript:

```java
WebElement pay = driver.findElement(By.id("pay"));
((JavascriptExecutor) driver).executeScript("arguments[0].click();", pay);
```
*Triggers the element's click from inside the page.*

This isn't the same as a Selenium click:

| | Selenium click | JavaScript click |
| :--- | :--- | :--- |
| **Scrolls to the element** | Yes | No |
| **Checks that it's visible and not covered** | Yes | No |
| **Events in the page** | Everything a real mouse causes: moving over it, pressing, focus, releasing, clicking | Only the click |

The JavaScript version skips the checks that stand in for a real person. If a banner covers the Pay button, a customer can't pay. A Selenium click fails and reveals the defect. A JavaScript click passes and hides it.

It's a last resort, for a case where we've confirmed that a real user can click the element and Selenium still can't. A comment should explain why it's there.

## The Actions API

The basic methods cover clicking and typing. The **Actions API** covers behavior made of smaller mouse and keyboard steps:

- **hovering**, to open a menu that appears under the pointer
- **dragging and dropping**
- **double-clicking and right-clicking**
- **holding a key** while clicking, such as Ctrl to select several items

```java
WebElement account = driver.findElement(By.id("account-menu"));

new Actions(driver)
        .moveToElement(account)
        .perform();

driver.findElement(By.linkText("My orders")).click();
```
*Hovers over the account menu to open it, then clicks a link inside it.*

```java
new Actions(driver)
        .keyDown(Keys.CONTROL)
        .click(firstItem)
        .click(secondItem)
        .keyUp(Keys.CONTROL)
        .perform();
```
*Selects two items by holding Ctrl.*

The methods only build up a list of steps. `perform()` carries them out. If we forget it, nothing happens and nothing is reported.

## Dropdowns

A `<select>` element is the browser's own dropdown. Selenium has a `Select` class for it:

```java
Select delivery = new Select(driver.findElement(By.id("delivery")));
delivery.selectByVisibleText("Express");

assertEquals("Express", delivery.getFirstSelectedOption().getText());
```
*Chooses an option by the text the user sees, then checks the choice. `selectByValue` and `selectByIndex` also work.*

Many applications build their own dropdowns so that they can control the appearance. On the page they look like dropdowns, but in the HTML they're ordinary elements:

```html
<button id="color">Choose a color</button>
<ul id="color-options" hidden>
  <li>Black</li>
  <li>Blue</li>
</ul>
```
*A custom dropdown, made from a button and a list.*

`Select` works by reading the `<option>` elements inside a `<select>`. Here there are none, so it throws `UnexpectedTagNameException`. Selenium has no way to know which elements a developer has used to imitate a dropdown.

We use it the way a person does, by opening it and clicking an option:

```java
driver.findElement(By.id("color")).click();
driver.findElement(By.xpath("//ul[@id='color-options']/li[text()='Blue']")).click();
```
*Two ordinary clicks. If the list takes a moment to appear, we wait for the option before clicking it.*
