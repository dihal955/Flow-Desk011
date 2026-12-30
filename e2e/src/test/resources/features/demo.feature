Feature: Demo login
  As a recruiter
  I want to try the app without signing up

  @demo @slow
  Scenario: Clicking "Try the live demo" logs in with a demo super admin
    Given I am on the login page
    When I click the "Try the live demo" button
    Then I should be on the projects page
    And a demo project should be listed