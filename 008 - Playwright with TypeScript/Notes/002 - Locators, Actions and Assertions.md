# Locators, Actions and Assertions

## Locators

A **locator** describes how to find an element:

```ts
const applyButton = page.getByRole('button', { name: 'Apply' });
await applyButton.click();
```
*The first line only creates a description. The search happens on the second line.*

In Selenium, `findElement` returns one particular element. If the page replaces it, our reference is stale. A Playwright locator never holds an element. It searches the page again each time we use it, so it always finds the one that's there now. Creating a locator before the element exists is fine too.

Locators are also strict. If we click a locator that matches two elements, Playwright doesn't pick the first one, as Selenium would. It reports an error and lists the matches, so we find out right away that the locator isn't specific enough.

## Locating What a User Sees

Playwright recommends locators based on what a person would notice on the page:

| Locator | Finds |
| :--- | :--- |
| `getByRole('button', { name: 'Apply' })` | An element by its role and its name |
| `getByLabel('Discount code')` | A form field by its label |
| `getByText('This code has expired.')` | An element by its text |
| `getByPlaceholder('Search products')` | A field by the hint inside it |
| `getByTestId('order-total')` | An element by its `data-testid` attribute |

A **role** says what an element is for: a button, a link, a heading, a checkbox. HTML elements have roles of their own, so a `<button>` is a button without anything extra.

These locators have several advantages:

- **They survive changes to the HTML.** Moving a button or changing its CSS class makes no difference, as long as it's still a button called Apply.
- **They're easy to read.** The test describes what a person does.
- **They check more than they seem to.** If the button loses its label, a person can't tell what it's for, and the test fails.
- **They reveal accessibility problems.** Screen readers use roles and labels too. If we can't find a field by its label, someone using a screen reader has the same trouble.

They depend on wording, so they break when the text is changed or translated. When an element has no useful role or text, `getByTestId` is a stable alternative. CSS and XPath also work, through `page.locator()`, but they bring back the ties to the page's structure.

## Narrowing Down

When several parts of a page look alike, we start with the part we want and search inside it:

```ts
const notebook = page.getByRole('listitem').filter({ hasText: 'Notebook' });
await notebook.getByRole('button', { name: 'Remove' }).click();
```
*Finds the item for the notebook, then the Remove button inside it.*

## Actions

| Method | What it does |
| :--- | :--- |
| `click()` | Clicks the element |
| `fill('text')` | Replaces the content of a field |
| `press('Enter')` | Presses a key |
| `check()`, `uncheck()` | Ticks or clears a checkbox |
| `selectOption('Express')` | Chooses from a `<select>` element |
| `hover()` | Moves the pointer over the element |

`fill` clears the field first, so there's no need for a separate step as there is in Selenium.

## Automatic Waiting

Before an action, Playwright waits until the element is ready for it. For a click, that means it's:

- **visible**
- **stable**, meaning that it isn't moving
- **enabled**
- **not covered** by another element

If that doesn't happen before the test's time runs out, the action fails, and the error says what it was waiting for.

In Selenium, we'd have to know that the Checkout button is disabled until the total is ready, and write a wait for it. In Playwright, we write the click:

```ts
await page.getByRole('button', { name: 'Checkout' }).click();
```
*Waits until the button can be clicked, then clicks it.*

The test is a list of what the user does, without the waits in between. We rarely need to write one ourselves, and a fixed pause almost never helps.

Automatic waiting has a limit. Playwright knows whether a button can be clicked, but not whether the page has finished what we care about. If the total takes a moment to change, the test has to say what it should become, and that's the job of an assertion.

## Assertions That Retry

```ts
await expect(page.getByRole('status')).toHaveText('$36');
```
*Keeps checking until the total is $36, for up to five seconds by default.*

This is a **retrying assertion**. We give it a locator, and it looks at the page again and again until the check passes or the time runs out.

Compare it with a check that's made once:

```ts
const total = await page.getByRole('status').textContent();
expect(total).toBe('$36');
```
*Reads the text at this moment and compares it. If the total hasn't been updated yet, the test fails.*

The second version reads the page once, gets `$40`, and compares that with `$36`. By then, `total` is an ordinary string, and checking it again wouldn't change it. This is a common cause of flaky tests in Playwright, because it works whenever the page happens to be quick enough.

| | Retrying | Checked once |
| :--- | :--- | :--- |
| **Given** | A locator or a page | A value |
| **Examples** | `toBeVisible`, `toHaveText`, `toHaveCount`, `toHaveURL` | `toBe`, `toEqual`, `toContain` |
| **Needs `await`** | Yes | No |
| **Use it for** | Anything on the page | Values that won't change, such as the result of a calculation |
