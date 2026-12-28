# Navigation, Locators and CSS Selectors

## Opening Pages

```java
driver.get("https://shop.example.com/cart");
driver.navigate().refresh();
driver.navigate().back();
driver.navigate().forward();
```
*Opening a page by its address, then using the browser's own controls.*

There are two ways to reach a page in a test:

- **Open its address directly.** It's quick, and it doesn't depend on any other page. It shows that the page works when someone arrives from a bookmark or a link in an email.
- **Go through the application**, by clicking the links and buttons a user would. It's slower, and it fails if any page along the way is broken. It shows that the pages are connected: the cart link exists, and it leads to the cart.

We need a few tests of the route itself. For the rest, it's best to start as close as possible to the feature being tested. If forty tests of the cart all begin on the home page, one broken link makes all forty fail.

## Locators

To use an element, we first have to find it. A **locator** describes which element we want, and `findElement` returns it as a `WebElement`:

```java
WebElement searchBox = driver.findElement(By.id("search"));
searchBox.sendKeys("notebook");
```
*Finds the element whose id is `search`, then types into it.*

We'll use this page for the examples:

```html
<form>
  <input id="search" name="query" type="text">
  <button type="submit" class="btn btn-primary" data-test="search-button">Search</button>
</form>
<ul class="results">
  <li data-sku="N-100"><a href="/products/notebook">Notebook</a></li>
  <li data-sku="S-200"><a href="/products/stapler">Stapler</a></li>
</ul>
```
*A search form and a list of results.*

| Strategy | Example | Notes |
| :--- | :--- | :--- |
| `By.id` | `By.id("search")` | Usually the first choice |
| `By.name` | `By.name("query")` | Common on form fields. Several elements can share a name. |
| `By.cssSelector` | `By.cssSelector("[data-test='search-button']")` | Can use any attribute, and position |
| `By.xpath` | `By.xpath("//a[text()='Stapler']")` | Can use text and relationships. The next notes cover it. |
| `By.linkText` | `By.linkText("Stapler")` | Links only. `By.partialLinkText` matches part of the text. |
| `By.className` | `By.className("results")` | One class name only. Often shared by many elements. |
| `By.tagName` | `By.tagName("li")` | Rarely specific enough, except for finding all of something |

An id is meant to be unique in the page, so it identifies one element without depending on where that element is or how it looks. It's also short and easy to read.

## Locators That Last

Most broken UI tests aren't caused by defects. The page changed, and a locator no longer matches. A locator lasts when it depends on something that has no reason to change:

- **Prefer what the element is for** over how it looks or where it is. `data-test='search-button'` or `name='query'` survives a redesign. `btn-primary` changes when someone picks a new color.
- **Use as little as possible.** Every extra step in a long path is one more thing that can change.
- **Avoid generated values.** An id such as `input-8f3a2` may be different the next time the application is built.
- **Make sure it matches one element.** If several match, `findElement` returns the first, which may not stay first.

When an element has nothing reliable, we can ask the developers to add an attribute for testing, such as `data-test`. It's a small change, and nobody will alter it for the sake of appearance.

## CSS Selectors

A **CSS selector** describes elements by their tag, attributes and position. It's the same syntax that style sheets use.

By attribute:

| Selector | Matches |
| :--- | :--- |
| `#search` | The element with the id `search` |
| `.btn-primary` | Elements that have the class `btn-primary` |
| `input[name='query']` | An `input` whose `name` is exactly `query` |
| `[data-sku^='N-']` | Elements whose `data-sku` starts with `N-` |
| `[href$='stapler']` | Elements whose `href` ends with `stapler` |
| `[href*='products']` | Elements whose `href` contains `products` |

By position:

| Selector | Matches |
| :--- | :--- |
| `.results a` | Links anywhere inside the results |
| `.results > li` | List items directly inside the results |
| `.results li:nth-child(2)` | The second item in the list |
| `#search + button` | The button immediately after the search box |

The parts can be combined. `.results li[data-sku='S-200'] a` reads from left to right: inside the results, in the item whose `data-sku` is `S-200`, find a link.

Position is worth using when it means something, such as the first result in a sorted list. If it only happens to be true today, an attribute is safer.

## Finding One or Many

```java
List<WebElement> items = driver.findElements(By.cssSelector(".results li"));
assertEquals(2, items.size());
```
*Finds every item in the results and counts them.*

| | `findElement` | `findElements` |
| :--- | :--- | :--- |
| **Returns** | The first match | A list of every match |
| **When nothing matches** | Throws `NoSuchElementException` | Returns an empty list |

We use `findElement` when the element should be there. If it's missing, the test can't continue, and the exception says so.

We use `findElements` to count, to go through each match, or to check that something is absent, because an empty list isn't an error. The empty list needs some care, though. A loop over it does nothing, so a test that checks every result passes when there are no results. Checking the size first prevents that.

## Stale Elements

A `WebElement` is a reference to one particular element in the page as it was when we found it. If that element is removed, the reference is **stale**, and using it throws `StaleElementReferenceException`:

```java
WebElement searchBox = driver.findElement(By.id("search"));
driver.navigate().refresh();
searchBox.sendKeys("notebook");
```
*Fails on the last line. The page was loaded again, so the element we found no longer exists.*

It's confusing because the page still shows a search box that looks the same. It's a new element, and our reference points to the old one.

Two things cause it: loading a page, including the same page again, and JavaScript that replaces part of a page. A list of results that's redrawn after sorting is a typical example.

The fix is to find the element again after the change. We can avoid most cases by keeping locators in variables instead of elements, and finding each element just before we use it.
