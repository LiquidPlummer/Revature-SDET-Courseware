# Selenium IDE and Grid

## Selenium IDE

**Selenium IDE** is a desktop application that records what we do in a browser and plays it back as a test. No code is needed. It suits:

- **reproducing a defect**, by recording the steps and sharing the file with a developer
- **a quick check** that won't be needed for long
- **learning**, because we can see which commands and locators our actions turn into

A recorded test has limits:

- **It copies exactly what we did.** There are no page objects, so the same steps are repeated in every recording. When a page changes, each one has to be fixed or recorded again.
- **The locators are chosen for us**, and may depend on something that's likely to change.
- **It doesn't know what matters.** Clicking through a checkout records the clicks. We have to add the checks ourselves, or the test passes as long as nothing stops it.
- **Complex cases are awkward**, such as preparing data, running many combinations or testing against a database.

That makes it useful for short-lived work. For a suite that has to be maintained, we write the tests in code.

## Selenium Grid

UI tests are slow, and one computer can only run a few browsers at a time. It also has one operating system. A suite of 300 tests at 20 seconds each takes 100 minutes when they're run one after another, and that's only for one browser.

**Selenium Grid** shares the work between several machines. Tests send their commands to the Grid, which finds a machine with the right browser and passes the commands on. This solves two problems:

- **Time:** Many tests can be run at once. With ten browsers, those 100 minutes become about ten.
- **Coverage:** The same tests can be run on browsers and operating systems that we don't have on our own computer.

The test code hardly changes. Instead of starting a browser on this machine, we ask the Grid for one:

```java
WebDriver driver = new RemoteWebDriver(
        URI.create("http://grid.example.com:4444").toURL(), new ChromeOptions());
```
*Starts a Chrome session on whichever machine the Grid chooses.*

The Grid only provides the browsers. JUnit still has to be set up to run tests in parallel, and the tests have to be independent. If two of them use the same customer's cart, they'll interfere with each other when they're run at the same time.

A Grid is also something to set up and look after. For a small suite that finishes in a few minutes on one machine, it isn't worth it.
