# Recording, Tracing and Visual Testing

## Setup

| Software | Required Version |
|---|---|
| Node.js | 20 or later |
| npm | Included with Node.js |
| Playwright Test | 1.66.1 (installed by npm) |

The project contains **practice pages** for a small shop, in the `site` folder, and two working test files in the `tests` folder. We'll add tests next to them:

```
site/
    login.html             the sign-in page
    account.html           the page a successful sign-in leads to
    product.html           a product page
tests/
    sign-in.spec.ts        tests for signing in
    product.spec.ts        a functional test of the product page
playwright.config.ts       Playwright's settings
package.json               the project's dependencies
```

The pages are provided, and we don't edit them, except for one deliberate change in exercise 7. `playwright.config.ts` sets `baseURL` to the `site` folder, so a test can open a page with `page.goto('login.html')`.

From the project folder, we'll install Playwright, then the Chromium build it controls:

```
npm install
npx playwright install chromium
```

Then we'll run the tests:

```
npx playwright test
```

The output should end with:

```
  3 passed
```

followed by the time the run took. If we see that, the setup works and we're ready for exercise 5.

## Primer

Writing a test is only part of the work. Tests also have to be created quickly, investigated when they fail, and extended to things a functional check can't see. In this lab we'll practice:

- **recording** a test with Playwright's code generator, using it to **inspect elements**, and **editing the recorded code** into a real test
- keeping **traces**, **screenshots** and **video** of failing tests, and investigating a failure in the trace viewer
- **visual testing**: comparing a page with a **baseline image**, and **updating the baseline** after an intended change
- keeping **changing content**, such as a time on the page, from breaking a visual test

## Exercise 5 - Recording a Test

Playwright's **code generator** opens a browser and writes test code for whatever we do in it. It's a fast way to capture a series of steps and to find good locators. Recorded code isn't a finished test, though: it records every click, uses the page's full address, and checks nothing unless we add the checks.

We'll record a test for signing out.

1. Let's start the code generator on the sign-in page:

   ```
   npx playwright codegen site/login.html
   ```

   Two windows open: a browser showing the sign-in page, and the **Playwright Inspector**, where the code appears as we go.

2. In the browser, we'll click the **Username** field and type `tester`, click the **Password** field and type `secret123`, click **Sign in**, and on the account page, click **Sign out**. The Inspector writes a line for each action.

3. To **inspect elements**, let's click the **Pick locator** button in the Inspector's toolbar and hold the pointer over a few elements in the browser. Each one shows the locator Playwright would use, preferring roles, labels and text over ids and CSS. This is how to find a good locator for any element, whether or not we're recording.

4. The Inspector's code looks something like this, with the full address of the page in the `goto` line:

   ```ts
   import { test, expect } from '@playwright/test';

   test('test', async ({ page }) => {
     await page.goto('file:///C:/.../site/login.html');
     await page.getByRole('textbox', { name: 'Username' }).click();
     await page.getByRole('textbox', { name: 'Username' }).fill('tester');
     await page.getByRole('textbox', { name: 'Password' }).click();
     await page.getByRole('textbox', { name: 'Password' }).fill('secret123');
     await page.getByRole('button', { name: 'Sign in' }).click();
     await page.getByRole('link', { name: 'Sign out' }).click();
   });
   ```

   We'll copy the code from the Inspector, close both windows, and paste it into a new file, `tests/sign-out.spec.ts`.

5. Now we'll edit it into a test worth keeping. First, the name: we'll replace `'test'` with `'signing out returns to the sign-in page'`.

6. The `goto` line holds an address that only works on this computer. We'll replace it with one relative to `baseURL`:

   ```ts
   await page.goto('login.html');
   ```

7. The `click` lines before each `fill` add nothing, since `fill` focuses the field itself, so we'll delete them.

8. The recording checks nothing, so a test made from it could never fail. We'll add two checks: one after **Sign in**, that the account page opened, and one at the end, that we're back on the sign-in page. The finished test reads:

   ```ts
   import { test, expect } from '@playwright/test';

   test('signing out returns to the sign-in page', async ({ page }) => {
     await page.goto('login.html');
     await page.getByRole('textbox', { name: 'Username' }).fill('tester');
     await page.getByRole('textbox', { name: 'Password' }).fill('secret123');
     await page.getByRole('button', { name: 'Sign in' }).click();
     await expect(page.getByRole('heading')).toHaveText('My account');

     await page.getByRole('link', { name: 'Sign out' }).click();
     await expect(page).toHaveTitle('Sign in - Practice Shop');
   });
   ```
   *`toHaveTitle` checks the page's title, the text on the browser tab.*

   If the Inspector chose slightly different locators, such as `getByLabel('Username')`, they work just as well.

