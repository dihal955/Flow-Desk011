Feature: Authentication
  As a Flowdesk user
  I want to register, log in, and log out so that I can access my projects securely

  Background:
    Given I am on the login page

  @smoke
  Scenario: New user can register an account
    When I register a new account
    Then I should be on the projects page
    And the navbar should show my name

  @smoke
  Scenario: Registered user can log in with valid credentials
    Given a registered user exists
    When I log in with the registered user's credentials
    Then I should be on the projects page

  @negative
  Scenario: Login fails with invalid password
    Given a registered user exists
    When I log in with the registered user's email and the wrong password
    Then I should stay on the login page
    And I should see the error "Invalid email or password"

  @negative
  Scenario: Login fails with unknown email
    When I log in with email "unknown@flowdesk.test" and password "Wrong@123"
    Then I should stay on the login page
    And I should see the error "Invalid email or password"

  @smoke
  Scenario: Logged-in user can log out
    Given I am registered and logged in
    When I click the sign out button
    Then I should be on the login page