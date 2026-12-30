import { test, expect } from './fixtures/auth.fixture';

test('drag a task from To do to In progress', async ({ authenticatedPage: page }) => {
  // Setup: project + task
  const key = 'DR' + Math.random().toString(36).slice(2, 5).toUpperCase();
  await page.goto('/projects');
  await page.getByRole('button', { name: 'New project' }).click();
  await page.getByLabel('Name').fill(`Drag ${key}`);
  await page.getByLabel('Key').fill(key);
  await page.getByRole('button', { name: 'Create project' }).click();
  await expect(page).toHaveURL(/\/projects\/\d+/);

  await page.getByRole('button', { name: /Add a card/ }).first().click();
  await page.getByLabel('Title').fill('Drag me');
  await page.getByLabel('Priority').selectOption('MEDIUM');
  await page.getByRole('button', { name: 'Create task' }).click();

  // Locate source card and target column
  const source = page.getByRole('button', { name: /Drag me/ }).first();
  const targetColumn = page.locator('div').filter({ hasText: 'In progress' }).first();

  const sourceBox = await source.boundingBox();
  const targetBox = await targetColumn.boundingBox();
  if (!sourceBox || !targetBox) throw new Error('Could not locate source or target');

  // Manual mouse drag — @dnd-kit needs 9+ pointermove events
  const startX = sourceBox.x + sourceBox.width / 2;
  const startY = sourceBox.y + sourceBox.height / 2;
  const endX = targetBox.x + targetBox.width / 2;
  const endY = targetBox.y + 100; // drop near top of column

  await page.mouse.move(startX, startY);
  await page.mouse.down();
  // Small initial movement to pass the 8px activation constraint
  await page.mouse.move(startX + 10, startY, { steps: 5 });
  await page.waitForTimeout(100);
  // Move to target in 20 steps — enough for dnd-kit's collision detection
  await page.mouse.move(endX, endY, { steps: 20 });
  await page.waitForTimeout(200);
  await page.mouse.up();

  await expect(targetColumn.getByText('Drag me')).toBeVisible({ timeout: 10_000 });
});