9. Let's run the tests:

   ```
   npx playwright test
   ```

**Check:** the output ends with:

```
  4 passed
```

Recording gave us the steps and the locators in a few seconds. Editing gave the test a meaningful name, an address that works anywhere, no redundant steps, and the checks that make it a test.

## Exercise 6 - Traces, Screenshots and Video

When a test fails, the error message says what didn't match. A **screenshot** shows the page at the failure, and a **video** shows the run as it happened. A **trace** records everything: each action, a snapshot of the page before and after it, the console messages and the network requests. Recording all of this for every test is slow and fills the disk, so a common setting keeps it only for tests that fail.

1. Let's open `playwright.config.ts`. In the `use` section, below the `baseURL` line, we'll add:

   ```ts
   trace: 'retain-on-failure',
   screenshot: 'only-on-failure',
   video: 'retain-on-failure',
   ```
   *Playwright records each test, then keeps the recordings only if the test failed.*

2. To have something to investigate, we'll make a test fail. In `tests/sign-in.spec.ts`, in the first test, we'll change the expected heading from `'My account'` to `'Account'`.

3. Let's run the tests:

   ```
   npx playwright test
   ```

   The test fails, and the output shows the error and the line it came from:

   ```
       Error: expect(locator).toHaveText(expected) failed

       Locator:  getByRole('heading')
       Expected: "Account"
       Received: "My account"
       Timeout:  5000ms
   ```

   Below that, it lists the screenshot, video and trace it kept, all in a folder under `test-results`, and ends the trace's entry with the command that opens it:

   ```
       npx playwright show-trace test-results\sign-in-correct-password-opens-the-account-page-chromium\trace.zip
   ```

   On macOS and Linux, the path uses `/` instead of `\`. None of the passing tests left anything behind.

4. Let's run that command. The **trace viewer** opens. On the left is every action the test took: navigating to `login.html`, filling in the two fields, clicking **Sign in**, and the failed `toHaveText` assertion, shown in red. Clicking an action shows the page as it was at that moment, with the element it used highlighted, and the **Before** and **After** tabs show the page on either side of it. Clicking the assertion shows the account page with its heading highlighted, reading **My account**: the page was right, and the expected text was wrong. The tabs along the bottom hold the error, the console messages and the network requests.

5. We'll close the trace viewer, and open `test-failed-1.png` and `video.webm` from the same folder to compare. The screenshot shows only the final page. The video shows the run, but not which locator each step used or what the page contained.

6. We'll change the expected heading back to `'My account'`, and run the tests once more:

   ```
   npx playwright test
   ```

**Check:** the output ends with:

```
  4 passed
