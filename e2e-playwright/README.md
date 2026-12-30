# Flowdesk — Playwright E2E

Playwright + TypeScript E2E suite for [Flowdesk](https://flow-desk011.vercel.app).

## Setup

```bash
npm install
npx playwright install chromium
```

## Run

```bash
# All tests except @demo (Render cold start safe)
npm run test:ci

# Interactive UI mode — time-travel debugger
npx playwright test --ui

# Show the last HTML report
npm run report
```

## Patterns

### Auth fixture — API setup + localStorage injection

`tests/fixtures/auth.fixture.ts` extends the base `test` with an `authenticatedPage` fixture. It registers a fresh user via `POST /api/auth/register` and injects the JWT into `localStorage` via `page.evaluate`.

### Locator strategy

`getByRole` and `getByLabel` are used everywhere — not CSS selectors. This forces accessible markup and survives CSS refactors.

### `test.step`

Every test is broken into named steps. The trace viewer shows them as a readable hierarchy — much easier to debug.

### Drag-and-drop with `@dnd-kit`

Playwright's `dragTo()` sends only 3 pointer events, which `@dnd-kit`'s `PointerSensor` ignores. `drag-drop.spec.ts` drops to `page.mouse` with explicit steps to satisfy the library's activation threshold.