import { test, expect } from '@playwright/test';

test('protected route redirects to login when not authenticated', async ({ page }) => {
  await page.goto('/projects');
  await expect(page).toHaveURL(/\/login/);
  await expect(page.getByLabel('Email')).toBeVisible({ timeout: 120_000 });
});

test('root route redirects to login when not authenticated', async ({ page }) => {
  await page.goto('/');
  await expect(page).toHaveURL(/\/login/);
});