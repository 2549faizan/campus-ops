import { test, expect } from '@playwright/test';

test('login and switch role shows toast', async ({ page }) => {
  await page.goto('/');

  // Fill login form
  await page.fill('input[type="email"]', 'admin@campusops.local');
  await page.fill('input[type="password"]', 'Admin@123');
  await page.click('button:has-text("Sign in")');

  // Wait for dashboard to load and role selector to appear
  await page.waitForSelector('select');

  // Choose a role if present (pick first non-empty option)
  const options = await page.$$eval('select option', (opts) => opts.map(o => (o as HTMLOptionElement).value));
  const role = options.find((v) => v && v !== '');
  if (role) {
    await page.selectOption('select', role);
    await page.click('button:has-text("Switch")');

    // Expect a toast to appear with success or error
    await page.waitForSelector('role=alert', { timeout: 5000 });
    await expect(page.locator('role=alert').first()).toBeVisible();
  }
});
