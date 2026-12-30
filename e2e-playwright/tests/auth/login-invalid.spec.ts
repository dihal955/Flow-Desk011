import { test, expect } from '@playwright/test';

test('login fails with invalid password', async ({ page }) => {
  await page.goto('/login');
  await page.getByLabel('Email').fill('nobody@flowdesk.test');
  await page.getByLabel('Password').fill('WrongPassword@999');
  await page.getByRole('button', { name: 'Sign in' }).click();

  await expect(page).toHaveURL(/\/login/);

  // Cold start on Render can take 30-90s. Default expect timeout is 5s.
  await expect(page.getByText(/Invalid email or password/i))
    .toBeVisible({ timeout: 120_000 });
});