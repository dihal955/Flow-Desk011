import { test, expect } from '@playwright/test';

test('registered user can log in with valid credentials', async ({ page, request }) => {
  const email = `login${Date.now()}@flowdesk.test`;
  const password = 'Test@1234';

  // Register via API — fast setup, not the thing under test
  const resp = await request.post(
    `${process.env.API_URL || 'https://flowdesk-backend-06rf.onrender.com'}/api/auth/register`,
    { data: { name: 'Test User', email, password } }
  );
  expect(resp.ok()).toBeTruthy();

  await page.goto('/login');
  await page.getByLabel('Email').fill(email);
  await page.getByLabel('Password').fill(password);
  await page.getByRole('button', { name: 'Sign in' }).click();

  await expect(page).toHaveURL(/\/projects/);
  await expect(page.getByText('Test User')).toBeVisible();
});