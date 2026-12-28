import { pathToFileURL } from 'node:url';
import { defineConfig, devices } from '@playwright/test';

export default defineConfig({
  testDir: './tests',
  fullyParallel: true,
  reporter: 'list',
  use: {
    // The practice pages are files in the site folder, so page.goto('order.html') opens site/order.html.
    baseURL: pathToFileURL(`${__dirname}/site/`).href,
  },
  projects: [
    {
      name: 'chromium',
      use: { ...devices['Desktop Chrome'] },
    },
  ],
});
