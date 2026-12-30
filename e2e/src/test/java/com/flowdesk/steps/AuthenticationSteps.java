package com.flowdesk.steps;

import com.flowdesk.pages.LoginPage;
import com.flowdesk.pages.Navbar;
import com.flowdesk.pages.ProjectsPage;
import com.flowdesk.pages.RegisterPage;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertTrue;

public class AuthenticationSteps {

    @When("I register a new account")
    public void iRegisterANewAccount() {
        String suffix = UUID.randomUUID().toString().substring(0, 8);
        String email = "reg" + System.currentTimeMillis() + suffix + "@flowdesk.test";
        String password = "Test@1234";

        Hooks.currentEmail = email;
        Hooks.currentPassword = password;
        Hooks.currentName = "Test User";

        new LoginPage(Hooks.driver).clickSignUp();
        new RegisterPage(Hooks.driver).register("Test User", email, password);
    }

    @Given("a registered user exists")
    public void aRegisteredUserExists() {
        String email = UserApiHelper.uniqueEmail();
        Hooks.currentEmail = email;
        Hooks.currentPassword = "Test@1234";
        Hooks.currentName = "Test User";
        UserApiHelper.registerUser("Test User", email, "Test@1234");
    }

    @Given("I am registered and logged in")
    public void iAmRegisteredAndLoggedIn() {
        iRegisterANewAccount();
        new ProjectsPage(Hooks.driver).waitForLoad();
    }

    @When("I log in with the registered user's credentials")
    public void iLogInWithTheRegisteredUsersCredentials() {
        new LoginPage(Hooks.driver).login(Hooks.currentEmail, Hooks.currentPassword);
    }

    @When("I log in with the registered user's email and the wrong password")
    public void iLogInWithTheRegisteredUsersEmailAndTheWrongPassword() {
        new LoginPage(Hooks.driver).login(Hooks.currentEmail, "WrongPassword@999");
    }

    @When("I log in with email {string} and password {string}")
    public void iLogInWithEmailAndPassword(String email, String password) {
        new LoginPage(Hooks.driver).login(email, password);
    }

    @Then("I should be on the projects page")
    public void iShouldBeOnTheProjectsPage() {
        new ProjectsPage(Hooks.driver).waitForLoad();
        assertTrue(Hooks.driver.getCurrentUrl().contains("/projects"),
                "Expected projects page but got: " + Hooks.driver.getCurrentUrl());
    }

    @And("the navbar should show my name")
    public void theNavbarShouldShowMyName() {
        String navText = new Navbar(Hooks.driver).getUserDisplayName();
        assertTrue(navText.contains("Test User"),
                "Expected navbar to show 'Test User' but got: " + navText);
    }

    @Then("I should stay on the login page")
    public void iShouldStayOnTheLoginPage() {
        assertTrue(Hooks.driver.getCurrentUrl().contains("/login"),
                "Expected to remain on /login but got: " + Hooks.driver.getCurrentUrl());
    }

    @And("I should see the error {string}")
    public void iShouldSeeTheError(String expected) {
        String actual = new LoginPage(Hooks.driver).getErrorText();
        assertTrue(actual.contains(expected),
                "Expected error containing '" + expected + "' but got: '" + actual + "'");
    }

    @When("I click the sign out button")
    public void iClickTheSignOutButton() {
        new Navbar(Hooks.driver).clickSignOut();
    }
}