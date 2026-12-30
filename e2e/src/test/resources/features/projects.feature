Feature: Projects
  As an authenticated user
  I want to create projects so that I can organise my work

  Background:
    Given I am on the login page
    And I am registered and logged in

  @smoke
  Scenario: Create a new project
    When I create a project with a unique key
    Then I should be on that project's board page

  @smoke
  Scenario: Created project appears in the projects list
    When I create a project with a unique key
    And I navigate back to the projects page
    Then the created project should appear in the project list

  @negative
  Scenario: Creating a project with a duplicate key fails
    When I create a project with a duplicate key
    Then I should see the modal error "Project key already exists"
    And the project modal should still be open