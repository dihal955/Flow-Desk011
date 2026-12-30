package com.flowdesk.steps;

import com.flowdesk.pages.BoardPage;
import com.flowdesk.pages.TaskModal;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.openqa.selenium.By;
import org.openqa.selenium.support.ui.WebDriverWait;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class BoardSteps {

    @When("I add a task titled {string} with priority {string}")
    public void iAddATaskTitledWithPriority(String title, String priority) {
        BoardPage board = new BoardPage(Hooks.driver);
        board.addTaskToColumn("To do", title, priority);
    }

    @Then("the task {string} should appear in the {string} column")
    public void theTaskShouldAppearInTheColumn(String title, String column) {
        BoardPage board = new BoardPage(Hooks.driver);
        assertTrue(board.isTaskVisibleInColumn(title, column),
                "Task '" + title + "' not found in column '" + column + "'");
    }

    @Then("the task {string} should not appear on the board")
    public void theTaskShouldNotAppearOnTheBoard(String title) {
        // Wait for the board refetch to complete and remove the card from the DOM
        try {
            new WebDriverWait(Hooks.driver, java.time.Duration.ofSeconds(30))
                    .until(d -> d.findElements(
                            By.xpath("//h4[normalize-space(.)='" + title + "']")).isEmpty());
        } catch (org.openqa.selenium.TimeoutException ignored) {
            // fall through — the assertion below will report the failure
        }

        BoardPage board = new BoardPage(Hooks.driver);
        assertFalse(board.isTaskVisibleAnywhere(title),
                "Task '" + title + "' should not be visible anywhere on the board");
    }

    @Then("the task {string} should display the priority badge {string}")
    public void theTaskShouldDisplayThePriorityBadge(String title, String badgeText) {
        BoardPage board = new BoardPage(Hooks.driver);
        String actual = board.getTaskPriorityBadge(title);
        assertTrue(actual.contains(badgeText),
                "Task '" + title + "' priority badge was '" + actual + "' but expected '" + badgeText + "'");
    }

    @Given("a task titled {string} exists in the {string} column")
    public void aTaskTitledExistsInTheColumn(String title, String column) {
        BoardPage board = new BoardPage(Hooks.driver);
        board.addTaskToColumn(column, title, "MEDIUM");
        assertTrue(board.isTaskVisibleInColumn(title, column),
                "Precondition failed: task '" + title + "' was not created in column '" + column + "'");
    }

    @When("I edit the task {string} and change the title to {string}")
    public void iEditTheTaskAndChangeTheTitleTo(String oldTitle, String newTitle) {
        BoardPage board = new BoardPage(Hooks.driver);
        board.openTask(oldTitle);
        new TaskModal(Hooks.driver).changeTitle(newTitle);
    }

    @When("I open the task {string} and delete it")
    public void iOpenTheTaskAndDeleteIt(String title) {
        BoardPage board = new BoardPage(Hooks.driver);
        board.openTask(title);
        new TaskModal(Hooks.driver).clickDelete();
    }

    @When("I edit the task {string} and change the status to {string}")
    public void iEditTheTaskAndChangeTheStatusTo(String title, String statusLabel) {
        BoardPage board = new BoardPage(Hooks.driver);
        board.openTask(title);
        TaskModal modal = new TaskModal(Hooks.driver);
        modal.changeStatus(statusLabel);
        modal.clickSave();
    }

    @When("I drag the task {string} to the {string} column")
    public void iDragTheTaskToTheColumn(String title, String column) {
        new BoardPage(Hooks.driver).dragTaskToColumn(title, column);
    }
}