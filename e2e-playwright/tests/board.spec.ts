import { test, expect } from './fixtures/auth.fixture';

test('add a task to the To do column', async ({ authenticatedPage: page }) => {
  // Create a project first via the UI
  const key = 'BD' + Array.from({ length: 3 }, () =>
  'ABCDEFGHIJKLMNOPQRSTUVWXYZ'[Math.floor(Math.random() * 26)]
).join('');
  await page.goto('/projects');
  await page.getByRole('button', { name: 'New project' }).click();
  await page.getByLabel('Name').fill(`Board ${key}`);
  await page.getByLabel('Key').fill(key);
  await page.getByRole('button', { name: 'Create project' }).click();
  await expect(page).toHaveURL(/\/projects\/\d+/);

  await test.step('add a task', async () => {
    await page.getByRole('button', { name: /Add a card/ }).first().click();
    await page.getByLabel('Title').fill('Playwright task');
    await page.getByLabel('Priority').selectOption('HIGH');
    await page.getByRole('button', { name: 'Create task' }).click();
  });

  await test.step('verify the task is in the To do column', async () => {
    const todoColumn = page.locator('div').filter({ hasText: 'To do' }).first();
    await expect(todoColumn.getByText('Playwright task')).toBeVisible();
  });

  await test.step('verify the priority badge', async () => {
    await expect(page.getByText('High').first()).toBeVisible();
  });
});