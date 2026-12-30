package com.flowdesk.steps;

import com.flowdesk.pages.LoginPage;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

import static org.junit.jupiter.api.Assertions.assertTrue;

public class NavigationSteps {

    @Given("I am on the login page")
    public void iAmOnTheLoginPage() {
        new LoginPage(Hooks.driver).open();
    }

    @When("I navigate directly to {string}")
    public void iNavigateDirectlyTo(String path) {
        Hooks.driver.get(Hooks.BASE_URL + path);
    }

    @Then("I should be on the login page")
    public void iShouldBeOnTheLoginPage() {
        new LoginPage(Hooks.driver).waitForLoad();
        assertTrue(Hooks.driver.getCurrentUrl().contains("/login"),
                "Expected to be on login page but URL was: " + Hooks.driver.getCurrentUrl());
    }
}