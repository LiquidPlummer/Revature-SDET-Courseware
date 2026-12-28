# Waits and Synchronization

## Why Tests Run Ahead of the Page

`driver.get()` waits until the browser reports that the page has loaded. That covers the HTML and the files it refers to, such as images and scripts. It doesn't cover what those scripts do next.

Many pages load almost empty, then request their data and add it when it arrives. The same happens after a click: the page asks the server for something and updates itself later, without loading again. The browser has nothing more to report, because the page was already loaded.

Our test doesn't know that any of this is going on. It sends the next command as soon as the last one returns, a few milliseconds later. A person would see that the results haven't appeared and wait. **Synchronization** means making the test wait for the page in the same way.

This is the most common cause of flaky UI tests. When the server is quick, the test passes. When it's slow, the same test fails.

## Fixed Pauses

The simplest idea is to stop for a while:

```java
driver.findElement(By.id("search-button")).click();
Thread.sleep(3000);
assertEquals(2, driver.findElements(By.cssSelector(".results li")).size());
```
*Always waits three seconds, whatever the page is doing.*

It's slow because every run waits the full time. If the results usually arrive in half a second, the other two and a half are wasted. Across 200 tests, that's more than eight minutes.

It's unreliable because three seconds is a guess. On a busy day the results take four, and the test fails. Increasing the pause makes every run slower and still doesn't guarantee anything.

What we want is to continue as soon as the page is ready, and to give up only after a reasonable limit.

## Implicit Waits

An **implicit wait** is a setting for the whole session:

```java
driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(5));
```
*From now on, every search for an element keeps trying for up to five seconds.*

If the element is there, the search returns right away. If not, the driver keeps looking until it appears or the time runs out.

It's one line and it applies everywhere, but it only waits for an element to **exist**. It can't wait for an element to become visible, for a button to be enabled or for text to change. It also slows down checks that something is absent, because `findElements` waits the full time before returning an empty list.

## Explicit Waits

An **explicit wait** waits for a particular condition, at the point in the test where we need it:

```java
WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(5));

WebElement pay = wait.until(ExpectedConditions.elementToBeClickable(By.id("pay")));
pay.click();
```
*Waits until the Pay button is visible and enabled, then clicks it.*

The condition is checked every half second. As soon as it's met, `until` returns the element and the test continues. If the time runs out, it throws a `TimeoutException` that says which condition wasn't met.

`ExpectedConditions` has ready-made conditions for common needs:

| Condition | Waits until |
| :--- | :--- |
| `presenceOfElementLocated` | The element is in the page's HTML |
| `visibilityOfElementLocated` | It's also displayed |
| `elementToBeClickable` | It's displayed and enabled |
| `textToBe` | Its text is exactly what we give |
| `numberOfElementsToBe` | There are that many matches |
| `invisibilityOfElementLocated` | It's hidden or gone, such as a loading screen |

When none of them fits, we can write our own:

```java
wait.until(d -> d.findElements(By.cssSelector(".results li")).size() >= 2);
```
*Waits until there are at least two results. The wait ends when the lambda returns `true`.*

### Presence Isn't Enough

An element can be present long before it's any use. A results list may be in the HTML from the start, empty and hidden. A Pay button may be there but disabled until the total is ready.

A test that waits for presence continues immediately and then fails on the next line, or clicks a disabled button and gets no result. The condition should describe what the next step needs:

- **To read text:** visible, or already showing the text we expect
- **To click:** clickable
- **To continue after something finishes:** the sign that it has finished, such as the loading screen disappearing

`elementToBeClickable` has a limit. It doesn't check whether something is covering the element, so if a loading screen is in the way, we wait for that to disappear first.

## Fluent Waits

A **fluent wait** is an explicit wait with more settings. We choose how often it checks and which exceptions it ignores while waiting:

```java
Wait<WebDriver> wait = new FluentWait<>(driver)
        .withTimeout(Duration.ofSeconds(30))
        .pollingEvery(Duration.ofSeconds(2))
        .ignoring(NoSuchElementException.class);

WebElement report = wait.until(d -> d.findElement(By.id("report")));
```
*Checks every two seconds, for up to 30 seconds, for a report that takes a while to prepare.*

`WebDriverWait` is a fluent wait with sensible settings already chosen, including ignoring elements that aren't there yet. We only need `FluentWait` when those settings don't suit.

## Comparing the Three

| | Implicit | Explicit | Fluent |
| :--- | :--- | :--- | :--- |
| **Waits for** | An element to exist | Any condition | Any condition |
| **Applies to** | Every search in the session | One place in the test | One place in the test |
| **How often it checks** | Decided by the driver | Every half second, by default | We choose |

Explicit waits are the best default, because each one says what the test is waiting for.

## Why Not Combine Them

The two kinds of wait happen in different places. The implicit wait takes place in the driver, while the explicit wait is a loop in our code. Neither knows about the other.

Suppose the implicit wait is 4 seconds and the explicit wait is 5. The explicit wait checks its condition, which searches for the element. If it's missing, that single search takes 4 seconds. The limit of 5 hasn't been reached, so the condition is checked again, which takes another 4. The wait we set to 5 seconds ends after more than 8.

It can go wrong with short limits too. An explicit wait of 1 second still takes 4, because it can't interrupt a search that's in progress.

The actual time depends on how the two limits happen to line up, so we can't predict it by reading the test. It's better to choose explicit waits and leave the implicit wait at its default of zero.
