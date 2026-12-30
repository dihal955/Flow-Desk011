package com.flowdesk.steps;

import com.flowdesk.pages.LoginPage;
import com.flowdesk.pages.ProjectsPage;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

import static org.junit.jupiter.api.Assertions.assertTrue;

public class DemoSteps {

    @When("I click the {string} button")
    public void iClickTheButton(String label) {
        if (label.equals("Try the live demo")) {
            new LoginPage(Hooks.driver).clickDemo();
        } else {
            throw new IllegalArgumentException("Unsupported button: " + label);
        }
    }

    @Then("a demo project should be listed")
    public void aDemoProjectShouldBeListed() {
        ProjectsPage page = new ProjectsPage(Hooks.driver);
        page.waitForLoad();
        assertTrue(page.hasAnyProject(),
                "Expected at least one demo project to be listed");
    }
}
