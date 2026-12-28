# Playwright Tests and Fixtures

## Setup

| Software | Required Version |
|---|---|
| Node.js | 20 or later |
| npm | Included with Node.js |
| Playwright Test | 1.66.1 (installed by npm) |

The project contains **practice pages** for a small shop, in the `site` folder, and a page object we'll use in exercise 4. These are provided, and we don't edit them. Our tests go in the `tests` folder:

```
site/
    order.html             an order form
    delivery.html          a delivery page that's slow to update
tests/
    order-page.ts          page object for the order form
playwright.config.ts       Playwright's settings
package.json               the project's dependencies
```

`playwright.config.ts` sets `baseURL` to the `site` folder, so a test can open a page with `page.goto('order.html')`.

From the project folder, we'll install Playwright, then the browsers it controls:

```
npm install
npx playwright install
```

Playwright runs its own builds of Chromium, Firefox and WebKit, matched to its version. The second command downloads all three, so it takes a few minutes the first time.

Let's check the setup:

```
npx playwright --version
npx playwright test
```

The first command prints `Version 1.66.1`. The second ends with `Error: No tests found`, because we haven't written any yet. If we see both, the setup works and we're ready for exercise 1.

## Primer

**Playwright** controls browsers for testing, and **Playwright Test** is its test runner, which finds and runs the tests, runs them in parallel, and reports the results. Tests are written in TypeScript. Every action on the page returns a promise, so each one is `await`ed: the test waits for it to finish before going on. In this lab we'll practice:

- the **structure of a test**, with **locators** based on what a user sees, such as a button's role and name or a field's label
- **element interaction**, and **retrying assertions** that keep checking until the page is right
- **automatic waiting**, which removes the need for wait code
- **testing several browsers** with projects in the configuration
- writing a **custom fixture** that supplies a page object

## Exercise 1 - Writing a Test

A Playwright test is a function passed to `test`, with a name and a body. The body receives **fixtures**, objects Playwright prepares for the test. The `page` fixture is a new browser page, in a fresh browser context, so no test sees cookies or storage from another.

**Locators** describe how to find an element. The recommended ones match what a user sees: `getByRole` finds an element by its role, such as a button, and its accessible name, and `getByLabel` finds a form field by its label. A locator doesn't find anything when it's created. It looks for the element each time it's used, so it can't go stale.

1. In the `tests` folder, let's create `order.spec.ts`. Playwright runs files ending in `.spec.ts`. We'll start with the import and a test that opens the order form:

   ```ts
   import { test, expect } from '@playwright/test';

   test('order summary shows the choices', async ({ page }) => {
     await page.goto('order.html');
   });
   ```
   *`{ page }` asks for the `page` fixture. `goto` opens the page, relative to `baseURL`.*

2. Inside the test, below the `goto` line, we'll fill in the form and place the order:

   ```ts
   await page.getByLabel('Name').fill('Sam');
   await page.getByLabel('Quantity').fill('3');
   await page.getByLabel('Delivery').selectOption('Express');
   await page.getByLabel('Gift wrap').check();
   await page.getByRole('button', { name: 'Place order' }).click();
   ```
   *`fill` replaces whatever the field holds, so the quantity's starting `1` goes away. `selectOption` picks from a select element, and `check` ticks a checkbox.*

3. Then, at the end of the test, we'll check the summary:

   ```ts
   await expect(page.getByRole('status')).toHaveText(
     'Order placed for Sam: 3 chairs, Express delivery, gift wrapped.');
   ```
   *The summary is marked with the `status` role on the page. `toHaveText` is a **retrying assertion**: it keeps checking until the text matches or a timeout, five seconds by default, runs out.*

4. Below the first test, we'll add a second, for an order without extras:

   ```ts
   test('standard delivery without gift wrap', async ({ page }) => {
     await page.goto('order.html');

     await page.getByLabel('Name').fill('Ana');
     await page.getByLabel('Quantity').fill('2');
     await page.getByRole('button', { name: 'Place order' }).click();

     await expect(page.getByRole('status')).toHaveText(
       'Order placed for Ana: 2 chairs, Standard delivery, no gift wrap.');
   });
   ```

5. Let's run the tests:

   ```
   npx playwright test
   ```

   Playwright runs the tests in parallel, without a visible window, and lists each one as it finishes, so their order can vary.

**Check:** the output ends with:

```
  2 passed
```

followed by the time the run took. Each test opened the page, used it the way a person would, and checked what the page showed, finding every element by its label or role rather than by ids or CSS selectors.

## Exercise 2 - Automatic Waiting

On `delivery.html`, **Check delivery date** shows the date two seconds after it's clicked, as if it came from a slow server, and the **Confirm delivery** button stays disabled until then. A Selenium test of this page needs explicit waits. Playwright waits on its own: before an action, it waits until the element is visible, enabled and stable, and a retrying assertion waits until it passes.

