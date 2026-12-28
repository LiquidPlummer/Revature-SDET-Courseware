import { test, expect } from '@playwright/test';

test('product page shows the chair and its price', async ({ page }) => {
  await page.goto('product.html');

  await expect(page.getByRole('heading', { name: 'Oak Chair' })).toBeVisible();
  await expect(page.getByText('$45')).toBeVisible();
  await expect(page.getByRole('button', { name: 'Add to cart' })).toBeEnabled();
});
