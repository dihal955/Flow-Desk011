package com.flowdesk.steps;

import com.flowdesk.pages.BoardPage;
import com.flowdesk.pages.ProjectsPage;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

import static org.junit.jupiter.api.Assertions.assertTrue;

public class ProjectSteps {

    @When("I create a project with a unique key")
    public void iCreateAProjectWithAUniqueKey() {
        String key = UserApiHelper.uniqueProjectKey();
        String name = "Test Project " + key;
        Hooks.currentProjectKey = key;
        Hooks.currentProjectName = name;
        new ProjectsPage(Hooks.driver).createProject(name, key);
    }

    @Given("I have created a project with a unique key")
    public void iHaveCreatedAProjectWithAUniqueKey() {
        iCreateAProjectWithAUniqueKey();
        new BoardPage(Hooks.driver).waitForLoad();
    }

    @Then("I should be on that project's board page")
    public void iShouldBeOnThatProjectsBoardPage() {
        new BoardPage(Hooks.driver).waitForLoad();
        assertTrue(Hooks.driver.getCurrentUrl().contains("/projects/"),
                "Expected a board page URL but got: " + Hooks.driver.getCurrentUrl());
    }

    @When("I navigate back to the projects page")
    public void iNavigateBackToTheProjectsPage() {
        Hooks.driver.get(Hooks.BASE_URL + "/projects");
        new ProjectsPage(Hooks.driver).waitForLoad();
    }

    @Then("the created project should appear in the project list")
    public void theCreatedProjectShouldAppearInTheProjectList() {
        assertTrue(new ProjectsPage(Hooks.driver).isProjectVisible(Hooks.currentProjectName),
                "Project '" + Hooks.currentProjectName + "' not found in the projects list");
    }

    @When("I create a project with a duplicate key")
    public void iCreateAProjectWithADuplicateKey() {
        // Only uppercase letters allowed — regex is ^[A-Z]{2,10}$
        String[] alphabet = {"A","B","C","D","E","F","G","H","I","J","K","L","M",
                "N","O","P","Q","R","S","T","U","V","W","X","Y","Z"};
        java.util.Random r = new java.util.Random();
        String key = "DUP" + alphabet[r.nextInt(26)] + alphabet[r.nextInt(26)];
        // Example: "DUPQA" — 5 letters, valid key

        String name = "Original " + key;
        Hooks.currentProjectKey = key;
        Hooks.currentProjectName = name;

        new ProjectsPage(Hooks.driver).createProject(name, key);
        new BoardPage(Hooks.driver).waitForLoad();   // first create succeeds → navigates to board

        Hooks.driver.get(Hooks.BASE_URL + "/projects");
        new ProjectsPage(Hooks.driver).waitForLoad();

        // Second attempt with same key → 409 → error shown
        new ProjectsPage(Hooks.driver).createProject("Duplicate " + key, key);
    }

    @Then("I should see the modal error {string}")
    public void iShouldSeeTheModalError(String expected) {
        String actual = new ProjectsPage(Hooks.driver).getModalErrorText();
        assertTrue(actual.contains(expected),
                "Expected modal error containing '" + expected + "' but got: '" + actual + "'");
    }

    @Then("the project modal should still be open")
    public void theProjectModalShouldStillBeOpen() {
        assertTrue(new ProjectsPage(Hooks.driver).isModalOpen(),
                "Expected the project modal to remain open after the error");
    }
}