```

A failing test now leaves everything needed to investigate it, and a passing test leaves nothing. The trace answered the question the error message raised: what the page looked like when the assertion ran.

## Exercise 7 - Visual Tests

The functional test in `product.spec.ts` checks the product's name, price and button. It would still pass if the page's layout broke or its colors changed, because it never looks at the page as a whole. A **visual test** takes a screenshot and compares it, pixel by pixel, with a **baseline image** saved from an earlier run. When the two differ, the test fails and shows where.

1. Let's add a visual test at the end of `tests/product.spec.ts`:

   ```ts
   test('product page looks the same as its baseline', async ({ page }) => {
     await page.goto('product.html');

     await expect(page).toHaveScreenshot('product.png');
   });
   ```
   *`toHaveScreenshot` compares the page with the baseline named `product.png`.*

2. There's no baseline yet, so the first run fails and saves one. We'll run only the product tests, by naming the file:

   ```
   npx playwright test product
   ```

   The visual test fails with:

   ```
       Error: A snapshot doesn't exist at ...\tests\product.spec.ts-snapshots\product-chromium-win32.png, writing actual.
   ```

   The file name includes the browser and the operating system, because the same page renders slightly differently on each. On macOS, it ends in `darwin`, and on Linux, in `linux`.

3. Before trusting a baseline, we look at it. Let's open the new image in `tests/product.spec.ts-snapshots` and check that the page looks right. Then we'll run the tests again:

   ```
   npx playwright test product
   ```

   Both pass. The screenshot matches the baseline.

4. Now let's play the developer and change the page's styling. In `site/product.html`, in the `.add-to-cart` rule, we'll change the button's color from green to red:

   ```css
   .add-to-cart { padding: 0.6em 1.2em; border: none; border-radius: 4px; color: white; background: #b03a2e; }
   ```

5. Let's run the product tests:

   ```
   npx playwright test product
   ```

   The functional test still passes: the name, price and button are all still there. The visual test fails:

   ```
       Error: expect(page).toHaveScreenshot(expected) failed
         2635 pixels (ratio 0.01 of all image pixels) are different.
   ```

   The number of pixels on our machine may differ a little. Let's open the folder under `test-results` that the output names. It holds three images: `product-expected.png` (the baseline), `product-actual.png` (this run) and `product-diff.png`, where the pixels that changed are marked in red. Only the button is marked.

6. Let's say the new color is an intended redesign. Accepting it means replacing the baseline, and that's a decision for a person, who has looked at the difference and agrees the page should look this way. The test can't tell an intended change from a defect. We'll update the baseline for the product tests only:

   ```
   npx playwright test product --update-snapshots
   ```

   The output reports that the baseline `is re-generated, writing actual`.

7. And run all the tests:

   ```
   npx playwright test
   ```

**Check:** the output ends with:

```
  5 passed
```

The visual test caught a change that the functional test let through, showed exactly where it was, and accepted it only when we updated the baseline.

## Exercise 8 - Changing Content

The account page shows the time the shopper signed in, such as **Signed in at 11:46:03 AM**. That text is different every time the page opens, so a visual test of the page would fail on almost every run, even though nothing is wrong. A **mask** covers part of the page with a solid box before the comparison, so the changing content never takes part in it.

1. In the `tests` folder, let's create `account.spec.ts`:

   ```ts
   import { test, expect } from '@playwright/test';

   test('account page looks the same as its baseline', async ({ page }) => {
     await page.goto('account.html');

     await expect(page).toHaveScreenshot('account.png');
   });
   ```

2. We'll run it twice. The first run saves a baseline:

   ```
   npx playwright test account
   ```

   The second run compares with it:

   ```
   npx playwright test account
   ```

   The second run fails, because the time has changed since the baseline was taken:

   ```
       Error: expect(page).toHaveScreenshot(expected) failed
         67 pixels (ratio 0.01 of all image pixels) are different.
   ```

   The number of pixels depends on which digits changed. The diff image in `test-results` marks only the time.

3. We'll mask the time. In `account.spec.ts`, we'll replace the `toHaveScreenshot` line with:

   ```ts
   await expect(page).toHaveScreenshot('account.png', {
     mask: [page.getByText(/^Signed in at/)],
   });
   ```
   *`mask` takes a list of locators. `/^Signed in at/` is a regular expression that matches text starting with `Signed in at`, whatever time follows.*

4. The old baseline still shows the time, unmasked, so it has to be replaced. We'll update it:

   ```
   npx playwright test account --update-snapshots
   ```

   Let's open the new baseline in `tests/account.spec.ts-snapshots`. A solid pink box covers the line where the time was.

5. Now let's run the account test a few more times:

   ```
   npx playwright test account
   ```

   It passes every time.

**Check:** `npx playwright test` ends with:

```
  6 passed
```

The visual test now checks everything on the account page except the one piece of content that changes on every run. Masking suits content like times, dates and random ids. Content that moves, such as an animation, is handled differently: `toHaveScreenshot` already disables CSS animations before it takes the screenshot.

## Summary

We recorded a test with the code generator, used it to inspect elements, and edited the recording into a real test with a meaningful name, a portable address and checks. We kept traces, screenshots and video for failing tests only, and used the trace viewer to see the page as it was when an assertion failed. We wrote visual tests that compare a page with a baseline image, saw one catch a styling change that a functional test missed, and accepted the change by updating the baseline after looking at it. Finally, we masked a time on the page so the visual test checks everything but the content that changes on every run.
