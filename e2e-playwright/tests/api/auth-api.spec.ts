import { test, expect } from '@playwright/test';

const API_URL = process.env.API_URL || 'https://flowdesk-backend-06rf.onrender.com';

test('API: register returns a JWT', async ({ request }) => {
  const email = `api${Date.now()}@flowdesk.test`;

  const resp = await request.post(`${API_URL}/api/auth/register`, {
    data: { name: 'API User', email, password: 'Test@1234' },
  });

  expect(resp.status()).toBe(201);
  const body = await resp.json();
  expect(body.token).toBeTruthy();
  expect(body.role).toBe('USER');
});

test('@demo API: demo login returns a SUPER_ADMIN token', async ({ request }) => {
  const resp = await request.post(`${API_URL}/api/auth/demo`);
  expect(resp.status()).toBe(200);
  const body = await resp.json();
  expect(body.role).toBe('SUPER_ADMIN');
});