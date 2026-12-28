# Visual Testing

## What a Visual Test Catches

A functional test checks particular facts: the total is $36, the button is enabled. It says nothing about how the page looks. All of these would pass:

- white text on a white background
- a button that has slid underneath the footer
- a style sheet that didn't load, leaving the page unstyled
- a long product name that runs over the price

A **visual test** compares a screenshot of the page with an earlier one that was approved. It notices any difference, including ones that nobody thought to write a check for.

It can't tell whether the page works. A screenshot of a button that does nothing looks perfect. It also reports that something is different, not that it's wrong. We need both kinds of test, usually with a small number of visual tests for the pages where appearance matters most.

## Running a Visual Test

```ts
test('the cart looks right', async ({ page }) => {
  await page.goto('/cart');

  await expect(page).toHaveScreenshot('cart.png');
});
```
*Compares the page with an approved image called `cart.png`.*

The approved image is called the **baseline**:

1. **The first run** has nothing to compare with. The test fails, and Playwright saves the screenshot as the new baseline.
2. **We look at the image.** If the page was broken when it was taken, every later test would confirm the broken version.
3. **Later runs** compare the page with the baseline. If they differ, the test fails and saves three images: the expected one, the actual one, and a third with the differences marked.

The baseline is stored with the tests in version control, so everyone compares with the same image.

A smaller area gives a clearer result. `expect(page.getByRole('navigation')).toHaveScreenshot()` compares only the menu, so it isn't affected by changes elsewhere on the page.

## Why Screenshots Differ

The same page, with the same code, doesn't always produce the same image:

- **Operating systems** draw text differently, with different fonts and smoothing.
- **Browsers** differ in details such as form controls.
- **Window size and screen settings** change the layout.
- **Hardware and drivers** can cause tiny differences in color.

This is why Playwright puts the browser and the operating system in the file name, as in `cart-chromium-win32.png`. A baseline made on Windows isn't used on a Linux build server, which needs its own.

The practical answer is to create baselines and run visual tests in one consistent environment, usually the build server. Otherwise the tests fail for everyone whose computer is different from the one that made the image.

Small differences can also be allowed. The `maxDiffPixels` setting ignores a difference of up to the number of pixels we choose. It should be kept low, because a generous limit hides real changes too.

## Content That Changes

Some content is different on every visit, and would make the test fail every time:

| Content | What to do |
| :--- | :--- |
| Dates, times, random numbers | Cover them with a mask |
| Animations | Playwright stops CSS animations before taking the screenshot |
| Data that varies, such as a list of recent orders | Use fixed test data |
| Images and advertisements from other sites | Mask them |
| Content that's still loading | Wait for it with an assertion first |

```ts
await expect(page).toHaveScreenshot('cart.png', {
  mask: [page.getByTestId('last-updated')],
});
```
*Covers one element with a solid box before the images are compared.*

A masked area isn't tested at all, so we mask as little as we can. Fixed data is better when it's possible, because the content is still checked.

## Updating a Baseline

When the design is meant to change, the baseline has to change with it:

```
npx playwright test cart --update-snapshots
```
*Replaces the baselines that no longer match, for the test files with `cart` in their name.*

The tool can't tell a redesign from a defect. In both cases, the pixels are different. Someone has to look at the images and decide whether the new appearance is what was intended.

The command makes it easy to skip that step. If we update every baseline because the tests are failing, any real defects among them become the approved version. From then on, the tests protect the defect.

A few habits help:

- **Look at the images before updating**, not after.
- **Update only the tests that should have changed.**
- **Review new baselines like code.** They appear in the pull request, where a designer or another developer can see the old and new images side by side.
