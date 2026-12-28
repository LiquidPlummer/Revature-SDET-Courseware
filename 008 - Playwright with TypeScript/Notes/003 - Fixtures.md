# Fixtures

## What a Fixture Is

A **fixture** is something a test needs, prepared before the test and cleaned up after it. We've already used one. When a test asks for `page`, Playwright creates a browser context and a page, passes the page to the test, and closes both when it's done.

```ts
test('the cart shows its total', async ({ page }) => {
  await page.goto('/cart');
  await expect(page.getByRole('status')).toHaveText('$40');
});
```
*The test asks for the `page` fixture by naming it in braces.*

Playwright looks at the names in the braces and prepares only those. A test that doesn't mention `page` doesn't get one, and no time is spent creating it. These are the built-in fixtures we use most:

| Fixture | Supplies |
| :--- | :--- |
| `page` | A new page, in its own context |
| `context` | The browser context the page belongs to |
| `browser` | The browser, shared by many tests |
| `request` | A way to send API requests without a page |

## Writing a Custom Fixture

Suppose many tests begin on the cart page and use a page object for it:

```ts
import { type Locator, type Page } from '@playwright/test';

export class CartPage {
  readonly total: Locator;

  constructor(private readonly page: Page) {
    this.total = page.getByRole('status');
  }

  async open() {
    await this.page.goto('/cart');
  }

  async applyCode(code: string) {
    await this.page.getByLabel('Discount code').fill(code);
    await this.page.getByRole('button', { name: 'Apply' }).click();
  }
}
```
*A page object, with the same purpose as in Selenium. `total` is a locator, so tests can use it in retrying assertions.*

A **custom fixture** can create the page object and open the page:

```ts
import { test as base } from '@playwright/test';
import { CartPage } from './cart-page';

export const test = base.extend<{ cartPage: CartPage }>({
  cartPage: async ({ page }, use) => {
    const cartPage = new CartPage(page);
    await cartPage.open();
    await use(cartPage);
  },
});

export { expect } from '@playwright/test';
```
*Creates a new version of `test` that has a `cartPage` fixture.*

The function has three parts:

1. **Everything before `use`** is setup.
2. **`use(cartPage)`** passes the object to the test and waits while the test is run.
3. **Everything after `use`** is cleanup. It's run even if the test failed. This fixture has none, because `page` takes care of itself.

A fixture can ask for other fixtures, as this one asks for `page`. Playwright prepares them in the right order.

```ts
import { test, expect } from './fixtures';

test('a current code reduces the total', async ({ cartPage }) => {
  await cartPage.applyCode('SAVE10');

  await expect(cartPage.total).toHaveText('$36');
});
```
*The test imports our `test` instead of Playwright's. The cart is already open when it starts.*

This is how page objects usually reach a test. The test names the pages it needs and never creates them itself.

## Fixtures Compared with Hooks

Playwright also has `beforeEach` and `afterEach`, which work as they do in JUnit. Fixtures offer several things that they don't:

| | Hooks | Fixtures |
| :--- | :--- | :--- |
| **Setup and cleanup** | In two separate functions | Together, on either side of `use` |
| **Passing something to the test** | Through a variable declared outside both | Directly, as a parameter |
| **When they're run** | For every test in the file or group | Only for tests that ask |
| **Reuse in other files** | By copying, or calling a shared function | By importing `test` |
| **Building on each other** | We manage the order | Playwright works it out |

Hooks are still fine for something small that every test in one file needs.

## What Deserves a Fixture

A custom fixture is worth writing when several tests need the same thing, and especially when that thing has to be cleaned up:

- page objects, with their page already open
- a user who's already logged in
- a record created for the test and deleted afterward, such as an order or a product
- a connection to a database or another service

It isn't worth it for something that one test uses, or for a plain value that a constant could hold.

A fixture also hides its work. If the test is about a cart worth exactly $40, that amount should be visible in the test and not buried in a fixture.

## Fixture Scope

By default, a fixture has **test scope**: it's created for each test. Some things are too slow for that. With **worker scope**, a fixture is created once and shared by many tests.

A **worker** is a process that runs tests. Playwright starts several to run tests in parallel, and each one has its own copy of the fixture:

```ts
export const test = base.extend<{}, { customer: Customer }>({
  customer: [async ({}, use) => {
    const customer = await createCustomer();
    await use(customer);
    await deleteCustomer(customer);
  }, { scope: 'worker' }],
});
```
*Creates one customer account for each worker and deletes it when the worker is done. The two functions are helpers we'd write ourselves.*

| | Test scope | Worker scope |
| :--- | :--- | :--- |
| **Created** | For each test | Once for each worker |
| **Isolation** | Tests can't affect each other through it | A change made by one test is seen by the next |
| **Speed** | Slower if the setup is expensive | The cost is paid once |
| **Suits** | Pages, page objects, data that tests change | Accounts, connections and servers that tests only use |

Test scope is the safer default. We move something to worker scope when its setup takes a noticeable amount of time and the tests don't change it.

After a test fails, Playwright starts a new worker, so its fixtures are created again. A shared fixture may therefore be set up more often than we'd expect.
