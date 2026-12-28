# Alerts, Windows, Frames and Screenshots

At any moment, the driver is working with one page in one window. Its searches and clicks all go there. An alert, a second window and the page inside a frame are somewhere else, so the driver can't reach them until we switch to them with `driver.switchTo()`.

The driver doesn't follow along by itself. When a new window opens in front of us, we look at the new one, but the driver stays where it was.

## Alerts

A **browser alert** is a message box that a page asks the browser to show. The browser draws it, so it isn't part of the page's HTML and no locator can find it. While it's open, the rest of the page can't be used.

```java
driver.findElement(By.id("empty-cart")).click();

Alert alert = driver.switchTo().alert();
assertEquals("Remove all items?", alert.getText());
alert.accept();
```
*Reads a confirmation message and chooses OK.*

`accept()` chooses OK and `dismiss()` chooses Cancel. If the alert has a box to type in, `sendKeys` fills it. Once the alert is closed, the driver is back on the page, so there's no need to switch back.

If we don't handle an alert, the next command fails with `UnhandledAlertException`.

### Page Dialogs

Most messages that look like alerts today are **page dialogs**, built from ordinary HTML and styled to match the site.

| | Browser alert | Page dialog |
| :--- | :--- | :--- |
| **Made by** | The browser | The page's own HTML |
| **Can be inspected in developer tools** | No | Yes |
| **How we use it** | `switchTo().alert()` | Ordinary locators and clicks |
| **What usually goes wrong** | Forgetting to handle it | Not waiting for it to appear, or for it to go away |

Trying to switch to a page dialog throws `NoAlertPresentException`, which is a good hint that it isn't a browser alert.

## Windows

Every window or tab in a session has a **window handle**, an id made of random characters. To move between windows and find our way back, we save the first handle before opening the second window:

```java
String original = driver.getWindowHandle();
driver.findElement(By.linkText("Size guide")).click();

WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(5));
wait.until(ExpectedConditions.numberOfWindowsToBe(2));

for (String handle : driver.getWindowHandles()) {
    if (!handle.equals(original)) {
        driver.switchTo().window(handle);
    }
}
assertEquals("Size guide", driver.getTitle());

driver.close();
driver.switchTo().window(original);
```
*Opens a second window, checks it, closes it and returns to the first.*

`getWindowHandle` returns the current window's handle, and `getWindowHandles` returns all of them. The new window is the one that isn't the original.

With more than two windows, that test isn't enough. We can switch to each one and check its title or address until we find the right one.

After `close()`, the driver is still pointing at the window that no longer exists. Any command fails with `NoSuchWindowException` until we switch to one that's open.

## Frames

A **frame** (an `<iframe>` element) shows one page inside another. Payment forms, maps and embedded videos often work this way. To a user it looks like one page, but the frame holds a separate document, and a search only covers the document the driver is in.

```java
driver.switchTo().frame("payment");
driver.findElement(By.id("card-number")).sendKeys("4111111111111111");

driver.switchTo().defaultContent();
driver.findElement(By.id("place-order")).click();
```
*Fills in a field inside the payment frame, then returns to the main page to place the order.*

`frame()` accepts the frame's id or name, its position, or a `WebElement` we've already found. `defaultContent()` returns to the main page. If one frame is inside another, `parentFrame()` goes up one level.

Forgetting to switch back is an easy mistake. The driver keeps searching inside the frame, so everything on the main page seems to have disappeared. When `NoSuchElementException` is thrown for an element we can plainly see, it's worth checking for a frame: either the element is inside one, or the driver still is.

If the frame loads slowly, `ExpectedConditions.frameToBeAvailableAndSwitchToIt` waits for it and switches in one step.

## Screenshots

```java
File image = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE);
Files.createDirectories(Path.of("target/screenshots"));
Files.copy(image.toPath(), Path.of("target/screenshots/checkout.png"),
        StandardCopyOption.REPLACE_EXISTING);
```
*Saves a picture of the current page.*

A failed test might only say that an element wasn't found. A screenshot from the same moment can show why: an error page, a cookie banner, a login form because the session expired, or a list that's still loading. It's most useful for tests that run where nobody is watching, such as on a build server.

It has to be taken before the browser is closed. Suites usually do this automatically for every failed test, and don't bother for tests that pass.

A screenshot can't show:

- **What happened before.** It's one moment, and the step that went wrong may have been earlier.
- **What's outside the visible part of the page**, below the point it's scrolled to
- **What's behind the page**, such as a failed request, a JavaScript error or an element that's in the HTML but hidden

It's evidence to read alongside the error message and logs, not a replacement for them.
