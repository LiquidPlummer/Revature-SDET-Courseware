import { test, expect } from '@playwright/test';

test('correct password opens the account page', async ({ page }) => {
  await page.goto('login.html');

  await page.getByLabel('Username').fill('tester');
  await page.getByLabel('Password').fill('secret123');
  await page.getByRole('button', { name: 'Sign in' }).click();

  await expect(page.getByRole('heading')).toHaveText('My account');
});

test('wrong password shows an error', async ({ page }) => {
  await page.goto('login.html');

  await page.getByLabel('Username').fill('tester');
  await page.getByLabel('Password').fill('wrong');
  await page.getByRole('button', { name: 'Sign in' }).click();

  await expect(page.getByText('Wrong username or password.')).toBeVisible();
});
