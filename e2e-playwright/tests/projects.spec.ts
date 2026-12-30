import { test, expect } from './fixtures/auth.fixture';

test('create a project', async ({ authenticatedPage: page }) => {
  const key = 'PW' + Array.from({ length: 3 }, () =>
  'ABCDEFGHIJKLMNOPQRSTUVWXYZ'[Math.floor(Math.random() * 26)]
).join('');

  await test.step('open projects page', async () => {
    await page.goto('/projects');
  });

  await test.step('open the new project modal', async () => {
    await page.getByRole('button', { name: 'New project' }).click();
    await expect(page.getByLabel('Name')).toBeVisible();
  });

  await test.step('create the project', async () => {
    await page.getByLabel('Name').fill(`Playwright Project ${key}`);
    await page.getByLabel('Key').fill(key);
    await page.getByRole('button', { name: 'Create project' }).click();
  });

  await test.step('verify redirect to the board', async () => {
    await expect(page).toHaveURL(/\/projects\/\d+/);
  });
});