# Recording, Tracing and Debugging

## Recording a Test

Playwright's **code generator** opens a browser and writes a line of test code for each thing we do:

```
npx playwright codegen http://localhost:4173/cart
```
*Opens the cart and a second window where the code appears.*

It's a quick way to capture a series of steps and find working locators. What it writes isn't finished:

```ts
test('test', async ({ page }) => {
  await page.goto('http://localhost:4173/cart');
  await page.getByRole('textbox', { name: 'Discount code' }).click();
  await page.getByRole('textbox', { name: 'Discount code' }).fill('SAVE10');
  await page.getByRole('button', { name: 'Apply' }).click();
});
```
*Typical recorded code. It passes even if the discount doesn't work.*

Before it belongs in a suite, it needs:

- **Assertions.** The recorder knows what we did, not what we expected. This matters most, because without a check the test passes as long as nothing stops it.
- **A name** that says what's being tested
- **Unnecessary steps removed**, such as the click before `fill`, and any wrong turns we took
- **Addresses that work anywhere.** `/cart` with a `baseURL` works in every environment. The full address only works in one.
- **A check of the locators**, especially any that rely on position or changing text
- **Its own test data**, if it depended on something that happened to be there
- **The suite's own page objects and fixtures**, so that the same steps aren't written out again

## Inspecting Elements

The same window has a **Pick locator** button. As we move over the page, it shows the locator Playwright would use for each element, and we can edit it and see what it matches.

This leads to better locators because we work from the real page instead of guessing from the HTML. We see the role and the name that the browser actually gives an element, which may not be what we'd assume. We also see straight away if a locator matches three elements instead of one.

It can reveal problems in the page as well. If the best suggestion for a button is a CSS class, the button probably has no accessible name. That's worth raising with the developers.

## Evidence from a Failed Test

Playwright can keep three kinds of evidence:

| | Shows | Doesn't show |
| :--- | :--- | :--- |
| **Screenshot** | The page at the end of the test | How it got there |
| **Video** | Everything that was visible, in order | Which step was being run, or why it failed |
| **Trace** | Every action, with the page before and after it, and what was going on behind it | Anything on the server |

A **trace** is a recording that we open in the trace viewer:

```
npx playwright show-trace path/to/trace.zip
```
*Opens a trace. When a test fails, Playwright prints this command with the right path.*

For each action, it holds:

- the locator, the element it matched, and how long it took
- a snapshot of the page before and after. It isn't a picture but the page's actual HTML, so we can inspect it with the browser's developer tools.
- the network requests, with their responses
- the console messages and errors
- the line of test code

Suppose a test fails because the total is still $40. A screenshot shows $40. The trace shows that the click on Apply sent a request, and that the server answered with an error. We learn why, without running the test again. That's particularly useful for failures that only happen on the build server, or only sometimes.

## Keeping Evidence Only for Failures

```ts
use: {
  trace: 'retain-on-failure',
  screenshot: 'only-on-failure',
  video: 'retain-on-failure',
},
```
*Settings in `playwright.config.ts` that keep evidence only when a test fails.*

There are good reasons not to keep everything:

- **Space.** A trace can be several megabytes. Hundreds of tests, run many times a day, soon fill the disk.
- **Attention.** Nobody looks at the evidence for a test that passed, and it makes the useful files harder to find.
- **Time.** Recording slows the tests down, and uploading the files from a build server takes longer still.

`retain-on-failure` still records every test, then deletes the recording if the test passes. To avoid that cost, a team that lets failed tests be run again can use `on-first-retry`, which records only the second attempt. The disadvantage is that a flaky test may pass the second time, so the failure itself isn't recorded.

## Logging

A trace records what the test did. It doesn't record why, or anything we worked out in our own code. A log message can add:

- **values we generated or calculated**, such as the email address of a new customer
- **decisions**, such as which of two accounts was used
- **setup outside the browser**, such as an order that was created directly in the database

```ts
test('a new customer has no orders', async ({ page }) => {
  const email = `customer-${Date.now()}@example.com`;
  console.log(`Registering ${email}`);

  await test.step('register a new customer', async () => {
    await page.goto('/register');
    await page.getByLabel('Email').fill(email);
    await page.getByRole('button', { name: 'Register' }).click();
  });

  await expect(page.getByText('No orders yet')).toBeVisible();
});
```
*Logs a value that's different on every run, and groups three actions under one name.*

The message appears in the output and in the trace's console. `test.step` gives a group of actions a name, which makes a long trace or report easier to follow.

Logging every click adds nothing, since the trace already has them. Passwords and tokens should never be logged, because reports are often shared.
