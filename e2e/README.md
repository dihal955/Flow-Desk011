# Flowdesk — Selenium + Cucumber E2E

Selenium 4 + Cucumber BDD test suite for [Flowdesk](https://flow-desk011.vercel.app).

Companion to the Playwright suite in `../e2e-playwright/`.

## Tech stack

| Tool | Purpose |
|---|---|
| Selenium 4.27 | Browser automation (ChromeDriver via Selenium Manager) |
| Cucumber 7.20 | BDD framework (Gherkin feature files) |
| JUnit 5 (Platform Suite + Jupiter) | Test runner + assertions |
| Maven 3.9 | Build + dependency management |

## Structure

```
e2e/
├── pom.xml
├── src/test/
│   ├── java/com/flowdesk/
│   │   ├── pages/       # Page Object Model — locators + actions
│   │   │   ├── LoginPage.java
│   │   │   ├── RegisterPage.java
│   │   │   ├── ProjectsPage.java
│   │   │   ├── BoardPage.java
│   │   │   ├── TaskModal.java
│   │   │   ├── MembersModal.java
│   │   │   └── Navbar.java
│   │   ├── steps/       # Step definitions (Cucumber glue)
│   │   │   ├── Hooks.java
│   │   │   ├── UserApiHelper.java
│   │   │   ├── NavigationSteps.java
│   │   │   ├── AuthenticationSteps.java
│   │   │   ├── ProjectSteps.java
│   │   │   ├── BoardSteps.java
│   │   │   ├── MembersSteps.java
│   │   │   └── DemoSteps.java
│   │   └── runner/
│   │       └── TestRunner.java
│   └── resources/features/    # Gherkin feature files
│       ├── authentication.feature
│       ├── protected-routes.feature
│       ├── projects.feature
│       ├── board.feature
│       ├── members.feature
│       └── demo.feature
```

## Running

```bash
# All tests except @demo (recommended)
mvn test -Dcucumber.filter.tags="not @demo"

# Only smoke tests
mvn test -Dcucumber.filter.tags="@smoke"

# Run the demo test (⚠️ rate-limited — 3/hour per IP)
mvn test -Dcucumber.filter.tags="@demo"

# Run a single feature
mvn test -Dcucumber.features=src/test/resources/features/authentication.feature

# Headless mode (CI)
mvn test -Dheadless=true -Dcucumber.filter.tags="not @demo"
```

## Reports

HTML report: `target/cucumber-reports.html`

Failed scenarios include an embedded screenshot taken by the `@After` hook in `Hooks.java`.

## Notes

### Render free-tier cold start

The default backend URL points to the deployed Render instance, which sleeps
after 15 minutes of inactivity. `Hooks.warmUpBackend()` pings the backend once
per test session so the first scenario doesn't time out.

### Known flaky test

The `@drag` scenario ("Dragging a task to another column") is tagged `@drag`
and excluded from default runs. `@dnd-kit`'s pointer-based drag mechanics don't
work reliably with Selenium's `Actions` class — a known limitation of the
combination.

### Test data

Each scenario creates a fresh user via `UserApiHelper.registerUser()` (REST,
not UI) and a unique project key (`T` + 4 random uppercase letters). This makes
scenarios independent — no shared state between tests.