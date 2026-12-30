Feature: Protected routes
  As an unauthenticated visitor
  I should be redirected to login when accessing protected pages

  @smoke
  Scenario: Visiting projects page without login redirects to login
    When I navigate directly to "/projects"
    Then I should be on the login page

  Scenario: Visiting the home page redirects to login when not authenticated
    When I navigate directly to "/"
    Then I should be on the login page