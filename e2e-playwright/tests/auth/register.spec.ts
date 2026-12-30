import { test, expect } from '@playwright/test';

test('new user can register an account', async ({ page }) => {
  const email = `reg${Date.now()}@flowdesk.test`;

  await test.step('open the register page', async () => {
    await page.goto('/register');
  });

  await test.step('fill the form', async () => {
    await page.getByLabel('Name').fill('Test User');
    await page.getByLabel('Email').fill(email);
    await page.getByLabel('Password').fill('Test@1234');
  });

  await test.step('submit and verify redirect', async () => {
    await page.getByRole('button', { name: 'Create account' }).click();
    await expect(page).toHaveURL(/\/projects/);
  });

  await test.step('navbar shows the user name', async () => {
    await expect(page.getByText('Test User')).toBeVisible();
  });
});