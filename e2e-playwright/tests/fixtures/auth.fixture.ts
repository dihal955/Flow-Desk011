import { test as base, expect, type Page, type APIRequestContext } from '@playwright/test';

const API_URL = process.env.API_URL ?? 'https://flowdesk-backend-06rf.onrender.com';

export type AuthFixtures = {
  authenticatedPage: Page;
  demoPage: Page;
};

function uniqueEmail(prefix = 'pw'): string {
  return `${prefix}${Date.now()}${Math.random().toString(36).slice(2, 8)}@flowdesk.test`;
}

async function registerViaApi(
  request: APIRequestContext,
  email: string,
  password: string
): Promise<{ token: string; user: { userId: number; name: string; email: string; role: string } }> {
  const resp = await request.post(`${API_URL}/api/auth/register`, {
    data: { name: 'Test User', email, password },
    failOnStatusCode: false,
  });

  if (!resp.ok()) {
    throw new Error(
      `API register failed: ${resp.status()} ${await resp.text()}`
    );
  }

  const body = await resp.json();
  return {
    token: body.token,
    user: {
      userId: body.userId,
      name: body.name,
      email: body.email,
      role: body.role,
    },
  };
}

async function injectAuth(
  page: Page,
  token: string,
  user: object
): Promise<void> {
  // localStorage is origin-scoped — must visit the app's origin first
  await page.goto('/login');
  await page.evaluate(
    ([t, u]) => {
      localStorage.setItem('token', t);
      localStorage.setItem('user', JSON.stringify(u));
    },
    [token, user] as const        // ← the fix: `as const` makes it a tuple [string, object]
  );
}

export const test = base.extend<AuthFixtures>({
  authenticatedPage: async ({ page, request }, use) => {
    const email = uniqueEmail();
    const password = 'Test@1234';
    const { token, user } = await registerViaApi(request, email, password);
    await injectAuth(page, token, user);
    await use(page);
  },

  demoPage: async ({ page }, use) => {
    await page.goto('/login');
    await page.getByRole('button', { name: /Try the live demo/i }).click();
    await expect(page).toHaveURL(/\/projects/, { timeout: 120_000 });
    await use(page);
  },
});

export { expect };