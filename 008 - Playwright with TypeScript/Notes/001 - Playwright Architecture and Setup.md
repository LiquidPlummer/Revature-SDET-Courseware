# Playwright Architecture and Setup

**Playwright** is a library for controlling browsers, with a test runner of its own. Like Selenium, it tests an application through its pages. Our tests are written in TypeScript.

## How Playwright Controls a Browser

With Selenium, each command is a separate HTTP request to a driver, which passes it to the browser and returns the answer. Used this way, it hears nothing from the page between commands. (Selenium is adding a newer, two-way protocol, but the commands we learned don't rely on it.)

Playwright has no separate driver. It opens one connection to the browser and keeps it open for the whole run, and messages travel both ways:

| | Selenium WebDriver | Playwright |
| :--- | :--- | :--- |
| **Connection** | A request for each command, through a driver | One open connection to the browser |
| **Direction** | We ask, and the browser answers | The browser can also report events by itself |
| **Waiting for the page** | We write the waits | Built into actions and assertions |
| **Browsers** | The ones installed on the computer | Its own copies |
| **Test runner** | Separate, such as JUnit | Included |

Because the browser reports events as they happen, Playwright knows when a request is sent, a message is logged or a page is opened. That's what makes much of the rest of this unit possible, including the detailed record it keeps of each test.

## Installing Playwright

```
npm install
npx playwright install
```
*The first command installs the project's libraries, including Playwright. The second downloads the browsers.*

Playwright uses its own copies of Chromium, Firefox and WebKit, the engine behind Safari. Each release of Playwright is built and tested with particular versions of them. This means:

- **An automatic browser update can't break the tests.** The version changes only when we update Playwright.
- **Everyone uses the same versions**, on each developer's computer and on the build server.
- **WebKit can be tested on Windows and Linux**, where Safari isn't available.

After updating Playwright, we run `npx playwright install` again to get the matching browsers.

These aren't exactly the browsers our users have. Chromium is very close to Chrome, and WebKit is close to Safari, but there can be small differences.

## A First Test

```ts
import { test, expect } from '@playwright/test';

test('a current code reduces the total', async ({ page }) => {
  await page.goto('/cart');
  await page.getByLabel('Discount code').fill('SAVE10');
  await page.getByRole('button', { name: 'Apply' }).click();

  await expect(page.getByRole('status')).toHaveText('$36');
});
```
*Opens a cart worth $40, applies a 10% discount code and checks the total.*

`page` is a browser tab that Playwright prepares for the test. The address is short because the rest of it, the `baseURL`, is in the project's configuration.

## Awaiting Actions

Nearly everything in Playwright takes time, because the browser has to do something. These methods return a **promise**, which stands for a result that isn't ready yet. `await` pauses the test until it is.

If we leave it out, the action starts, but the test carries on without waiting:

```ts
page.getByRole('button', { name: 'Apply' }).click();
```
*A click without `await`. The next line is run before the click has finished.*

The next step may then use a page that isn't ready. If it was the last line, the test ends while the click is still in progress, and Playwright reports an error such as "Test ended".

A missing `await` can also make a check meaningless:

```ts
expect(page.getByText('This code has expired.').isVisible()).toBeTruthy();
```
*Always passes. The value being checked is the promise, not its result, and a promise counts as true.*

These mistakes are easy to make, and the error often points somewhere else. If a test behaves strangely, a missing `await` is one of the first things to look for. The `no-floating-promises` rule in TypeScript's linting tools finds most of them.

## Browser Contexts

Starting a new browser for every test keeps tests apart, but it's slow. Playwright uses a **browser context** instead. It's like a new private window: it belongs to a browser that's already running, but it has its own cookies, local storage and cache.

Creating one takes a fraction of the time that starting a browser does. Playwright makes a new context for every test, so a login or a cart from one test doesn't appear in the next. A test can also open two contexts, to act as two users at the same time.

A context only isolates what's in the browser. It doesn't isolate:

- **Data on the server.** If one test deletes a product, it's gone for all of them. If two tests log in with the same account, they share its cart.
- **Files** that tests read and write
- **Variables outside the tests**, which can carry over from one test to the next in the same file

We still need separate data for each test, as in the earlier units.

## The Test Runner

Controlling a browser is only one part of testing. With Selenium, we added JUnit for the rest. **Playwright Test** includes:

- finding the tests and running them in parallel
- assertions that wait for the page
- fixtures, which prepare what each test needs
- running the same tests in several browsers
- running a failed test again, if we ask for it
- reports, traces, screenshots and video

## Testing Several Browsers

A **project** in the configuration is a named group of settings. With one project for each browser, every test is run in all of them:

```ts
import { defineConfig, devices } from '@playwright/test';

export default defineConfig({
  use: { baseURL: 'http://localhost:4173' },
  projects: [
    { name: 'chromium', use: { ...devices['Desktop Chrome'] } },
    { name: 'firefox', use: { ...devices['Desktop Firefox'] } },
    { name: 'webkit', use: { ...devices['Desktop Safari'] } },
  ],
});
```
*`playwright.config.ts` with three projects. The tests themselves don't change.*

Three browsers mean three times as many tests to run, and more failures to look into. A common approach is to use one browser while working, with `npx playwright test --project=chromium`, and all three before a release or overnight.