1. In the `tests` folder, let's create `delivery.spec.ts`:

   ```ts
   import { test, expect } from '@playwright/test';

   test('delivery can be confirmed once the date arrives', async ({ page }) => {
     await page.goto('delivery.html');

     await page.getByRole('button', { name: 'Check delivery date' }).click();
     await expect(page.getByText('Arrives in 3 days')).toBeVisible();

     await page.getByRole('button', { name: 'Confirm delivery' }).click();
     await expect(page.getByRole('status')).toHaveText('Delivery confirmed');
   });
   ```
   *`toBeVisible` keeps checking until the date appears. The click on **Confirm delivery** waits until the button is enabled.*

2. Let's run the tests:

   ```
   npx playwright test
   ```

**Check:** the output ends with:

```
  3 passed
```

The delivery test takes a few seconds longer than the others, because it waited for the page. It contains no wait code at all: every action and assertion waited exactly as long as it needed to.

## Exercise 3 - Several Browsers

Chromium, Firefox and WebKit are different browser engines, and a page can behave differently in each. A **project** in the configuration is a named set of settings, and Playwright runs every test once for each project. The configuration has one project so far, for Chromium.

1. Let's open `playwright.config.ts`. In the `projects` list, below the `chromium` project, we'll add two more:

   ```ts
   {
     name: 'firefox',
     use: { ...devices['Desktop Firefox'] },
   },
   {
     name: 'webkit',
     use: { ...devices['Desktop Safari'] },
   },
   ```
   *`devices` holds ready-made settings for common browsers. WebKit is the engine behind Safari.*

2. Let's run the tests:

   ```
   npx playwright test
   ```

   Each line of the output now starts with the project's name, such as `[firefox]`.

**Check:** the output ends with:

```
  9 passed
```

Our three tests ran in three browsers without a change to any test. The cost is time: every test runs three times. To run just one project while working, we can add an option, such as `npx playwright test --project=chromium`.

## Exercise 4 - Custom Fixtures

Both order tests start by opening the order form, and both reach into the page for the same fields. The provided page object, `tests/order-page.ts`, already wraps the form: its `open` method opens the page, `placeOrder` fills in and submits the form, and `summary` is a locator for the summary.

A **custom fixture** prepares something for a test, as `page` does. A test asks for a fixture by naming it in its parameters, and Playwright prepares only the fixtures the test names. Unlike a `beforeEach` hook, a fixture hands the test the object it set up, and its cleanup code sits right next to its setup.

1. In the `tests` folder, let's create `fixtures.ts`:

   ```ts
   import { test as base } from '@playwright/test';
   import { OrderPage } from './order-page';

   export const test = base.extend<{ orderPage: OrderPage }>({
     orderPage: async ({ page }, use) => {
       const orderPage = new OrderPage(page);
       await orderPage.open();
       await use(orderPage);
     },
   });

   export { expect } from '@playwright/test';
   ```
   *`extend` creates a version of `test` with an extra fixture named `orderPage`. The fixture asks for the built-in `page` fixture, opens the order form, and passes the page object to the test with `use`. Anything after `use` would run once the test finishes, as cleanup.*

   We export `expect` too, so tests can import both from one place.

2. In `order.spec.ts`, we'll change the import to use our fixtures file:

   ```ts
   import { test, expect } from './fixtures';
   ```

3. Then we'll replace the first test with one that asks for `orderPage`:

   ```ts
   test('order summary shows the choices', async ({ orderPage }) => {
     await orderPage.placeOrder('Sam', '3', 'Express', true);

     await expect(orderPage.summary).toHaveText(
       'Order placed for Sam: 3 chairs, Express delivery, gift wrapped.');
   });
   ```
   *The page is already open when the test starts, because the fixture opened it.*

4. And the second test likewise:

   ```ts
   test('standard delivery without gift wrap', async ({ orderPage }) => {
     await orderPage.placeOrder('Ana', '2', 'Standard', false);

     await expect(orderPage.summary).toHaveText(
       'Order placed for Ana: 2 chairs, Standard delivery, no gift wrap.');
   });
   ```

5. Let's run the tests:

   ```
   npx playwright test
   ```

**Check:** the output ends with:

```
  9 passed
```

The order tests now say only what's different about each order and what they expect, and opening the page is written once, in the fixture. The delivery test still imports `test` from Playwright and never asks for `orderPage`, so the order form is never opened for it.

## Summary

We wrote Playwright tests that find elements by their role and label, interact with them, and check the page with retrying assertions. Automatic waiting handled a slow page with no wait code, and projects in the configuration ran every test in Chromium, Firefox and WebKit. Finally, a custom fixture built on the `page` fixture supplied a page object, so the tests that ask for it start with the page open and ready.
