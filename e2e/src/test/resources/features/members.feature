Feature: Project members
  As a project admin
  I want to manage who has access to my project

  Background:
    Given I am on the login page
    And I am registered and logged in
    And I have created a project with a unique key

  @smoke
  Scenario: Members modal opens and shows the current user as admin
    When I open the members modal
    Then the member "Test User" should be listed with role "admin"

  @negative
  Scenario: Inviting a non-existent email shows an error
    When I open the members modal
    And I try to invite "nonexistent@flowdesk.test" as "MEMBER"
    Then I should see the invite error "No account with email"