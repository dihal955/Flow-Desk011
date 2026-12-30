import { test, expect } from '@playwright/test';

test.describe('@demo', () => {
  test('demo login creates a demo super admin', async ({ page }) => {
    await page.goto('/login');
    await page.getByRole('button', { name: /Try the live demo/i }).click();

    // Render cold start can take 60-90s on the first request
    await expect(page).toHaveURL(/\/projects/, { timeout: 120_000 });
    await expect(page.getByText(/Demo Project/i)).toBeVisible({ timeout: 30_000 });
  });
});