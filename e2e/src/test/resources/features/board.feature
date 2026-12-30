Feature: Kanban board
  As a project admin
  I want to manage tasks on the board

  Background:
    Given I am on the login page
    And I am registered and logged in
    And I have created a project with a unique key

  @smoke
  Scenario: Adding a task places it in the To do column
    When I add a task titled "Design the database schema" with priority "HIGH"
    Then the task "Design the database schema" should appear in the "To do" column

  @smoke
  Scenario: Adding a task with high priority shows the High badge
    When I add a task titled "Urgent fix" with priority "HIGH"
    Then the task "Urgent fix" should display the priority badge "High"

  Scenario: Adding a low-priority task shows the Low badge
    When I add a task titled "Write onboarding docs" with priority "LOW"
    Then the task "Write onboarding docs" should display the priority badge "Low"

  @smoke
  Scenario: Editing a task title updates it on the board
    Given a task titled "Old title" exists in the "To do" column
    When I edit the task "Old title" and change the title to "New title"
    Then the task "New title" should appear in the "To do" column
    And the task "Old title" should not appear on the board

  Scenario: Deleting a task removes it from the board
    Given a task titled "Temporary task" exists in the "To do" column
    When I open the task "Temporary task" and delete it
    Then the task "Temporary task" should not appear on the board

  Scenario: Changing task status moves it to another column
    Given a task titled "Move me" exists in the "To do" column
    When I edit the task "Move me" and change the status to "In progress"
    Then the task "Move me" should appear in the "In progress" column

  @drag
  Scenario: Dragging a task to another column changes its status
    Given a task titled "Drag me" exists in the "To do" column
    When I drag the task "Drag me" to the "In progress" column
    Then the task "Drag me" should appear in the "In progress" column