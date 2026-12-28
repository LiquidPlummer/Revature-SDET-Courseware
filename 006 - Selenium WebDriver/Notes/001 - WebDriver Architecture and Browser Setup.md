# WebDriver Architecture and Browser Setup

**Selenium WebDriver** is a library for controlling a real browser from code. We use it to test an application through its user interface, by opening pages, clicking, typing and checking what appears.

## How a Command Reaches the Browser

```java
WebDriver driver = new ChromeDriver();
driver.get("https://shop.example.com");
String title = driver.getTitle();
driver.quit();
```
*Starts Chrome, opens a page, reads its title and ends the session.*

Our code doesn't talk to the browser directly. Between the two is a **driver**, a separate program that controls one kind of browser, such as ChromeDriver for Chrome. Each command makes a round trip:

1. Our test calls a method, such as `driver.getTitle()`.
2. The Selenium library turns the call into an HTTP request and sends it to the driver.
3. The driver tells the browser what to do.
4. The browser does it, and the result comes back the same way.

The requests follow a published standard, also called WebDriver, which each browser's driver understands. That's why the same test can be used with different browsers. We change `new ChromeDriver()` to `new FirefoxDriver()`, and the rest of the code stays the same.

Creating the driver object starts a **session**: one browser, opened for this test, with its own cookies and settings. Every command belongs to a session.

## What Selenium Can't Do

Selenium controls web pages in a browser. By itself, it can't test:

- **Anything outside the browser**, such as a desktop application or a window that belongs to the operating system
- **An API directly.** We use an API tool for that, as in the previous unit.
- **Performance under load.** A real browser uses too much memory and processing power to imitate thousands of users.
- **How a page looks.** Selenium can report an element's text and size, but it doesn't notice that a page looks wrong.
- **Steps designed to stop automation**, such as a CAPTCHA. Teams usually turn these off in the test environment.

Selenium isn't a test framework either. It has no assertions or reports, so we use it together with JUnit.

## Matching the Driver to the Browser

A driver controls the browser through features that change between versions, so each version of Chrome needs a matching ChromeDriver. With the wrong one, the session doesn't start, and the error says which version of Chrome the driver supports.

**Selenium Manager** takes care of this. It's included with Selenium and is used automatically when we create the driver object. It checks which version of the browser is installed, downloads the matching driver, and keeps a copy for the next run. We don't have to write any code for it.

### Legacy: Manual Driver Setup

Before Selenium Manager, we had to download the driver ourselves and tell Selenium where it was:

```java
System.setProperty("webdriver.chrome.driver", "C:/drivers/chromedriver.exe");
WebDriver driver = new ChromeDriver();
```
*Manual setup, as seen in older projects.*

Chrome updates itself, but the downloaded driver doesn't. Tests that worked on Monday could all fail on Tuesday, on every machine that had updated. Each person and each build server also needed its own copy.

If we find this line in an older project, we can usually delete it. While it's there, Selenium uses that driver instead of finding the right one.

## Browser Options

**Browser options** are settings that are applied when the session starts, such as the window size, the language, the download folder or whether the window is visible.

```java
ChromeOptions options = new ChromeOptions();
options.addArguments("--headless=new");
options.addArguments("--window-size=1920,1080");
WebDriver driver = new ChromeDriver(options);
```
*Starts Chrome without a visible window, at a fixed size.*

A **headless** browser has no visible window. It's still the full browser: it loads pages, runs their JavaScript and works out the layout. Running this way lets tests run on a machine without a screen, such as a build server, and keeps windows from appearing while we work.

What we lose is the chance to watch. When a headless test fails, we depend on error messages and screenshots, so it often helps to run it with a visible window while we investigate.

The default window can also be smaller when headless. Many pages change their layout to suit the window, for example by moving the menu behind a button, so a test can pass with a visible window and fail without one. Setting the size ourselves avoids the difference.

## Ending the Session

Every test that starts a browser has to end the session:

```java
private WebDriver driver;

@BeforeEach
void setUp() {
    driver = new ChromeDriver();
}

@AfterEach
void tearDown() {
    driver.quit();
}
```
*Each test gets a new browser, and it's closed afterward whether the test passes or fails.*

If `quit()` is the last line of the test instead, a failed assertion skips it. The browser and its driver keep running after the test is over. A few failures on a build server can use up its memory and make later tests fail for no reason of their own. JUnit calls the `@AfterEach` method either way.

A new session for each test also keeps the tests independent, because no login or cart is carried over from the one before.

### Close or Quit

| | `driver.close()` | `driver.quit()` |
| :--- | :--- | :--- |
| **What it ends** | The current window or tab | The whole session: every window, and the driver program |
| **When we use it** | In a test that opened a second window and is done with it | In teardown |

Using `close()` in teardown can leave other windows open, and may leave the driver program running.
